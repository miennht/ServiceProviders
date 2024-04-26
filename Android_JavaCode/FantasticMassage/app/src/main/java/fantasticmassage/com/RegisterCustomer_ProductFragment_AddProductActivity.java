package fantasticmassage.com;

import android.app.DialogFragment;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.loopj.android.http.RequestParams;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.MathContext;
import java.sql.Date;
import java.util.ArrayList;

import DAO.Customer;
import DAO.ProductItem;
import utility.Params;
import utility.Utils;

/**
 * Created by mien.nguyen on 4/4/2017.
 * Updated by mien.nguyen on 8/23/2022: Instead of saving the entire products list, system saves each product separately when user chooses to Submit product.
 *                                      This is to save the big size photos to server, so that the photo can be loaded directly from server in the next steps.
 *                                      Remove checking productCat/productType/productTypeSup duplication since there was a check duplication inside creating the product
 * Modified by Mien Nguyen on 6/2/2023: Changed from storing/retrieving from a local drive to S3
 */

public class RegisterCustomer_ProductFragment_AddProductActivity extends UIExtendedActivity implements
        SaveCustPhotoAsyncResponseInterface, SaveProductAsyncResponseInterface {
    //private static String URL_CHECK_PRODUCT_DUPLICATION = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/product/isduplication";
    public static final String NAIL     = "NAIL";
    public static final String FACIAL   = "FACIAL";
    public static final String MASSAGE  = "MASSAGE";
    public static final String HAIR     = "HAIR";
    private static final String OTHER   = "OTHER";
    private static final int PICK_IMAGE_REQUEST = 1;
    private EditText txtPromotionTermDt;
    private Button  register_arts_btnCancel,
                    register_arts_btnSubmit,
                    register_arts_btnImage;
    private String resultString;
    private String mUserId;
    private String productCat;
    private String productType;
    private String productTypeSup;

    private String productPhotoFileName;
    private String productPhotoFileExtension;
    private String productPhotoFileSize;
    private byte[] productPhoto;
    private String productDesc;
    private BigDecimal productPrice;
    private BigDecimal productPromotionPercentage;
    private BigDecimal productFinalPrice;
    private Date       productPromotionTermDt;

    private ArrayList  photoSavingParamList;
    private ProductItem productItem;
    @Override
    protected void onCreate (Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_add_product);
        setupUI(findViewById(R.id.fragment_register_customer_profile));
        register_arts_btnCancel = (Button)findViewById(R.id.register_arts_btnCancel) ;
        register_arts_btnSubmit = (Button)findViewById(R.id.register_arts_btnSubmit);
        register_arts_btnImage  = (Button)findViewById(R.id.register_arts_btnImage);
        Bundle bundle = getIntent().getExtras();
        String strData = bundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_PRODUCTMANAGER)) {
            mUserId = bundle.getString(Params.EXTRA_EMAIL);
        }
        register_arts_btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        register_arts_btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitProduct();
            }
        });
        register_arts_btnImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                browseImage();
            }
        });
        setProductPromotionTermDt();
    }
    private String getProductCat(){
        RadioGroup productCat = (RadioGroup) findViewById(R.id.register_arts_rdogrpCat);
        switch (productCat.getCheckedRadioButtonId()) {
            case R.id.register_arts_rdoMassage: {
                return MASSAGE;
            }
            case R.id.register_arts_rdoNail: {
                return NAIL;
            }
            case R.id.register_arts_rdoFacial: {
                return FACIAL;
            }
            case R.id.register_arts_rdoHair: {
                return HAIR;
            }
            default: {
                return OTHER;
            }
        }
    }
    private String getProductType(){
        final EditText productType = (EditText) findViewById(R.id.register_arts_txtType);
        return productType.getText().toString();
    }
    private String getProductTypeSup(){
        final EditText productTypeSup = (EditText) findViewById(R.id.register_arts_txtTypeSup);
        return productTypeSup.getText().toString();
    }
    private String getProductDesc(){
        final EditText productDesc = (EditText) findViewById(R.id.register_arts_txtDesc);
        return productDesc.getText().toString();
    }
    private BigDecimal getProductPrice(){
        final EditText txtProductPrice = (EditText) findViewById(R.id.register_arts_txtPrice);
        String temp = txtProductPrice.getText().toString().trim();
        if (Utility.isNotNull(temp)){
            return new BigDecimal(temp, MathContext.DECIMAL64);
        } else return new BigDecimal(0.0, MathContext.DECIMAL64);
    }
    private BigDecimal getProductPromotionPercentage(){
        final EditText txtPromotion = (EditText) findViewById(R.id.register_arts_txtPromotion);
        String temp = txtPromotion.getText().toString().trim();
        if (Utility.isNotNull(temp)){
            return new BigDecimal(temp, MathContext.DECIMAL64);
        } else return new BigDecimal(0.0, MathContext.DECIMAL64);
    }
    private void setProductPromotionTermDt(){
        txtPromotionTermDt = (EditText) findViewById(R.id.register_arts_txtPromotionTermDate);
        txtPromotionTermDt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogFragment newFragment = new DatePickerFragment() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        txtPromotionTermDt.setText(month + 1 + "/" + day + "/" + year);
                    }
                };
                newFragment.show(getFragmentManager(), "DatePicker");
            }
        });

    }
    private Date getProductPromotionTermDt(){
        String productPromotionTermDtTemp = txtPromotionTermDt.getText().toString();
        if (Utility.isNotNull(productPromotionTermDtTemp)) {
            productPromotionTermDt = Utils.getSqlDateAsMMddyyyy(productPromotionTermDtTemp);
        }
        else productPromotionTermDt = Utils.getSqlDefaultTermDtAsMMddyyyy();
        return productPromotionTermDt;
    }
    private BigDecimal getProductFinalPrice(){
        BigDecimal onehundredpercent = new BigDecimal(100, MathContext.DECIMAL64);
        if (productPrice!= new BigDecimal(0.0, MathContext.DECIMAL64)&&
                productPromotionPercentage!=new BigDecimal(0, MathContext.DECIMAL64)){
            BigDecimal productPromotionAmt = productPrice.multiply(productPromotionPercentage.divide(onehundredpercent),MathContext.DECIMAL64);
            return productPrice.subtract(productPromotionAmt);
        } else if (productPrice!= new BigDecimal(0.0, MathContext.DECIMAL64) &&
                productPromotionPercentage== new BigDecimal(0, MathContext.DECIMAL64))
            return productPrice;
        else
            return new BigDecimal(0.0, MathContext.DECIMAL64);
    }
    private void setFinalPrice(){
        final EditText txtFinalPrice = (EditText) findViewById(R.id.register_arts_txtFinalPrice);
        txtFinalPrice.setText(productFinalPrice.toString());
    }

    public void browseImage(){
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent,"Select image"), PICK_IMAGE_REQUEST);
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null){
            Uri uri = data.getData();
            Cursor returnCursor = getContentResolver().query(uri, null, null, null, null);
            int nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            int sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE);
            if (returnCursor.moveToFirst()) {
                String fileNameTmp = returnCursor.getString(nameIndex);
                productPhotoFileName = fileNameTmp.substring(0, fileNameTmp.lastIndexOf("."));
                productPhotoFileExtension = fileNameTmp.substring(fileNameTmp.lastIndexOf(".")+1); // Extension without dot jpg, png
                productPhotoFileSize = Long.toString(returnCursor.getLong(sizeIndex));
            }
            try {
                // Display the selected image to the ImageView
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(),uri);
                ImageView imageView = (ImageView) findViewById(R.id.register_arts_imgPhoto);
                imageView.setImageBitmap(bitmap);
                // Convert the selected file to byte[]
                if (imageView.getDrawable()!= null) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                    productPhoto = baos.toByteArray();
                } else productPhoto = null;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    private void submitProduct(){
        RequestParams params = new RequestParams();
        //Get product information from the UI
        productCat       = getProductCat();
        productType      = getProductType();
        productTypeSup   = getProductTypeSup();
        productDesc      = getProductDesc();
        productPrice     = getProductPrice();
        productPromotionPercentage = getProductPromotionPercentage();
        productFinalPrice= getProductFinalPrice();
        productPromotionTermDt = getProductPromotionTermDt();
        //Mien Note 08/21/2022: The check duplication is executed when creating a product, there is no need to check duplication from front end.
        if (Utility.isNotNull(productCat)){
            //Mien Note 08/19/2022: Move the "save products list" from ProductFragment to here since the photo may be big, needed to save to server right here.
            //NEED a thorough DESIGN and TESTING - PASSED on 08/23/2022
            productItem = new ProductItem(-1, null, -1, -1,
                    productCat, productType, productTypeSup, productPhotoFileName, productPhotoFileExtension, productPhotoFileSize,
                    productPhoto, productDesc, productPrice, productPromotionPercentage, productFinalPrice, productPromotionTermDt);
            saveProductItem(productItem);
        } else{
            resultString = "Please select a Product category!";
            Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
        }
    }
    private void saveProductItem(ProductItem productItem){
        if (productItem.getProductPhoto() !=null){
            photoSavingParamList = new ArrayList();
            photoSavingParamList.add(Customer.ARR_FILE_NAME, productItem.getProductPhotoFileName());
            photoSavingParamList.add(Customer.ARR_FILE_EXTENSION, productItem.getProductPhotoFileExtension());
            photoSavingParamList.add(Customer.ARR_PHOTO_MODIFY_USER, mUserId!=null?mUserId:"");
            photoSavingParamList.add(Customer.ARR_PHOTO_ID,null);
            photoSavingParamList.add(Customer.ARR_PHOTO_BITMAP, productItem.getProductPhoto());
            photoSavingParamList.add(Customer.ARR_FILE_DIR,Params.IMAGE_DIR);
            photoSavingParamList.add(Customer.ARR_S3_BUCKET,Params.AWS_S3_BUCKET);
            System.out.println("Inside RegisterCustomer_AddProductActivity, Customer.ARR_PHOTO_MODIFY_USER: " + mUserId);
            System.out.println("Inside RegisterCustomer_AddProductActivity, being saving productPhoto (byte[]): " + productItem.getProductPhoto());
            // Execute the async task. This will save photo filename and extension to the DB,
            // and call back processSavePhotoFinish() which will subsequently invoke the invokeSaveCustWS(params, latLngSavingParamList).
            SaveCustPhotoAsync saveCustPhotoAsync = new SaveCustPhotoAsync();
            saveCustPhotoAsync.delegate = this;
            saveCustPhotoAsync.execute(photoSavingParamList);
        }
        //2. Else, the user doesn't select a photo for product then go ahead and save the Product to DB (WITHOUT photoid)
        else {
            System.out.println("Inside RegisterCustomer_AddProductActivity, being saving productPhoto (byte[]): " + productItem.getProductPhoto());
            SaveProductAsync saveProductAsync = new SaveProductAsync(RegisterCustomer_ProductFragment_AddProductActivity.this, mUserId);
            saveProductAsync.delegate = this;
            saveProductAsync.execute(productItem);
        }
    }

    @Override
    public void processSaveCustPhotoFinish(int output) {
        //Save the image to "your-image-path/(ID).(ext)" in the file system. For ex, "/images/350.png".
        photoSavingParamList.set(Customer.ARR_PHOTO_ID,output+"");
        AWS_SaveFileToS3BucketAsync aws_saveFileToS3BucketAsync = new AWS_SaveFileToS3BucketAsync(RegisterCustomer_ProductFragment_AddProductActivity.this);
        aws_saveFileToS3BucketAsync.execute(photoSavingParamList);
        //SavePhotoFileToServerAsync savePhotoFileToServerAsync = new SavePhotoFileToServerAsync(RegisterCustomer_ProductFragment_AddProductActivity.this);
        //savePhotoFileToServerAsync.execute(photoSavingParamList);
        //Call webservice to save the product WITH photoid to DB
        productItem.setProductPhotoId(output);
        SaveProductAsync saveProductAsync = new SaveProductAsync(RegisterCustomer_ProductFragment_AddProductActivity.this, mUserId);
        saveProductAsync.delegate = this;
        saveProductAsync.execute(productItem);
    }
    @Override
    public void processSaveProductFinish(String output) {
        // ProductItem was saved to DB, pack the ProductItem data into an Intent
        // MIEN Note 08/17/2022: If the product photo is too big, don't pack it in the Intent. NEED TO TEST
        Intent intent = new Intent();
        if (productItem.getProductPhoto()!=null && productItem.getProductPhoto().length < Params.PARAM_FMS_IMAGE_LIMIT_SIZE) {
            ProductItem.packageIntent(intent, productItem.getProductCat(), productItem.getProductType(), productItem.getProductTypeSup(),
                    productItem.getProductPhotoFileName(), productItem.getProductPhotoFileExtension(), productItem.getProductPhotoFileSize(),
                    productItem.getProductPhoto(), productItem.getProductDesc(), productItem.getProductPrice(),productItem.getProductPromotionPercentage(),
                    productItem.getProductPriceFinal(), productItem.getProductPromotionTermDt());
        } else {
            ProductItem.packageIntent(intent, productItem.getProductCat(), productItem.getProductType(), productItem.getProductTypeSup(),
                    productItem.getProductPhotoFileName(), productItem.getProductPhotoFileExtension(), productItem.getProductPhotoFileSize(),
                    null, productItem.getProductDesc(), productItem.getProductPrice(),productItem.getProductPromotionPercentage(),
                    productItem.getProductPriceFinal(), productItem.getProductPromotionTermDt());
        }
        setResult(RESULT_OK, intent);
        finish();
    }
}
