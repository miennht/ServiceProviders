package fantasticmassage.com;

import java.io.Serializable;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.concurrent.ExecutionException;

import org.json.JSONException;
import org.json.JSONObject;

import com.google.android.material.textfield.TextInputLayout;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;
import com.loopj.android.http.RequestParams;
import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import DAO.User;
import utility.Params;
import utility.Utils;

public class LoginActivity extends Activity{
	public static final String MSG_ENTER_USER_PASS_PROMT= "Please enter username and password!";
	private String 		LOGIN_URL = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/login/dologin";
	//private EditText	login_edtUserName;
						//login_edtPassword;
	private TextInputLayout 	login_edtUserName,
								login_edtPassword;
	private Button 		login_btnLogin,
						login_btnRegister;
	private TextView 	login_txtForgetPassword;
	private ProgressDialog login_prgDialog;
	private String 		resultString;
	private boolean 	isSuccess;
	private String 		username, pass;
	private User 		userProfile;

	@Override
	protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_login);
		login_edtUserName = (TextInputLayout) findViewById(R.id.login_edtUserName);
		login_edtPassword = (TextInputLayout) findViewById(R.id.register_edtPassword);
		login_btnLogin 	  = (Button) findViewById(R.id.login_btnLogin);
		login_btnRegister = (Button) findViewById(R.id.login_btnRegister);
		login_txtForgetPassword = (TextView) findViewById(R.id.login_txtForgetPassword);
		login_prgDialog 		= new ProgressDialog(this);
		login_prgDialog.setMessage("Please wait...");
		login_prgDialog.setCancelable(false);
		login_btnLogin.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				String result = login();
			}
		});
		login_btnRegister.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				register();
			}
		});
		login_txtForgetPassword.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				forgetPassword();
			}
		});
	}
	public String login() {
		username 	= login_edtUserName.getEditText().getText().toString();
		pass 		= login_edtPassword.getEditText().getText().toString();
		resultString= "";
		isSuccess 	= false;
		RequestParams params = new RequestParams();
		System.out.println("Inside LoginActivity, LOGIN_URL: " + LOGIN_URL);
		if (Utility.isNotNull(username)&&Utility.isNotNull(pass)){
			params.put("username", username);
			params.put("password", pass);
			invokeWS(params);
		} else{
			resultString = MSG_ENTER_USER_PASS_PROMT;
			if (!this.isFinishing()) {
				Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
			}
			isSuccess = false;
		}
		return resultString;
	}
	public void invokeWS(final RequestParams params) {
		if(!this.isFinishing())
		{
			login_prgDialog.show();
		}
		AsyncHttpClient client = new AsyncHttpClient();

		URL tempURL = null;
		try {
			tempURL = new URL(LOGIN_URL);
		} catch (MalformedURLException e) {
			e.printStackTrace();
		}
		Utils.setCookieUsingCookieHandler(tempURL, "LoginId", username);

		client.get(LOGIN_URL, params, new AsyncHttpResponseHandler(){
			@Override
			public void onSuccess(String response){
				if(!(LoginActivity.this).isFinishing()) {
					login_prgDialog.hide();
				}
				try {
					JSONObject json = new JSONObject(response);
					if (json.getBoolean("status")==true) {
						isSuccess 	= true;
						userProfile = getUser(username);
						if (userProfile != null) {
							//If the user category is Customer then display the map of therapists
							//Otherwise, the user is a Therapist, display the Therapist edit screen
							String userCat = userProfile.getCategory();
							if (userCat.trim().equals("C")) {
								displayTherapists_WithinBounds(userProfile);
							} else if (userCat.trim().equals("T")) {
								//startBackgroundCheck();
								startRegisterCustomer(userProfile);
							}
						} else Toast.makeText(getApplicationContext(), Params.MSG_NO_USER_FOUND, Toast.LENGTH_LONG).show();
					} else {
						resultString = json.getString("error_msg");
						if (!(LoginActivity.this).isFinishing()) {
							Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
						}
						isSuccess = false;
					}

					/*
					String sessionId = response.getHeaders().get(HttpHeaders.SET_COOKIE).split(":")[1].trim(); // I didnt test this, will prolly get a NPE :P
					System.out.println("Inside LoginActivity, sessionId: " + sessionId);
					Utils.GLOBAL_SESSION_ID = sessionId;
					*/

				} catch (JSONException e) {
					resultString = Params.MSG_JSON_RESPONSE_ERROR;
					if (!(LoginActivity.this).isFinishing()) {
						Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
					}
					isSuccess = false;
					e.printStackTrace();
				}
			}
			@Override
			public void onFailure(int statusCode, Throwable error, String content){
				if (!(LoginActivity.this).isFinishing()) {
					login_prgDialog.hide();
				}
				if (statusCode == 404){
					resultString = Params.MSG_NO_RESOURCE_FOUND;
					if (!(LoginActivity.this).isFinishing()) {
						Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
					}
					isSuccess = false;
				} else if (statusCode == 500) {
					resultString = Params.MSG_SERVER_ERROR;
					if (!(LoginActivity.this).isFinishing()) {
						Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
					}
					isSuccess = false;
				} else {
					resultString = Params.MSG_UNEXPECTED_ERROR;
					if (!(LoginActivity.this).isFinishing()) {
						Toast.makeText(getApplicationContext(), resultString, Toast.LENGTH_LONG).show();
					}
					isSuccess = false;
				}
			}
		});
	}
	private void register(){
		Intent registerInitIntent = new Intent(LoginActivity.this, RegisterInitActivity.class);
		startActivity(registerInitIntent);
	}
	private void displayTherapists_WithinBounds(User user) {
		Intent displayMapIntent = new Intent(LoginActivity.this,MapsActivity.class);
		if (user.getUserId() != null) {
				displayMapIntent.putExtra(Params.EXTRA_EMAIL, user.getUserId());
				displayMapIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) user);
		}
        displayMapIntent.putExtra(Params.EXTRA, Params.EXTRA_FROM_LOGIN);
		startActivity(displayMapIntent);
	}
	private void displayTherapists_WithinDistance() {
		Intent displayTherapistIntent = new Intent(LoginActivity.this,MapsActivity_LoadArtistWithinRadius.class);
		startActivity(displayTherapistIntent);
	}
	/*
	private void startBackgroundCheck() {
		Intent backgroundCheckIntent = new Intent(LoginActivity.this,BackgroundCheckActivity.class);
		startActivity(backgroundCheckIntent);
	}
	private void startRegisterProductManager() {
		Intent registerProductManagerIntent = new Intent(LoginActivity.this, RegisterCustomer_ProductManagerActivity_NOTINUSE.class);
		if (username!=null){
			registerProductManagerIntent.putExtra(Params.EXTRA_EMAIL,username);
		}
		registerProductManagerIntent.putExtra(Params.EXTRA, Params.EXTRA_FROM_LOGIN);
		startActivity(registerProductManagerIntent);
	}
	*/
	private void startRegisterCustomer(User user) {
		//Intent registerCustomerIntent = new Intent(LoginActivity.this,RegisterCustomerActivity.class);
		//Intent registerCustomerIntent = new Intent(LoginActivity.this,RegisterCustomerActivity3.class);
		Intent registerCustomerIntent = new Intent(LoginActivity.this, RegisterCustomerActivity_Therapist.class);
		if (user.getUserId() != null) {
			registerCustomerIntent.putExtra(Params.EXTRA_EMAIL, user.getUserId());
			registerCustomerIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) user);
		}
		registerCustomerIntent.putExtra(Params.EXTRA, Params.EXTRA_FROM_LOGIN);
		startActivity(registerCustomerIntent);
	}
	private void forgetPassword(){
		Intent forgetPasswordIntent = new Intent(LoginActivity.this,ForgetPasswordActivity.class);
		startActivity(forgetPasswordIntent);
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
}
