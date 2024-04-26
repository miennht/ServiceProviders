package fantasticmassage.com;

import org.json.JSONException;
import org.json.JSONObject;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.PhoneNumberFormattingTextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import utility.Params;

public class RegisterActivity extends Activity {
	private final String 		USER_DESCRIPTION = "User Description";
	private EditText 			register_edtEmail,
								register_edtPassword,
								register_edtMobile;
	private Button 				register_btnNext,
								register_btnCancel;
	private ProgressDialog 		register_prgDialog;
	private AlertDialogFragment mAlertDialog;
	private String 				url = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/customer/doregister";
	private String 				resultString;
	private boolean 			isSuccess = false;
	private String 				email;
	private String 				pass;
	private String 				mobile;
	private String 				custCategory;

	@Override
	protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_register);
		register_edtEmail 		= (EditText) findViewById(R.id.register_edtEmail);
		register_edtPassword 	= (EditText) findViewById(R.id.register_edtPassword);
		register_edtMobile 		= (EditText) findViewById(R.id.register_edtMobile);
		register_edtMobile.addTextChangedListener(new PhoneNumberFormattingTextWatcher());
		register_btnNext 		= (Button) findViewById(R.id.register_btnNext);
		register_btnCancel 		= (Button) findViewById(R.id.register_btnCancel);
		register_btnNext.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				register_prgDialog = new ProgressDialog(RegisterActivity.this);
				register_prgDialog.setMessage("Please wait...");
				register_prgDialog.setCancelable(false);
				boolean isResgisterUserSuccess = registerUser();
				//02/18/2017: Error: After registering a customer successfully, system gets lost,
				//can't return to the UI thread to update isRegisterUserSuccess flag to true, therefore can't invoke the startRegisterCustomerActivity() here.
				//Solution 1: Invoke the startRegisterCustomerActivity() in the onSuccess method of the WS
				//Solution 2: Loop to check whether invokeWS method has finished 
				//06/07/2020:FIXED
			}
		});
		register_btnCancel.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				mAlertDialog = new AlertDialogFragment();
				mAlertDialog.getConfirmDialog(RegisterActivity.this, "User Registration", "Are you sure you want to exit?", "YES", "NO", false, new AlertInterface(){
					public void positiveMethod(DialogInterface dialog,int id){
						finish();
					}
					public void negativeMethod(DialogInterface dialog, int id){
						dialog.dismiss();
					}
				});
			}
		});
	}
	private boolean registerUser(){
		email 	= register_edtEmail.getText().toString();
		pass 	= register_edtPassword.getText().toString();
		mobile 	= register_edtMobile.getText().toString();
		//Get registration category (Therapist or Customer) from previous screen
		Bundle bundle 	= getIntent().getExtras();
		custCategory = bundle.getString(Params.EXTRA_USERCATEGORY);
		resultString 	= "";
		isSuccess 		= false;
		RequestParams params = new RequestParams();
		if (Utility.isNotNull(email)&&Utility.isNotNull(pass)&&Utility.isNotNull(mobile)){
			if (Utility.isEmailValid(email)) {
				if (Utility.isPhoneNumberValid(mobile)) {
					if (Utility.isPasswordValid(pass)) {
						params.put("username", email);
						params.put("password", pass);
						params.put("phone", mobile);
						params.put("description", USER_DESCRIPTION);
						params.put("category", custCategory);
						isSuccess = invokeWS(params);
					} else {
						isSuccess = false;
						resultString = "Please enter valid password!";
						Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
					}

				} else{
					isSuccess = false;
					resultString = "Please enter valid phone number!";
					Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
				}
			} else {
				isSuccess = false;
				resultString = "Please enter valid email!";
				Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
			}

		} else {
			isSuccess = false;
			resultString = "Please enter email, password and mobile!";
			Toast.makeText(RegisterActivity.this, resultString, Toast.LENGTH_LONG).show();
		}
		return isSuccess;
	}
	//Mien Note 06/30/2020: If a user (Customer) doesn't have a photo, the MapActivity will be crashed
	private boolean invokeWS(RequestParams params){
		//boolean isWSSuccess = false;
		AsyncHttpClient client = new AsyncHttpClient();
		client.get(url, params, new AsyncHttpResponseHandler(){
			@Override
			public void onSuccess(String response){
				JSONObject json;
				register_prgDialog.hide();
				try {
					json = new JSONObject(response);
					if(json.getBoolean("status")){
						isSuccess 		= true;
						resultString 	= "You registered successfully!";
						int registeredUserId = json.getInt("value");
						Toast.makeText(RegisterActivity.this, resultString, Toast.LENGTH_LONG).show();
						if(custCategory.equals(Params.PARAM_CUST_CATEGORY_THERAPIST)){
							startRegisterCustomerActivity_Therapist(registeredUserId);
						} else if (custCategory.equals(Params.PARAM_CUST_CATEGORY_CUSTOMER)) {
							startRegisterCustomerActivity_Customer(registeredUserId);
						}
					} else {
						//If respond.returnCode == -1 (Primary Key violation) then display a screen saying welcome back
						//and allow user to enter password to login
						//Note: 04/10/2017 This else code is called before, not anymore, instead, it goes to the JSONException loop below, need to check
						if(json.getInt("value")==-1){
							startWelcomeBackActivity();
						} else {
							isSuccess 		= false;
							resultString 	= json.getString("error_msg");
							Toast.makeText(RegisterActivity.this, resultString, Toast.LENGTH_LONG).show();
						}
					}
				} catch (JSONException e) {
					isSuccess 		= false;
					resultString 	= Params.MSG_JSON_RESPONSE_ERROR;
					Toast.makeText(RegisterActivity.this, resultString, Toast.LENGTH_LONG).show();
					e.printStackTrace();
				}
			}
			@Override
			public void onFailure(int statusCode, Throwable error, String content){
				register_prgDialog.hide();
				if (statusCode == 404){
					isSuccess 		= false;
					resultString 	= Params.MSG_NO_RESOURCE_FOUND;
					Toast.makeText(RegisterActivity.this, resultString, Toast.LENGTH_LONG).show();
				} else if (statusCode == 500) {
					isSuccess 		= false;
					resultString 	= Params.MSG_SERVER_ERROR;
					Toast.makeText(RegisterActivity.this, resultString, Toast.LENGTH_LONG).show();
				} else {
					isSuccess 		= false;
					resultString 	= Params.MSG_UNEXPECTED_ERROR;
					Toast.makeText(RegisterActivity.this, resultString, Toast.LENGTH_LONG).show();
				}
			}
		});
		return isSuccess;
	}

	private void startRegisterCustomerActivity_Therapist(int userId){
		Intent addRegisterCustomer 	= new Intent(RegisterActivity.this, RegisterCustomerActivity_Therapist.class);
		String email 				= register_edtEmail.getText().toString();
		String mobile 				= register_edtMobile.getText().toString();
		Bundle bundleTemp 			= getIntent().getExtras();
		String custCat 				= bundleTemp.getString(Params.EXTRA_USERCATEGORY);

		Bundle bundle = new Bundle();
		bundle.putString(Params.EXTRA_EMAIL, email);
		bundle.putString(Params.EXTRA_MOBILE, mobile);
		bundle.putString(Params.EXTRA_USERCATEGORY,custCat);
		bundle.putInt(Params.EXTRA_USERCK, userId);
		bundle.putString(Params.EXTRA,Params.EXTRA_FROM_REGISTER);
		addRegisterCustomer.putExtras(bundle);
		startActivity(addRegisterCustomer);
	}
	private void startRegisterCustomerActivity_Customer(int userId){
		Intent addRegisterCustomer 	= new Intent(RegisterActivity.this, RegisterCustomerActivity_Customer.class);
		String email 				= register_edtEmail.getText().toString();
		String mobile 				= register_edtMobile.getText().toString();
		Bundle bundleTemp 			= getIntent().getExtras();
		String custCat 				= bundleTemp.getString(Params.EXTRA_USERCATEGORY);

		Bundle bundle = new Bundle();
		bundle.putString(Params.EXTRA_EMAIL, email);
		bundle.putString(Params.EXTRA_MOBILE, mobile);
		bundle.putString(Params.EXTRA_USERCATEGORY,custCat);
		bundle.putInt(Params.EXTRA_USERCK, userId);
		bundle.putString(Params.EXTRA,Params.EXTRA_FROM_REGISTER);
		addRegisterCustomer.putExtras(bundle);
		startActivity(addRegisterCustomer);
	}
	private void startWelcomeBackActivity(){
		Intent welcomeBack = new Intent(RegisterActivity.this, WelcomeBackActivity.class);
		String email = register_edtEmail.getText().toString();
		String mobile = register_edtMobile.getText().toString();
		//Create Bundle
		Bundle bundle = new Bundle();
		//Add your data to Bundle
		bundle.putString(Params.EXTRA_EMAIL, email);
		bundle.putString(Params.EXTRA_MOBILE, mobile);
		//This key to identify the Extra is from the RegisterActivity
		bundle.putString(Params.EXTRA,Params.EXTRA_FROM_REGISTER);
		//Add the Bundle to Intent
		welcomeBack.putExtras(bundle);
		//Fire the activity
		startActivity(welcomeBack);
	}
}
