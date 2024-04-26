package fantasticmassage.com;

import org.json.JSONException;
import org.json.JSONObject;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.RequestParams;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import java.io.Serializable;
import java.util.concurrent.ExecutionException;

import DAO.User;
import utility.Params;

public class WelcomeBackActivity extends Activity{
	public static final String url 				= "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/login/dologin";
	private EditText 	welcomeback_edtPassword;
	private ImageButton welcomeback_btnBack,
						welcomeback_btnNext,
						welcomeback_btnForgetPass,
						welcomeback_btnNoAccount;
	String resultString;
	boolean isSuccess;
	String userID, password;
	User userProfile;
	@Override
	protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_welcomeback);
		/*
		welcomeback_btnForgetPass	= (ImageButton)findViewById(R.id.welcomeback_btnForgetPass);
		welcomeback_btnNoAccount 	= (ImageButton)findViewById(R.id.welcomeback_btnNoAccount);
		welcomeback_txtForgetPass.setMovementMethod(LinkMovementMethod.getInstance());
		welcomeback_txtNoAccount.setMovementMethod(LinkMovementMethod.getInstance());
		String text = "<a href='http://www.google.com'> I forgot my password </a>";
		welcomeback_txtForgetPass.setText(Html.fromHtml(text));
		*/
		//Linkify.addLinks(welcomeback_txtForgetPass, Linkify.ALL);
		String strData = getIntent().getExtras().getString(Params.EXTRA);
		if (strData.equals(Params.EXTRA_FROM_LOGIN)) {
			userID = getIntent().getStringExtra(Params.EXTRA_EMAIL);
		}
		goBack();
		doLogin();
		forgetPassword();
		startRegister();
	}
	private void goBack(){
		welcomeback_btnBack = (ImageButton)findViewById(R.id.forget_password_finish_btnBack);
		welcomeback_btnBack.setOnClickListener(new View.OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				finish();
			}
		});
	}
	private void doLogin(){
		welcomeback_btnNext = (ImageButton)findViewById(R.id.forget_password_finish_btnNext);
		welcomeback_btnNext.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				login();
			}
		});
	}
	private void forgetPassword(){
		welcomeback_btnForgetPass	= (ImageButton)findViewById(R.id.welcomeback_btnForgetPass);
		welcomeback_btnForgetPass.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				Intent startForgetPassword = new Intent(WelcomeBackActivity.this, ForgetPasswordActivity.class);
				startActivity(startForgetPassword);
			}
		});
	}
	private void startRegister(){
		welcomeback_btnNoAccount = (ImageButton)findViewById(R.id.welcomeback_btnNoAccount);
		welcomeback_btnNoAccount.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				Intent startRegister = new Intent(WelcomeBackActivity.this, RegisterActivity.class);
				startActivity(startRegister);
			}
		});
		
	}
	private void login(){
		resultString = null;
		isSuccess = false;
		//Get userID from previous screen
		Bundle bundle = getIntent().getExtras();
		userID = bundle.getString(Params.EXTRA_EMAIL);
		welcomeback_edtPassword = (EditText)findViewById(R.id.welcomeback_edtPassword);
		password = welcomeback_edtPassword.getText().toString();
		RequestParams params = new RequestParams();
		if (Utility.isNotNull(userID)&&Utility.isNotNull(password)){
			params.put("username", userID);
			params.put("password", password);
			invokeWS(params);
		} else {
			resultString = "Please enter username and password!";
			Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
			isSuccess = false;
		}
	}
	private void invokeWS(RequestParams params){
		AsyncHttpClient client = new AsyncHttpClient();
		client.get(url, params, new AsyncHttpResponseHandler(){
			@Override
			public void onSuccess(String response){
				try {
					JSONObject json = new JSONObject(response);
					if (json.getBoolean("status")==true){
						resultString = "You are successfully logged in!";
						Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
						isSuccess = true;
						//Obtain the user profile
						userProfile = getUser(userID);
						//If the user category is Customer then display the map of therapists
						//Otherwise, the user is a Therapist, display the Therapist edit screen
						String userCat = userProfile.getCategory();
						System.out.println ("User category: " + userCat);
						if (userCat.trim().equals("C")) {
							// Mien Nguyen 07072017: Error
							displayMap(userProfile);
						} else{
							//startBackgroundCheck();
							startRegisterCustomer(userProfile);
						}
					} else {
						resultString = json.getString("error_msg");
						Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
						isSuccess = false;
					}
				} catch (JSONException e) {
					resultString = Params.MSG_JSON_RESPONSE_ERROR;
					Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
					isSuccess = false;
					e.printStackTrace();
				}
				//signal.countDown();
			}
			
			@Override
			public void onFailure(int statusCode, Throwable error, String content){
				if (statusCode == 404){
					resultString = Params.MSG_NO_RESOURCE_FOUND;
					Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
					isSuccess = false;
				} else if (statusCode == 500) {
					resultString = Params.MSG_SERVER_ERROR;
					Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
					isSuccess = false;
				} else {
					resultString = Params.MSG_UNEXPECTED_ERROR;
					Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
					isSuccess = false;
				}

			}

		});
	}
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
	private void displayMap(User user) {
		Intent displayMapIntent = new Intent(WelcomeBackActivity.this,MapsActivity.class);
        if (user.getUserId() != null){
            displayMapIntent.putExtra(Params.EXTRA_EMAIL,userID);
			displayMapIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) user);
        }
        //This key to identify the Extra is from the WelcomeBackActivity
        displayMapIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_WELCOMEBACK);
		startActivity(displayMapIntent);
	}
	private void startRegisterCustomer(User user) {
		Intent registerCustomerIntent = new Intent(WelcomeBackActivity.this, RegisterCustomerActivity_Therapist.class);
		//Intent registerCustomerIntent = new Intent(WelcomeBackActivity.this,RegisterCustomerActivity.class);
		if (user.getUserId() != null){
			registerCustomerIntent.putExtra(Params.EXTRA_EMAIL,userID);
			registerCustomerIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) user);
		}
		//This key to identify the Extra is from the WelcomeBackActivity
		registerCustomerIntent.putExtra(Params.EXTRA,Params.EXTRA_FROM_WELCOMEBACK);
		startActivity(registerCustomerIntent);
	}
	private void startBackgroundCheck() {
		Intent backgroundCheckIntent = new Intent(WelcomeBackActivity.this,BackgroundCheckActivity.class);
		startActivity(backgroundCheckIntent);
	}
}
