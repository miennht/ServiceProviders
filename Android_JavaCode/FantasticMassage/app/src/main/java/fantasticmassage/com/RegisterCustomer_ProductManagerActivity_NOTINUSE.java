package fantasticmassage.com;
import android.app.ListActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import DAO.FileItem;
import DAO.ProductItem;
import DAO.Promotion;
import utility.Params;
public class RegisterCustomer_ProductManagerActivity_NOTINUSE extends ListActivity implements
                                                                            LoadProductsAsync_ByUserIdResponseInterface{
    private static final int ADD_PRODUCT_ITEM_REQUEST = 0;
    ProductItem productItem;
    RegisterCustomer_ProductFragment_ProductListAdapter mAdapter;
    String mUserId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAdapter = new RegisterCustomer_ProductFragment_ProductListAdapter(getApplicationContext());
        getListView().setHeaderDividersEnabled(true);
        LinearLayout headerView = null;
        headerView = (LinearLayout) getLayoutInflater().inflate(R.layout.activity_register_product_headerview, null);
        this.getListView().addHeaderView(headerView);
        getListView().setFooterDividersEnabled(true);
        LinearLayout footerView = null;
        footerView = (LinearLayout) getLayoutInflater().inflate(R.layout.activity_register_product_footerview, null);
        this.getListView().addFooterView(footerView);

        // Attach the adapter to this ListActivity's ListView
        this.getListView().setAdapter(mAdapter);
        Bundle bundle = getIntent().getExtras();
        String strData = bundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_CUST)) {
            mUserId = bundle.getString(Params.EXTRA_EMAIL);
        }
        if (strData.equals(Params.EXTRA_FROM_LOGIN)) {
            mUserId = bundle.getString(Params.EXTRA_EMAIL);
        }
        if (strData.equals(Params.EXTRA_FROM_WELCOMEBACK)) {
            mUserId = bundle.getString(Params.EXTRA_EMAIL);
        }
        //Save List of products on screen
        Button btnSaveProductsList = null;
        btnSaveProductsList = (Button) footerView.findViewById(R.id.register_product_footer_btnSaveProducts);
        btnSaveProductsList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //saveProductItemsInAdapter();
            }
        });
        //Add a new product to the list
        Button btnAddProduct = null;
        btnAddProduct = (Button) headerView.findViewById(R.id.register_product_header_btnAddProduct);
        btnAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent addProductIntent = new Intent(RegisterCustomer_ProductManagerActivity_NOTINUSE.this, RegisterCustomer_ProductFragment_AddProductActivity.class);
                if (mUserId != null) {
                    addProductIntent.putExtra(Params.EXTRA_EMAIL, mUserId);
                }
                addProductIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_PRODUCTMANAGER);
                startActivityForResult(addProductIntent, ADD_PRODUCT_ITEM_REQUEST);
            }
        });
        goBack();
        goNext();
    }
    private void goBack(){
        ImageButton register_init_btnBack = (ImageButton)findViewById(R.id.register_product_header_btnBack);
        register_init_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void goNext(){
        ImageButton register_init_btnNext = (ImageButton)findViewById(R.id.register_product_footer_btnNext);
        register_init_btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });
    }
    //Mien Note 08/10/2022: If mProfilePhoto is sent null from other activities (due to the photo size is too big), load the photo directly from server
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        if (requestCode == ADD_PRODUCT_ITEM_REQUEST && resultCode == RESULT_OK){
            ProductItem productItem = new ProductItem(data, RegisterCustomer_ProductManagerActivity_NOTINUSE.this);

            //Incorporate the promotion percentage to the productItem
            //10-27-2019, Mien, DONE.
            mAdapter.add(productItem);
        }
    }

    @Override
    protected void onResume(){
        super.onResume();
        if (mAdapter.getCount() ==0)
            loadProductItems();
    }
    //Note 04/24/2017:
    //Issue 1: Whenever user gets off this RegisterProductManagerActivity screen, ex: Clicking Add New Product
    //System performs the saveProductItems() for each item in the Adapter. In fact the only last item in the list is being saved, others item were saved before, It is not necessary to perform saveProductItems() for these items, plus causing a performance issue.
    //Issue 2: When performing the saveProductItems() for each item in the Adapter, if any item exists in the DB, system informs user, if item doesn't exist, system also informs user. This cause a tangled business
    //Solution 1: Perform saveProductItems() when user clicks SAVE the list. Issue 1 will be resolved. For Issue 2: All of products have not been saved yet so messages can be customized.
    //Solution 2: Perform saveProductItems() after adding product to the Adapter. This saves user one click but I don't know the hidden consequences yet
    @Override
    protected void onPause(){
        super.onPause();
        if (mAdapter!=null && mAdapter.getCount()>0){
            //saveProductItemsInAdapter(mAdapter);
            //saveProductItems();
        }
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu){
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.product_menu, menu);
        return true;
    }
    /*
    private void saveProductItemsInAdapter(){
        ArrayList<ProductItem> productsList = new ArrayList<ProductItem>();
        // Add all items in the Adapter to a temp productsList
        for (int idx = 0; idx < mAdapter.getCount(); idx++){
            productItem = mAdapter.getItem(idx);
            productsList.add(idx,productItem);
        }
        // Call an Async task to delete ALL items for the current userID from DB before adding a new list of items (Mien Note 06/27/2020: NO NEED)

        // Call an Async task to save the list of items in the productsList to the DB
        // Mien Note 06/27/2020: At some point, there was some existing productItem in the adapter (these productItems would have file name, file extension NULL), and one new productItem actor chose to add (which has file name, file extension is NOT null)
        // This causes the existing productItems not being saved properly when actor selects Save. FIXED by populating filename, fileextension, filephoto when finish loading the productItems
        SaveProductListPhotoProfileAsync saveProductListPhotoProfileAsync = new SaveProductListPhotoProfileAsync(this, mUserId);
        saveProductListPhotoProfileAsync.delegate = this;
        saveProductListPhotoProfileAsync.execute(productsList);
    }
    //This override the implemented method from SaveProductPhotosAsync Task
    //Here you will receive the result (List of PhotoIds) fired from SaveProductPhotosAsync class, onPostExecute(result) method.
    //1. You'll save the list of PhotoIds to Android Storage
    //2. You'll save the list of Product Items (each product item has associated with an PhotoId)
    @Override
    public void processSavePhotoFinish(ArrayList<ProductItem> output){
        //The output here contains the list of Products, each product associated with a PhotoId that WAS saved to DB.
        //Save the image to "your-image-path/(ID).(ext)" in the file system. For ex, "/images/350.png".
        SaveProductListPhotoFileToServerAsync saveProductListPhotos = new SaveProductListPhotoFileToServerAsync(this);
        saveProductListPhotos.execute(output);
        //Save products list to the DB
        SaveProductsAsync saveProductsAsync = new SaveProductsAsync(this, mUserId);
        saveProductsAsync.execute(output);
    }
    */
    //This method is to retrieve list of products for the current/logged in user
    private void loadProductItems(){
        Bundle bundle = getIntent().getExtras();
        String userID = bundle.getString("EMAIL");
        LoadProductsAsync_ByUserId loadProductsAsyncByUserId = new LoadProductsAsync_ByUserId(this);
        loadProductsAsyncByUserId.delegate = this;
        loadProductsAsyncByUserId.execute(userID);
    }
    // Input: List of products, WITHOUT product photo
    // Output: List of products with product photo from storage
    // Process: We need to manipulate the input product list to update product photo field for each product
    // Load photo from storage and populate to each product item in the list
    @Override
    public void processLoadProductsFinish(List<ProductItem> productList){
        LoadProductListPhotoProfileAsync loadProductListPhoto =
                new LoadProductListPhotoProfileAsync(this);
        loadProductListPhoto.delegate=this;
        loadProductListPhoto.execute(productList);
    }
    //Input: list of products, WITH product photo file
    //Output: Same productList
    //Process: For each product, get the relevant photo and promotion to populate mAdapter
    //Note: parsing from json to java is errored.
    @Override
    public ArrayList<ProductItem> processLoadProductListPhotoProfileFinish(List<ProductItem> productList){
        int productCk = 0;
        FileItem fileItem = null;
        java.math.BigDecimal productPromotionPercentage = new java.math.BigDecimal(0, MathContext.DECIMAL64);
        for (ProductItem product : productList) {
            productCk       = product.getProductCk();
            //1.Get relevant photo file for each product in the list
            fileItem = product.getProductPhotoFile();
            if (fileItem!=null){
                product.setProductPhotoFile(fileItem);//Mien Note 06/28/2020: fileItem includes the fileName, fileExtension, filePhoto.
                                                        // However, we can populate fileName, fileExtension, filePhoto to avoid an extra step of decompose the fileItem
                product.setProductPhotoId(fileItem.getFileCk());
                product.setProductPhotoFileName(fileItem.getFileName());
                product.setProductPhotoFileExtension(fileItem.getFileExtension());
                //byte[] temp = AndroidFileUtils.getByteArray(fileItem, this.getApplicationContext());
                ArrayList<String> params = new ArrayList();
                params.add(0, String.valueOf(fileItem.getFileCk()));
                params.add(1, fileItem.getFileExtension());
                params.add(2, Params.IMAGE_DIR);
                LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(this);
                try {
                    byte[] temp = loadPhotoFileFromServerAsync.execute(params).get();
                    product.setProductPhoto(temp);
                } catch (ExecutionException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            //2.Get relevant promotion for each product in the list
            LoadPromotionsAsync_ByPromotionCk loadPromotionsAsyncByProductCk = new LoadPromotionsAsync_ByPromotionCk(this);
            ArrayList<Promotion> promotionList = null;
            try {
                promotionList = (ArrayList<Promotion>) loadPromotionsAsyncByProductCk.execute(productCk).get();
            } catch (ExecutionException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            for(Promotion promotion: promotionList) {
                productPromotionPercentage = promotion.getPromotionPercentage();
                product.setProductPromotionPercentage(productPromotionPercentage);
                product.setProductPromotion(promotion);
            }
            //3.Add the product with photo and promotion to the adapter
            mAdapter.add(product);
        }
        return (ArrayList<ProductItem>) productList;
    }

}
