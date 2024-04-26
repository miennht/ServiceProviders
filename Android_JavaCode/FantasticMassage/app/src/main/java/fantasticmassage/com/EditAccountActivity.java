package fantasticmassage.com;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import DAO.FileItem;
import de.hdodenhof.circleimageview.CircleImageView;
import DAO.User;
import DAO.Customer;
import utility.Params;
 /* Author: Mien Nguyen
 * Tested: 8/10/2022 - PASSED
 * Modified by Mien Nguyen on 6/2/2023: Changed from storing/retrieving from a local drive to S3
 */
public class EditAccountActivity extends Activity implements LoadCustomerAsyncResponseInterface,
         UpdateCustomerAsyncResponseInterface, LoadCustPhotoProfileAsyncResponseInterface, SaveCustPhotoAsyncResponseInterface {
    private static final int UPDATE_FIRSTNAME_REQUEST   = 1;
    private static final int UPDATE_LASTNAME_REQUEST    = 2;
    private static final int UPDATE_PHONE_REQUEST       = 3;
    private static final int UPDATE_EMAIL_REQUEST       = 4;
    private static final int UPDATE_PASSWORD_REQUEST    = 5;
    private static final int UPDATE_PHOTO_REQUEST       = 6;
    private User        mUser;
    private Customer    mCustomer;
    private byte[]      mProfilePhoto;
    private LinearLayout activity_edit_account_lytFirstName,
            activity_edit_account_lytLastName,
            activity_edit_account_lytPhone;
    private EditText activity_edit_account_edtFirstName,
            activity_edit_account_edtLastName,
            activity_edit_account_edtPhone;
    private ImageButton activity_edit_account_btnBack;
    private CircleImageView activity_edit_account_imgPhoto;
    private ProgressDialog update_prgDialog;
    // photoSavingParamList holds parameters to invoke a WS to save Customer's photo to DB
    private ArrayList photoSavingParamList;
    @Override
    protected void onSaveInstanceState(Bundle InstanceState) {
        super.onSaveInstanceState(InstanceState);
        InstanceState.clear();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_account);
        update_prgDialog = new ProgressDialog(this);
        update_prgDialog.setMessage("Updating...");
        update_prgDialog.setCancelable(false);
        getUserProfileFromPreviousActivity();
        displayCustomerInfo();
        updateCustomerInfo();
        goBack();
    }
    private void getUserProfileFromPreviousActivity(){
        Bundle bundle = getIntent().getExtras();
        String strData = bundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_MAP)) {
            mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
            mCustomer = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            mProfilePhoto = (byte[]) getIntent().getByteArrayExtra(Params.EXTRA_CUSTOMERPHOTO);
        }
        if (strData.equals(Params.EXTRA_FROM_MENUSETTINGS)) {
            mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
            mCustomer = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            mProfilePhoto = (byte[]) getIntent().getByteArrayExtra(Params.EXTRA_CUSTOMERPHOTO);
        }
    }
    private void displayCustomerInfo(){
        if(mCustomer!=null) {
            activity_edit_account_imgPhoto = (CircleImageView) findViewById(R.id.activity_edit_account_imgPhoto);
            activity_edit_account_edtFirstName = (EditText) findViewById(R.id.activity_edit_account_edtFirstName);
            activity_edit_account_edtLastName = (EditText) findViewById(R.id.activity_edit_account_edtLastName);
            activity_edit_account_edtPhone = (EditText) findViewById(R.id.activity_edit_account_edtPhone);
            if (mProfilePhoto != null) {
                activity_edit_account_imgPhoto.setImageBitmap(BitmapFactory.decodeByteArray(mProfilePhoto, 0, mProfilePhoto.length));
            } else {//Mien Note 08/06/2022: The mProfilePhoto could be null. If so, load the photo from server.
                System.out.println("Inside EditAccountActivity, mProfilePhoto == null");
                int fileCk = mCustomer.getPhotoId();
                LoadCustPhotoProfileAsync loadCustPhotoProfileAsync = new LoadCustPhotoProfileAsync(this);
                loadCustPhotoProfileAsync.delegate = this;
                loadCustPhotoProfileAsync.execute(fileCk);
            }
            activity_edit_account_edtFirstName.setText(mCustomer.getFirstName());
            activity_edit_account_edtLastName.setText(mCustomer.getLastName());
            activity_edit_account_edtPhone.setText(mUser.getPhone());
        }
    }
    private void updateCustomerInfo(){
        activity_edit_account_lytFirstName = (LinearLayout) findViewById(R.id.activity_edit_account_lytFirstName);
        activity_edit_account_lytLastName = (LinearLayout) findViewById(R.id.activity_edit_account_lytLastName);
        activity_edit_account_lytPhone = (LinearLayout) findViewById(R.id.activity_edit_account_lytPhone);
        activity_edit_account_imgPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updatePhoto();
            }
        });
        activity_edit_account_edtFirstName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateFirstName();
            }
        });
        activity_edit_account_lytFirstName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateFirstName();
            }
        });
        activity_edit_account_edtLastName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateLastName();
            }
        });
        activity_edit_account_lytLastName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateLastName();
            }
        });
        activity_edit_account_edtPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updatePhone();
            }
        });
        activity_edit_account_lytPhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updatePhone();
            }
        });
    }
    private void goBack(){
        activity_edit_account_btnBack = (ImageButton) findViewById(R.id.activity_edit_account_btnBack);
        activity_edit_account_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Send mUser, mCustomer back
                Intent returnIntent = new Intent();
                returnIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
                returnIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
                if(mProfilePhoto!=null) {
                    if (mProfilePhoto.length < Params.PARAM_FMS_IMAGE_LIMIT_SIZE) {
                        returnIntent.putExtra(Params.EXTRA_CUSTOMERPHOTO, mProfilePhoto);
                    } else {
                        System.out.println("Inside EditAccountInfo activity, goBack(), profilePhoto is more than 1B");
                        mProfilePhoto = null;
                    }
                }
                returnIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_EDITACCOUNT);
                finish();
            }
        });
    }
    //10/06/2019 - Mien - NOTE: The system scratch if users select a large photo.
    //10/06/2019 - Mien - NOTE: The System doesn't compare if the user selects a new photo, always save a new ATXR_CK to DB and a new file to Android Storage
    //08/06/2022 - Mien - NOTE: If the photo is big, instead of binding the byte[] profilePhoto to the intent, binding the image path. NEED TO TEST.
    private void updatePhoto(){
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent,"Select image"), UPDATE_PHOTO_REQUEST);
    }
    private void updateFirstName(){
        Intent firstNameIntent = new Intent(this, EditFirstName.class);
        firstNameIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        firstNameIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        startActivityForResult(firstNameIntent,UPDATE_FIRSTNAME_REQUEST);
    }
    private void updateLastName(){
        Intent firstNameIntent = new Intent(this, EditLastName.class);
        firstNameIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        firstNameIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        startActivityForResult(firstNameIntent,UPDATE_LASTNAME_REQUEST);
    }
    private void updatePhone(){
        Intent phoneIntent = new Intent(this, EditPhoneActivity.class);
        phoneIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        phoneIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        startActivityForResult(phoneIntent,UPDATE_PHONE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == UPDATE_PHOTO_REQUEST && resultCode == RESULT_OK && data != null) {
            displayAndSavePhoto(data);
        }
        if (requestCode == UPDATE_FIRSTNAME_REQUEST && resultCode == RESULT_OK && data != null) {
            mCustomer = (Customer) data.getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            activity_edit_account_edtFirstName.setText(mCustomer.getFirstName().toString());
        }
        if (requestCode == UPDATE_LASTNAME_REQUEST && resultCode == RESULT_OK && data != null) {
            mCustomer = (Customer) data.getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            activity_edit_account_edtLastName.setText(mCustomer.getLastName().toString());
        }
        if (requestCode == UPDATE_PHONE_REQUEST && resultCode == RESULT_OK && data != null) {
            mUser = (User) data.getSerializableExtra(Params.EXTRA_USERPROFILE);
            activity_edit_account_edtPhone.setText(mUser.getPhone().toString());
        }

    }
    private void displayAndSavePhoto(Intent data){
        byte[] selectedPhoto = null;
        String selectedPhotoFileName = null;
        String selectedPhotoFileExtension = null;
        String selectedPhotoFileSize = null;
        /*
         * Get the file's content URI from the incoming Intent,
         * then query the server app to get the file's name, file's extension and file's size
        */
        Uri uri = data.getData();
        Cursor returnCursor = getContentResolver().query(uri, null, null, null, null);
        int nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
        int sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE);
        if (returnCursor.moveToFirst()) {
            String fileNameTmp = returnCursor.getString(nameIndex);
            selectedPhotoFileName = fileNameTmp.substring(0, fileNameTmp.lastIndexOf("."));
            selectedPhotoFileExtension = fileNameTmp.substring(fileNameTmp.lastIndexOf(".")+1); // Extension without dot jpg, png
            //productPhotoFileExtension = productPhotoFileName.substring(productPhotoFileName.lastIndexOf(".")); // Extension with dot .jpg, .png
            selectedPhotoFileSize = Long.toString(returnCursor.getLong(sizeIndex));
            System.out.println("selectedPhotoFileName: " + selectedPhotoFileName + " selectedPhotoFileExtension: " + selectedPhotoFileExtension + " selectedPhotoFileSize: " + selectedPhotoFileSize);
        }
        try {
            // Display the selected image to the ImageView
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(),uri);
            activity_edit_account_imgPhoto.setImageBitmap(bitmap);
            // Convert the selected file to byte[]
            if (activity_edit_account_imgPhoto.getDrawable()!= null) {
                //Convert the ImageView to Bitmap first
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                selectedPhoto = baos.toByteArray();
                System.out.println("Inside EditAccountActivity, selectedPhoto: " + selectedPhoto);
            } else selectedPhoto = null;
        } catch (IOException e) {
            e.printStackTrace();
        }
        //1. If the user selected an image for customer then using saveCustPhotoAsync to save photo file name and extension to DB first.
        // The photoID will be populated to the params once the saveCustPhotoAsync task is successful.
        if (selectedPhoto!=null){
            photoSavingParamList = new ArrayList();
            photoSavingParamList.add(Customer.ARR_FILE_NAME,selectedPhotoFileName);
            photoSavingParamList.add(Customer.ARR_FILE_EXTENSION,selectedPhotoFileExtension);
            photoSavingParamList.add(Customer.ARR_PHOTO_MODIFY_USER,mUser.getUserId());
            photoSavingParamList.add(Customer.ARR_PHOTO_ID,null);
            photoSavingParamList.add(Customer.ARR_PHOTO_BITMAP,selectedPhoto);
            photoSavingParamList.add(Customer.ARR_FILE_DIR,Params.IMAGE_DIR);
            photoSavingParamList.add(Customer.ARR_S3_BUCKET,Params.AWS_S3_BUCKET);
            //Save the customer photo to the global variable mProfilePhoto
            mProfilePhoto = selectedPhoto;

            System.out.println("Inside EditAccountActivity, mProfilePhoto: " + mProfilePhoto);
            //Call async task to save customer photo to the DB
            SaveCustPhotoAsync saveCustPhotoAsync = new SaveCustPhotoAsync();
            saveCustPhotoAsync.delegate = this;
            saveCustPhotoAsync.execute(photoSavingParamList);
        }
    }
    //Here you will receive the result (PhotoId) fired from SaveCustPhotoAsync class.
    //1. You'll save the PhotoId to Android storage
    //2. You'll save the Customer Item with the PhotoId returned
    @Override
    public void processSaveCustPhotoFinish(int output){
        if (output!=mCustomer.getPhotoId()){
            System.out.println("Inside processSavePhotoFinish, output: " + output + ", mCustomer.getPhotoId(): " + mCustomer.getPhotoId());
            //Mien 09/24/2017: The Dialog below causes leaking window
            photoSavingParamList.set(Customer.ARR_PHOTO_ID,output);
            //Get the last insert id from that query. Save the image to "your-image-path/(ID).(ext)" in the file system. For ex, "/images/350.png".
            AWS_SaveFileToS3BucketAsync aws_saveFileToS3BucketAsync = new AWS_SaveFileToS3BucketAsync(this);
            aws_saveFileToS3BucketAsync.execute(photoSavingParamList);
            //SavePhotoFileToServerAsync savePhotoFileToServerAsync = new SavePhotoFileToServerAsync(this);
            //savePhotoFileToServerAsync.execute(photoSavingParamList);
            //Save the newPhotoId to global mCustomer
            mCustomer.setPhotoId(output);
            //Call webservice to save the customer to DB
            UpdateCustomerAsync updateCustomerAsync = new UpdateCustomerAsync(EditAccountActivity.this);
            updateCustomerAsync.delegate = this;
            updateCustomerAsync.execute(mCustomer);
        }
    }

    @Override
    public void processUpdateCustomerFinish(ArrayList<Integer> updatedCustomerIds){
        Intent returnIntent = new Intent();
        returnIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        returnIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        if(mProfilePhoto!=null) {
            if (mProfilePhoto.length < Params.PARAM_FMS_IMAGE_LIMIT_SIZE) {
                returnIntent.putExtra(Params.EXTRA_CUSTOMERPHOTO, mProfilePhoto);
            } else {
                System.out.println("Inside EditAccountInfo activity, processUpdateCustomerFinish(), profilePhoto is more than 1B");
                mProfilePhoto = null;
            }
        }
        returnIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_EDITACCOUNT);
        setResult(Activity.RESULT_OK, returnIntent);
    }
    @Override
    public void processLoadCustomerFinish(Customer output){

    }
    @Override
    public void processLoadCustPhotoProfileFinish(FileItem fileItem) {
        if (fileItem == null)
            return;
        else {
            ArrayList<String> params = new ArrayList();
            params.add(0, String.valueOf(fileItem.getFileCk()));
            params.add(1, fileItem.getFileExtension());
            params.add(2, Params.IMAGE_DIR);
            params.add(3,Params.AWS_S3_BUCKET);
            AWS_LoadFileFromS3BucketAsync aws_loadFileFromS3BucketAsync = new AWS_LoadFileFromS3BucketAsync(this);
            //LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(this);
            try {
                mProfilePhoto = aws_loadFileFromS3BucketAsync.execute(params).get();
                //mProfilePhoto = loadPhotoFileFromServerAsync.execute(params).get();
            } catch (ExecutionException|InterruptedException e) {
                e.printStackTrace();
            }
            if (mProfilePhoto != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(mProfilePhoto, 0, mProfilePhoto.length);
                activity_edit_account_imgPhoto.setImageBitmap(bitmap);
            }
        }
    }

    @Override
    public void processLoadArtistPhotoProfileFinish(FileItem fileItem) {

    }

 }
