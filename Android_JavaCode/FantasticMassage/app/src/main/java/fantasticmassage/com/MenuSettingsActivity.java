package fantasticmassage.com;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import DAO.FileItem;
import de.hdodenhof.circleimageview.CircleImageView;
import DAO.Customer;
import DAO.User;
import utility.Params;
/* Author: Mien Nguyen
 * Tested: 8/10/2022 - PASSED
 * Modified by Mien Nguyen on 6/2/2023: Changed from storing/retrieving from a local drive to S3
*/
public class MenuSettingsActivity extends Activity implements LoadCustPhotoProfileAsyncResponseInterface {
    private static final int UPDATE_ACCOUNT_REQUEST = 1;
    private TextView activity_settings_txtFullName,
                    activity_settings_txtPhone,
                    activity_settings_txtEmail;
    private CircleImageView activity_settings_imgPhoto;
    private ImageButton activity_settings_btnBack;
    private User mUser;
    private Customer mCustomer;
    private byte[] mProfilePhoto;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        getUserProfileFromPreviousActivity();
        displayAccountInfo();
        goBack();
        editAccountInfo();
    }
    private void getUserProfileFromPreviousActivity(){
        Bundle bundle = getIntent().getExtras();
        String strData = bundle.getString("EXTRA");
        if (strData.equals("FROM_MAP")) {
            mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
            mCustomer = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            mProfilePhoto = (byte[]) getIntent().getByteArrayExtra(Params.EXTRA_CUSTOMERPHOTO);
        }
    }
    private void displayAccountInfo(){
        activity_settings_imgPhoto = (CircleImageView) findViewById(R.id.activity_settings_imgPhoto);
        activity_settings_txtFullName = (TextView) findViewById(R.id.activity_settings_txtFullName);
        activity_settings_txtPhone = (TextView) findViewById(R.id.activity_settings_txtPhone);
        activity_settings_txtEmail = (TextView) findViewById(R.id.activity_settings_txtEmail);
        if (mProfilePhoto!=null) {
            activity_settings_imgPhoto.setImageBitmap(BitmapFactory.decodeByteArray(mProfilePhoto, 0, mProfilePhoto.length));
        } else {//Mien Note 08/06/2022: The mProfilePhoto could be null. If so, load the photo from server.
            System.out.println("Inside MenuSettingsActivity, mProfilePhoto == null");
            int fileCk = mCustomer.getPhotoId();
            LoadCustPhotoProfileAsync loadCustPhotoProfileAsync = new LoadCustPhotoProfileAsync(this);
            loadCustPhotoProfileAsync.delegate = this;
            loadCustPhotoProfileAsync.execute(fileCk);
        }
        if(mCustomer!=null) {
            activity_settings_txtFullName.setText(mCustomer.getFirstName() + " " + mCustomer.getLastName());
        }
        if(mUser!=null) {
            activity_settings_txtPhone.setText(mUser.getPhone());
            activity_settings_txtEmail.setText(mUser.getUserId());
        }
    }
    private void goBack(){
        activity_settings_btnBack = (ImageButton) findViewById(R.id.activity_settings_btnBack);
        activity_settings_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent returnIntent = new Intent();
                returnIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
                returnIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
                if (mProfilePhoto!=null){
                    returnIntent.putExtra(Params.EXTRA_CUSTOMERPHOTO, mProfilePhoto);
                }
                returnIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_MENUSETTINGS);
                setResult(Activity.RESULT_OK, returnIntent);
                finish();
            }
        });
    }
    private void editAccountInfo(){
        activity_settings_imgPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent registerCustomerIntent = new Intent(MenuSettingsActivity.this, RegisterCustomerActivity_Customer.class);
                registerCustomerIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
                registerCustomerIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_MENUSETTINGS);
                startActivityForResult(registerCustomerIntent, UPDATE_ACCOUNT_REQUEST);
                /*
                Intent editAccountIntent = new Intent(MenuSettingsActivity.this, EditAccountActivity.class);
                //Send mUser and mCustomer to the EditAccount screen
                editAccountIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
                editAccountIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
                if (mProfilePhoto!=null){
                    editAccountIntent.putExtra(Params.EXTRA_CUSTOMERPHOTO, mProfilePhoto);
                }
                editAccountIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_MENUSETTINGS);
                startActivityForResult(editAccountIntent, UPDATE_ACCOUNT_REQUEST);
                */
            }
        });
    }
    //Mien Note 08/10/2022: If mProfilePhoto is sent null from other activities (due to the photo size is too big), load the photo directly from server
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == UPDATE_ACCOUNT_REQUEST && resultCode == RESULT_OK && data != null) {
            mCustomer = (Customer) data.getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            mUser = (User) data.getSerializableExtra(Params.EXTRA_USERPROFILE);
            mProfilePhoto = (byte[]) data.getByteArrayExtra(Params.EXTRA_CUSTOMERPHOTO);
            if (mProfilePhoto!=null) {
                activity_settings_imgPhoto.setImageBitmap(BitmapFactory.decodeByteArray(mProfilePhoto, 0, mProfilePhoto.length));
            } else{
                System.out.println("Inside MapsActivity, onActivityResult, mProfilePhoto == null, loading photo directly from server");
                int fileCk = mCustomer.getPhotoId();
                LoadCustPhotoProfileAsync loadCustPhotoProfileAsync = new LoadCustPhotoProfileAsync(this);
                loadCustPhotoProfileAsync.delegate = this;
                loadCustPhotoProfileAsync.execute(fileCk);
            }
        }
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
            } catch (ExecutionException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            if (mProfilePhoto != null) {
                Bitmap bitmap = BitmapFactory.decodeByteArray(mProfilePhoto, 0, mProfilePhoto.length);
                activity_settings_imgPhoto.setImageBitmap(bitmap);
            }
        }
    }

    @Override
    public void processLoadArtistPhotoProfileFinish(FileItem fileItem) {

    }
}
