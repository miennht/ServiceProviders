package fantasticmassage.com;

import android.annotation.SuppressLint;
import android.app.DialogFragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;

import DAO.Customer;
import DAO.FileItem;
import DAO.SharedViewModel;
import DAO.User;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import utility.Params;
import utility.UISettings;
import utility.Utils;

import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.ExecutionException;

import static android.app.Activity.RESULT_OK;

/**
 * Author: Mien Nguyen
 * Created: 4/30/2021
 * Tested: 8/10/2022 - PASSED
 * Modified by Mien Nguyen on 6/2/2023: Changed from storing/retrieving from a local drive to S3
 */
public class RegisterCustomer_ProfileFragment extends Fragment implements LoadCustomerAsyncResponseInterface,
                                                                            LoadCustPhotoProfileAsyncResponseInterface,
                                                                            SaveCustPhotoAsyncResponseInterface{
    private static final String saveCustomerDetailsUrl = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/customer/doregister/customerdetails";
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final String ARG_PARAM1 = "param1";

    private EditText    register_cust1_edtFirstName,
                        register_cust1_edtLastName,
                        register_cust1_edtTitle,
                        register_cust1_edtBirthDate,
                        register_cust1_edtAdd1,
                        register_cust1_edtAdd2,
                        register_cust1_edtZip,
                        register_cust1_edtCounty;
    private ImageView	register_cust1_imgPhoto;
    private RadioGroup  register_cust1_rdgGender;
    private RadioButton register_cust1_rdoFemale,
                        register_cust1_rdoMale,
                        register_cust1_rdoOther;
    private CustomSpinner register_cust1_spnCountry,
                        register_cust1_spnState,
                        register_cust1_spnCity;
    private Button      register_cust1_btnNext;
    private ImageButton register_cust1_btnCancel;
    private AlertDialogFragment     mAlertDialog;
    private CountryStateCitySpinner spnCountryStateCity;
    private ProgressDialog          register_customer_prgDialog;

    private static Context  mContext;
    private static Bundle   mBundle;
    private static User     mUser;
    private String custCat = null;
    private Customer mCustomer;
    private FileItem mCustomerPhotoFileItem;
    private int     mCustomerPhotoFileId;
    private String  mCustomerPhotoFileName;
    private String  mCustomerPhotoFileExtension;
    private String  mCustomerPhotoFileSize;
    private byte[]  mCustomerPhoto;
    // params holds parameters to invoke a WS to save the Customer to DB
    //private RequestParams custSavingParams;
    private ArrayList custSavingParams;
    // photoSavingParamList holds parameters to invoke a WS to save Customer's photo to DB
    private ArrayList photoSavingParamList;
    // latLngSavingParamList holds parameters to invoke a WS to calculate Customer's Lat & Lng
    private ArrayList latLngSavingParamList;
    private String resultString;
    private boolean isSuccess = false;
    //Params to send fragment content to other fragment
    SharedViewModel viewModel;
    public RegisterCustomer_ProfileFragment() {
    }
    public static RegisterCustomer_ProfileFragment newInstance(Context context, Bundle bundle) {
        RegisterCustomer_ProfileFragment fragment = new RegisterCustomer_ProfileFragment();
        mContext = context;
        Bundle args = new Bundle();
        args.putBundle(ARG_PARAM1, bundle);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mBundle = getArguments().getBundle(ARG_PARAM1);
        }
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_register_customer_profile, container, false);
        UISettings.setupUI(rootView.findViewById(R.id.fragment_register_customer_profile),getActivity());
        declareAndInitializeData(rootView);
        return rootView;
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(getActivity()).get(SharedViewModel.class);
        if(mUser!=null){
            viewModel.setUser(mUser);
        }
    }
    private void declareAndInitializeData(View rootView){
        register_cust1_edtFirstName = (EditText)rootView.findViewById(R.id.register_cust1_edtFirstName);
        register_cust1_edtLastName = (EditText)rootView.findViewById(R.id.register_cust1_edtLastName);
        register_cust1_edtTitle = (EditText)rootView.findViewById(R.id.register_cust1_edtTitle);
        register_cust1_rdgGender = (RadioGroup) rootView.findViewById(R.id.register_cust1_rdgGender);
        register_cust1_rdoFemale = (RadioButton) rootView.findViewById(R.id.register_cust1_rdoFemale);
        register_cust1_rdoMale = (RadioButton) rootView.findViewById(R.id.register_cust1_rdoMale);
        register_cust1_rdoOther = (RadioButton) rootView.findViewById(R.id.register_cust1_rdoOther);
        register_cust1_imgPhoto = (ImageView) rootView.findViewById(R.id.register_cust1_imgPhoto);
        register_cust1_edtBirthDate = (EditText)rootView.findViewById(R.id.register_cust1_edtBirthDate);
        register_cust1_edtAdd1 = (EditText)rootView.findViewById(R.id.register_cust1_edtAdd1);
        register_cust1_edtAdd2 = (EditText)rootView.findViewById(R.id.register_cust1_edtAdd2);
        register_cust1_spnCountry = (CustomSpinner)rootView.findViewById(R.id.register_cust1_spnCountry);
        register_cust1_spnState = (CustomSpinner)rootView.findViewById(R.id.register_cust1_spnState);
        register_cust1_spnCity = (CustomSpinner)rootView.findViewById(R.id.register_cust1_spnCity);
        register_cust1_edtZip = (EditText)rootView.findViewById(R.id.register_cust1_edtZip);
        register_cust1_edtCounty = (EditText)rootView.findViewById(R.id.register_cust1_edtCounty);
        register_cust1_btnNext = (Button)rootView.findViewById(R.id.register_cust1_btnNext);
        register_cust1_btnCancel = (ImageButton)rootView.findViewById(R.id.register_cust1_btnCancel);
        spnCountryStateCity = new CountryStateCitySpinner(register_cust1_spnCountry, register_cust1_spnState, register_cust1_spnCity, getActivity());
        spnCountryStateCity.isCountryStandardalone = false;//Country is in conjunction with State and City
        spnCountryStateCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        register_cust1_imgPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                browseImage();
            }
        });
        register_cust1_edtBirthDate.setOnClickListener(new View.OnClickListener(){
            @SuppressLint("NewApi")
            @Override
            public void onClick(View v){
				/*Note: MienNguyen 02/28/2017 Inside the DatePickerFragment, the method onDateSet will be called back
				 * to this DatePickerActivity.onDateSet() to update the UI. It is specified for one field, not generic, can't discriminate
				 * which field the DatePickerDialog is shown for. Therefore, I selected the way to override the onDateSet method in the main activity like below
				// Create a new DatePickerFragment
				DialogFragment newFragment = new DatePickerFragment();
				System.out.println("Inside btnChangeBirthDate onClick, newDialogFragment: " + newFragment);
				// Display DatePickerFragment
				newFragment.show(getFragmentManager(), "DatePicker");
				*/
                DialogFragment newFragment = new DatePickerFragment() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        String strSelectedDate = month + 1 + "/" + day + "/" + year;//Mien note 11/30/2023: The "/" turns to "\/" when going through JSON, cause error
                                                                                    //This birthday will be parsed and formatted to ("MMM dd, yyyy")
                        register_cust1_edtBirthDate.setText(strSelectedDate);
                    }
                };
                newFragment.show(getActivity().getFragmentManager(), "DatePicker");
            }
        });
        register_customer_prgDialog = new ProgressDialog(mContext);
        register_customer_prgDialog.setMessage("Please wait...");
        register_customer_prgDialog.setCancelable(false);
        //This is to check if the customer was registered before.
        String strData 	= mBundle.getString(Params.EXTRA);
        String userID 	= mBundle.getString(Params.EXTRA_EMAIL); // This userID has to exist in USUS table
        if (strData.equals(Params.EXTRA_FROM_REGISTER)) {//If the actor selected to register from scratch, display a fresh CustomerRegister screen
            mUser = getUser(userID);
            spnCountryStateCity.getInitialDataSpinners();
        } else if (strData.equals(Params.EXTRA_FROM_LOGIN)) {//Else, obtain the userprofile from the previous screen(either Login or WelcomeBack or Map or MenuSettings)
                                                            //Login or WelcomeBack is for Therapist. Map or MenuSettings is for Customer)
            mUser = (User) getActivity().getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        } else if (strData.equals(Params.EXTRA_FROM_WELCOMEBACK)) {
            mUser = (User) getActivity().getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        } else if (strData.equals(Params.EXTRA_FROM_MAP)){//User has NOT had a customer profile, display a fresh CustomerRegister screen
            mUser = (User) getActivity().getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
            spnCountryStateCity.getInitialDataSpinners();
        } else if (strData.equals(Params.EXTRA_FROM_MENUSETTINGS)){//User HAS a customer profile
            mUser = (User) getActivity().getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        }
        //If user logged in, then either he is already a customer or a fresh registration
        if (mUser != null) {
            custCat = mUser.getCategory();
            //if (custCat.equals(Params.PARAM_CUST_CATEGORY_CUSTOMER)) {
                //register_cust1_btnNext.setText("Save/Login >>");
            //}
            LoadCustomerAsync_ByUserId loadCustomerAsyncByUserId = new LoadCustomerAsync_ByUserId(mContext);
            loadCustomerAsyncByUserId.delegate = this;
            loadCustomerAsyncByUserId.execute(mUser.getUserId());
        }
        register_cust1_btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAlertDialog = new AlertDialogFragment();
                mAlertDialog.getConfirmDialog(mContext, "Customer Registration", "Are you sure you want to exit?", "YES", "NO", false, new AlertInterface(){
                    public void positiveMethod(DialogInterface dialog, int id){
                        Bundle bundle 	= getActivity().getIntent().getExtras();
                        String strData = bundle.getString(Params.EXTRA);
                        if (custCat.equals("C")) {
                            if (strData.equals(Params.EXTRA_FROM_MAP))
                                goBack();
                            if (strData.equals(Params.EXTRA_FROM_MENUSETTINGS))
                                goBack();
                            else gotoLogin();//User (Customer) registers from scratch or FROM_WELCOMEBACK or FROM_LOGIN
                        }
                        else //User (Therapist) registers from scratch or FROM_WELCOMEBACK or FROM_LOGIN
                            gotoLogin();
                    }
                    public void negativeMethod(DialogInterface dialog, int id){
                        dialog.dismiss();
                    }
                });
            }
        });
        register_cust1_btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean isRegisterCustomerSuccess = registerCustomer();
            }
        });
    }
    @Override
    public void processLoadCustomerFinish(final Customer output){
        if (output!=null && output.getCustomerCk()!=0){
            mCustomer = output;
            displayCustomerInfo(mCustomer);
        }else {
            mCustomer = null;
        }
    }
    private void displayCustomerInfo(Customer customer){
        register_cust1_edtFirstName.setText(customer.getFirstName());
        register_cust1_edtLastName.setText(customer.getLastName());
        register_cust1_edtTitle.setText(customer.getTitle());
        String custGender = customer.getSex();
        if (custGender.equals("M")) {
            custGender = "Male";
            register_cust1_rdoMale.setChecked(true);
        } else if (custGender.equals("F")) {
            custGender = "Female";
            register_cust1_rdoFemale.setChecked(true);
        } else {
            custGender = "Other";
            register_cust1_rdoOther.setChecked(true);
        }
        //Mien note 11/30/2023: Customer's birthday had been saved as 'mm/dd/yyyy" and has been changed from "mm/dd/yyyy" to "MMM DD, YYYY" to avoid the error causing by "/" in Tomcat 8
        //If it was saved as MMM, DD YYYY, use MMM DD, YYYY pattern convert customer's birthday to display to the text field as mm/dd/yyyy
        String custBirthday = mCustomer.getBirthday();
        Date date = null;
        if(!custBirthday.equals("")) {
            if (!custBirthday.contains("/")) {
                try {
                    date = (Date) Utils.JAVA_SDF_WITHOUT_TIME1.parse(custBirthday);
                    custBirthday = Utils.JAVA_SDF_WITHOUT_TIME3.format(date);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }
        System.out.println("Inside RegisterCustomer_profileFragment, custBirthday:" + custBirthday);
        register_cust1_edtBirthDate.setText(custBirthday);

        register_cust1_edtAdd1.setText(mCustomer.getAdd1());
        register_cust1_edtAdd2.setText(mCustomer.getAdd2());
        String custCountry = customer.getCountry();
        String custState = customer.getState();
        String custCity = customer.getCity();
        System.out.println("Inside RegisterCustomer_ProfileFragment, displayCustomerInfo, custCity: " + custCity);
        if (Utility.isNotNull(custCountry)&&Utility.isNotNull(custState)&&Utility.isNotNull(custCity)) {
            spnCountryStateCity.setDataForSpinners(custCountry, custState, custCity);
        } else {
            spnCountryStateCity.getInitialDataSpinners();
        }
        register_cust1_edtZip.setText(mCustomer.getZip());
        register_cust1_edtCounty.setText(mCustomer.getCounty());

        //Invoke an AsyncTask to obtain the customer profilePhoto from DB
        mCustomerPhotoFileId = customer.getPhotoId();
        LoadCustPhotoProfileAsync loadCustPhotoProfileAsync = new LoadCustPhotoProfileAsync(mContext);
        loadCustPhotoProfileAsync.delegate = this;
        loadCustPhotoProfileAsync.execute(mCustomerPhotoFileId);
    }
    @Override
    public void processLoadCustPhotoProfileFinish(FileItem fileItem){
        //Convert profilePhoto to byte[] and show it to the screen
        Bitmap bitmap;
        if(fileItem!=null){
            ArrayList<String> params = new ArrayList();
            params.add(0, String.valueOf(fileItem.getFileCk()));
            params.add(1, fileItem.getFileExtension());
            params.add(2, Params.IMAGE_DIR);
            params.add(3,Params.AWS_S3_BUCKET);

            AWS_LoadFileFromS3BucketAsync aws_loadFileFromS3BucketAsync = new AWS_LoadFileFromS3BucketAsync(mContext);
            //LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(mContext);
            try {
                mCustomerPhoto = aws_loadFileFromS3BucketAsync.execute(params).get();
                //mCustomerPhoto = loadPhotoFileFromServerAsync.execute(params).get();
            } catch (ExecutionException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println("Inside RegisterCustomer_ProfileFragment, processLoadCustPhotoProfileFinish, mCustomerPhoto: " + mCustomerPhoto);
        }
        if (mCustomerPhoto !=null) {
            bitmap = BitmapFactory.decodeByteArray(mCustomerPhoto, 0, mCustomerPhoto.length);
            register_cust1_imgPhoto.setImageBitmap(bitmap);
            mCustomerPhotoFileName = fileItem.getFileName();
            mCustomerPhotoFileExtension = fileItem.getFileExtension();
        }
        //Save the fileItem for later user in ManageOrdersActivity/OrderFragment
        mCustomerPhotoFileItem = fileItem;
        if(mCustomerPhotoFileItem!=null) {
            viewModel.setFileItem(mCustomerPhotoFileItem);
        }
    }
    @Override
    public void processLoadArtistPhotoProfileFinish(FileItem fileItem){

    }
    public void browseImage(){
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent,"Select image"), PICK_IMAGE_REQUEST);
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null){
            /*
             * Get the file's content URI from the incoming Intent,
             * then query the server app to get the file's name, file's extension and file's size
             */
            Uri uri = data.getData();
            Cursor returnCursor = mContext.getContentResolver().query(uri, null, null, null, null);
            int nameIndex = returnCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            int sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE);
            if (returnCursor.moveToFirst()) {
                String fileNameTmp = returnCursor.getString(nameIndex);
                mCustomerPhotoFileName = fileNameTmp.substring(0, fileNameTmp.lastIndexOf("."));
                mCustomerPhotoFileExtension = fileNameTmp.substring(fileNameTmp.lastIndexOf(".")+1); // Extension without dot jpg, png
                //productPhotoFileExtension = productPhotoFileName.substring(productPhotoFileName.lastIndexOf(".")); // Extension with dot .jpg, .png
                mCustomerPhotoFileSize = Long.toString(returnCursor.getLong(sizeIndex));
            }
            try {
                // Display the selected image to the ImageView
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(mContext.getContentResolver(),uri);
                register_cust1_imgPhoto.setImageBitmap(bitmap);
                // Convert the selected file to byte[]
                if (register_cust1_imgPhoto.getDrawable()!= null) {
                    //Convert the ImageView to Bitmap first
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos);
                    mCustomerPhoto = baos.toByteArray();
                } else
                    mCustomerPhoto = null;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    private boolean registerCustomer(){
        resultString 		= "";
        isSuccess 			= false;
        String userID 	= mUser.getUserId();
        String email 	= userID;
        String mobile 	= mUser.getPhone();
        //Other data comes from the current screen
        String firstName 	= (register_cust1_edtFirstName.getText().toString().trim()!=null) ?
                register_cust1_edtFirstName.getText().toString().trim():"";
        String lastName 	= (register_cust1_edtLastName.getText().toString().trim()!=null) ?
                register_cust1_edtLastName.getText().toString().trim():"";
        String title 		= (register_cust1_edtTitle.getText().toString().trim()!=null) ?
                register_cust1_edtTitle.getText().toString().trim():"";
        String gender 		= getGender();
        String birthDate 	= (register_cust1_edtBirthDate.getText().toString().trim()!=null) ?
                register_cust1_edtBirthDate.getText().toString().trim():"";
        String address1 	= (register_cust1_edtAdd1.getText().toString().trim()!=null) ?
                register_cust1_edtAdd1.getText().toString().trim():"";
        String address2 	= (register_cust1_edtAdd2.getText().toString().trim()!=null) ?
                register_cust1_edtAdd2.getText().toString().trim():"";
        String country 		= (register_cust1_spnCountry!=null && register_cust1_spnCountry.getSelectedItem()!=null) ?
                register_cust1_spnCountry.getSelectedItem().toString(): "";
        String state 		= (register_cust1_spnState!=null && register_cust1_spnState.getSelectedItem()!=null) ?
                register_cust1_spnState.getSelectedItem().toString(): "";
        String city 		= (register_cust1_spnCity!=null && register_cust1_spnCity.getSelectedItem()!=null) ?
                register_cust1_spnCity.getSelectedItem().toString(): "";
        String zip 			= (register_cust1_edtZip.getText().toString().trim()!=null)?
                register_cust1_edtZip.getText().toString().trim():"";
        String county 		= (register_cust1_edtCounty.getText().toString().trim()!=null)?
                register_cust1_edtCounty.getText().toString().trim():"";

        //custSavingParams = new RequestParams();
        if (Utility.isNotNull(userID)) {
            custSavingParams = new ArrayList<>();
            custSavingParams.add(Customer.ARR_CUST_CK, null);//index 0, need to add to the array list in order
            custSavingParams.add(Customer.ARR_USER_ID, userID);
            custSavingParams.add(Customer.ARR_CUST_LAST_NAME, lastName);
            custSavingParams.add(Customer.ARR_CUST_FIRST_NAME, firstName);
            custSavingParams.add(Customer.ARR_CUST_TITLE, title);
            custSavingParams.add(Customer.ARR_CUST_SEX, gender);
            custSavingParams.add(Customer.ARR_CUST_PHOTO, null);
            if(!birthDate.equals("")) {
                Date date = null;
                try {
                    date = (Date) Utils.JAVA_SDF_WITHOUT_TIME3.parse(birthDate);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                birthDate = Utils.JAVA_SDF_WITHOUT_TIME1.format(date);
            }
            System.out.println("Inside RegisterCustomer_profileFragment, birthDate:" + birthDate);
            custSavingParams.add(Customer.ARR_CUST_BIRTHDAY, birthDate);
            custSavingParams.add(Customer.ARR_CUST_EMAIL, email);
            custSavingParams.add(Customer.ARR_CUST_MOBILE, mobile);
            custSavingParams.add(Customer.ARR_CUST_ADD1, address1);
            custSavingParams.add(Customer.ARR_CUST_ADD2, address2);
            custSavingParams.add(Customer.ARR_CUST_CITY, city);
            custSavingParams.add(Customer.ARR_CUST_STATE, state);
            custSavingParams.add(Customer.ARR_CUST_ZIP, zip);
            custSavingParams.add(Customer.ARR_CUST_COUNTY, county);
            custSavingParams.add(Customer.ARR_CUST_COUNTRY, country);
            custSavingParams.add(Customer.ARR_CUST_LAT, null);
            custSavingParams.add(Customer.ARR_CUST_LNG, null);
            custSavingParams.add(Customer.ARR_CUST_MODIFY_USER, userID);
            custSavingParams.add(Customer.ARR_CUST_PHOTO_ID, -1);//The method SaveCustAsync calls Customer.ARR_CUST_PHOTO_ID, so this element can't be null, use -1 as a placeholder.
                                                                         //Customer.ARR_CUST_PHOTO_ID will be updated once the actor chooses to save a photo for the customer
            // latLngSavingParamList is to invoke a webservice to calculate Customer's latitude and longitude
            latLngSavingParamList = new ArrayList<>();
            latLngSavingParamList.add(Customer.ARR_CUST_CK, "");
            latLngSavingParamList.add(Customer.ARR_USER_ID, userID);
            latLngSavingParamList.add(Customer.ARR_CUST_LAST_NAME, "");
            latLngSavingParamList.add(Customer.ARR_CUST_FIRST_NAME, "");
            latLngSavingParamList.add(Customer.ARR_CUST_TITLE, "");
            latLngSavingParamList.add(Customer.ARR_CUST_SEX, "");
            latLngSavingParamList.add(Customer.ARR_CUST_PHOTO, "");
            latLngSavingParamList.add(Customer.ARR_CUST_BIRTHDAY, "");
            latLngSavingParamList.add(Customer.ARR_CUST_EMAIL, "");
            latLngSavingParamList.add(Customer.ARR_CUST_MOBILE, "");
            latLngSavingParamList.add(Customer.ARR_CUST_ADD1, address1.toString());
            latLngSavingParamList.add(Customer.ARR_CUST_ADD2, address2.toString());
            latLngSavingParamList.add(Customer.ARR_CUST_CITY, city.toString());
            latLngSavingParamList.add(Customer.ARR_CUST_STATE, state);
            latLngSavingParamList.add(Customer.ARR_CUST_ZIP, zip);
            latLngSavingParamList.add(Customer.ARR_CUST_COUNTY, county);
            latLngSavingParamList.add(Customer.ARR_CUST_COUNTRY, country);
            latLngSavingParamList.add(Customer.ARR_CUST_LAT, "");
            latLngSavingParamList.add(Customer.ARR_CUST_LNG, "");
            //1. If the user selected an image for customer then save photo file name and extension to DB first.
            //The photoID will be returned to the params once the saveCustPhotoAsync task is successful
            //Mien note 06/27/2020: In case the customer's photo has been loaded (the actor didn't select a photo),
            //the filename and fileextension would be null. FIXED
            if (mCustomerPhoto !=null){
                photoSavingParamList = new ArrayList();
                photoSavingParamList.add(Customer.ARR_FILE_NAME, mCustomerPhotoFileName);
                photoSavingParamList.add(Customer.ARR_FILE_EXTENSION, mCustomerPhotoFileExtension);
                photoSavingParamList.add(Customer.ARR_PHOTO_MODIFY_USER,userID);
                photoSavingParamList.add(Customer.ARR_PHOTO_ID,null);
                photoSavingParamList.add(Customer.ARR_PHOTO_BITMAP, mCustomerPhoto);
                photoSavingParamList.add(Customer.ARR_FILE_DIR,Params.IMAGE_DIR);
                photoSavingParamList.add(Customer.ARR_S3_BUCKET,Params.AWS_S3_BUCKET);
                // Execute the async task. This will save photo filename and extension to the DB,
                // and call back processSavePhotoFinish() which will subsequently invoke:
                // 1. savePhotoFileToServerAsync.execute(photoSavingParamList);
                // 2. The invokeSaveCustWS(params, latLngSavingParamList).
                SaveCustPhotoAsync saveCustPhotoAsync = new SaveCustPhotoAsync();
                saveCustPhotoAsync.delegate = this;
                saveCustPhotoAsync.execute(photoSavingParamList);
            }
            //2. Else, the user doesn't select a photo for customer then go ahead and save the Customer to DB (WITHOUT photoid)
            else {
                //invokeSaveCustWS(custSavingParams, latLngSavingParamList);
                SaveCustAsync saveCustAsync = new SaveCustAsync(mContext);
                try {
                    System.out.println("Inside RegisterCustomer_profileFragment, custSavingParams: " + custSavingParams);
                    String resultString = saveCustAsync.execute(custSavingParams).get();
                    Toast.makeText(mContext, resultString, Toast.LENGTH_LONG).show();
                } catch (ExecutionException| InterruptedException e) {
                    e.printStackTrace();
                }
                // Calculate cust's LAT and LNG base on the address and update DB
                SaveCustLatLngAsync_SingleRecord saveCustLatLngAsync = new SaveCustLatLngAsync_SingleRecord(mContext);
                saveCustLatLngAsync.execute(latLngSavingParamList);
            }
        } else {
            isSuccess 		= false;
            resultString 	= "Missing Email, please go back to previous screen to enter Email";
            Toast.makeText(mContext, resultString, Toast.LENGTH_LONG).show();
        }
        return isSuccess;
    }
    //Here you will receive the result (PhotoId) fired from SaveCustPhotoAsync class.
    //1. You'll save the PhotoId to a file system/storage
    //2. You'll save the Customer item with the PhotoId returned
    @Override
    public void processSaveCustPhotoFinish(int output){
        //Save the image to "your-image-path/(ID).(ext)" in the file system. For ex, "/images/350.png".
        //Mien note 5/10/2023: Instead of saving file to a physical folder on a server (such as local server folder C:\LENOVO\TEMP\FMSImages)
        //We are using Amazon S3, retain the SavePhotoFileToServerAsync for reference
        photoSavingParamList.set(Customer.ARR_PHOTO_ID,output);
        //SavePhotoFileToServerAsync savePhotoFileToServerAsync = new SavePhotoFileToServerAsync(mContext);
        //savePhotoFileToServerAsync.execute(photoSavingParamList);
        AWS_SaveFileToS3BucketAsync aws_saveFileToS3BucketAsync = new AWS_SaveFileToS3BucketAsync(mContext);
        aws_saveFileToS3BucketAsync.execute(photoSavingParamList);
        //Call webservice to save the customer WITH photoid to DB
        try {
            custSavingParams.set(Customer.ARR_CUST_PHOTO_ID, output+"");
            //invokeSaveCustWS(custSavingParams, latLngSavingParamList);
            SaveCustAsync saveCustAsync = new SaveCustAsync(mContext);
            String resultString = saveCustAsync.execute(custSavingParams).get();
            Toast.makeText(mContext, resultString, Toast.LENGTH_LONG).show();
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
        }
        // Calculate cust's LAT and LNG base on the address and update DB
        SaveCustLatLngAsync_SingleRecord saveCustLatLngAsync = new SaveCustLatLngAsync_SingleRecord(mContext);
        saveCustLatLngAsync.execute(latLngSavingParamList);

    }
    //Note mien.nguyen 11/27/2023: This method was replaced by SaveCustAsync.java
    private void invokeSaveCustWS(RequestParams custDetailsParams, final ArrayList latLngParamList){
        AsyncHttpClient client = new AsyncHttpClient();
        client.get(saveCustomerDetailsUrl, custDetailsParams, new AsyncHttpResponseHandler(){
            @Override
            public void onSuccess(String response){
                JSONObject json;
                register_customer_prgDialog.hide();
                try {
                    json = new JSONObject(response);
                    if(json.getBoolean("status")){
                        isSuccess = true;
                        resultString = "You registered customer successfully!";
                        // Calculate cust's LAT and LNG base on the address and update DB
                        SaveCustLatLngAsync_SingleRecord saveCustLatLngAsync = new SaveCustLatLngAsync_SingleRecord(mContext);
                        saveCustLatLngAsync.execute(latLngParamList);
                        // Start the Payment activity if the user is registering as a Customer/Or start the Artist activity if the user is registering as a Therapist
                        Bundle bundle 	= getActivity().getIntent().getExtras();
                        String strData = bundle.getString("EXTRA");
                        /*
                        if (custCat.equals("C")) {
                            if (strData.equals("FROM_MAP"))
                                goBack();
                            else gotoLogin();//User registers from scratch or FROM_WELCOMEBACK or FROM_LOGIN
                        } else if (custCat.equals("T")){

                        }
                        */
                    } else {
                        isSuccess = false;
                        resultString = json.getString("error_msg");
                    }
                } catch (JSONException e) {
                    isSuccess = false;
                    resultString = Params.MSG_JSON_RESPONSE_ERROR;
                    e.printStackTrace();
                }
                Toast.makeText(mContext, resultString, Toast.LENGTH_LONG).show();
            }
            @Override
            public void onFailure(int statusCode, Throwable error, String content){
                register_customer_prgDialog.hide();
                if (statusCode == 404){
                    isSuccess = false;
                    resultString = Params.MSG_NO_RESOURCE_FOUND;
                } else if (statusCode == 500) {
                    isSuccess = false;
                    resultString = Params.MSG_SERVER_ERROR;
                } else {
                    isSuccess = false;
                    resultString = Params.MSG_UNEXPECTED_ERROR;
                }
                Toast.makeText(mContext, resultString, Toast.LENGTH_LONG).show();
            }
        });
    }

    //Note 01/04/2020: If the userId doesn't exist, returns User = null
    private User getUser(String userId){
        LoadUserAsync_ByUserId loadUserAsyncByUserId = new LoadUserAsync_ByUserId();
        User user = null;
        try {
            user = loadUserAsyncByUserId.execute(userId).get();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return user;
    }
    private String getGender(){
        switch (register_cust1_rdgGender.getCheckedRadioButtonId()) {
            case R.id.register_cust1_rdoFemale: {
                return "FEMALE";
            }
            case R.id.register_cust1_rdoMale: {
                return "MALE";
            }
            case R.id.register_cust1_rdoOther: {
                return "OTHER";
            }
            default: {
                return "";
            }
        }
    }
    private void goBack(){
        Intent returnIntent = new Intent();
        returnIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        returnIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        if(mCustomerPhoto !=null) {
            returnIntent.putExtra(Params.EXTRA_CUSTOMERPHOTO, mCustomerPhoto);
        }
        returnIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_CUST);
        getActivity().setResult(RESULT_OK, returnIntent);
        getActivity().finish();
    }
    private void gotoLogin(){
        Intent loginIntent = new Intent(mContext, LoginActivity.class);
        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(loginIntent);
    }
}