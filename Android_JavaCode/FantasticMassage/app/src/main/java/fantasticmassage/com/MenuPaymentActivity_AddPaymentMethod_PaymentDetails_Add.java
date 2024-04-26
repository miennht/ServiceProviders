package fantasticmassage.com;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import DAO.BrainTree_CreditCard;
import DAO.BrainTree_PaymentMethod;
import DAO.Country;
import DAO.Customer;
import DAO.User;
import utility.Params;

public class MenuPaymentActivity_AddPaymentMethod_PaymentDetails_Add extends Activity {
	private static CountryStateCitySpinner 	countrySpinner;
	private static CustomSpinner 			menu_payment_payment_details_spnCountry;
	private static ImageView	menu_payment_payment_details_spnCountryFlag,
								menu_payment_payment_details_imgExpDtExplanation,
								menu_payment_payment_details_imgCvvExplanation;
	private static EditText 	menu_payment_payment_details_edtCardNo,
								menu_payment_payment_details_edtExpDt,
								menu_payment_payment_details_edtCVV,
								menu_payment_payment_details_edtZip;
	private static ImageButton 	menu_payment_payment_details_btnBack,
								menu_payment_payment_details_btnSave;
	private static String       mPaymentMethodType;
	private static String 		paymentMethod_CC = "C";//Credit Card
	private static User         mUser;
	private static Customer     mCustomer;
	private static BrainTree_PaymentMethod mPaymentMethod;
	@Override
	protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_menu_payment_payment_details_add);
		obtainAndInitializeData();
		goBack();
		saveCard();
	}
	private void obtainAndInitializeData(){
		Bundle bundle   = getIntent().getExtras();
		String strData  = bundle.getString(Params.EXTRA);
		if (strData.equals(Params.EXTRA_FROM_INITADDPAYMENTMETHOD)){
			mUser      			= (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
			mCustomer   		= (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
			mPaymentMethodType 	= bundle.getString(Params.EXTRA_PAYMENTMETHODTYPE);
			mPaymentMethod 		= null;
		}
		//If user selected to Edit the payment method from the view screen, get the payment method
		if (strData.equals(Params.EXTRA_FROM_VIEWPAYMENTMETHOD)){
			mUser      			= (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
			mCustomer   		= (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
			mPaymentMethodType 	= bundle.getString(Params.EXTRA_PAYMENTMETHODTYPE);
			mPaymentMethod		= (BrainTree_PaymentMethod) getIntent().getSerializableExtra(Params.EXTRA_PAYMENTMETHOD);
		}
		menu_payment_payment_details_edtCardNo	= (EditText)findViewById(R.id.menu_payment_payment_details_edtCardNo);
		menu_payment_payment_details_edtExpDt 	= (EditText)findViewById(R.id.menu_payment_payment_details_edtExpDt);
		menu_payment_payment_details_edtCVV 	= (EditText)findViewById(R.id.menu_payment_payment_details_edtCVV);
		menu_payment_payment_details_edtZip 	= (EditText)findViewById(R.id.menu_payment_payment_details_edtZip);
		menu_payment_payment_details_spnCountryFlag 		= (ImageView) findViewById(R.id.menu_payment_payment_details_spnCountryFlag);
		menu_payment_payment_details_imgExpDtExplanation 	= (ImageView) findViewById(R.id.menu_payment_payment_details_imgExpDtExplanation);
		menu_payment_payment_details_imgCvvExplanation 		= (ImageView) findViewById(R.id.menu_payment_payment_details_imgCvvExplanation);
		menu_payment_payment_details_spnCountry 			= (CustomSpinner)findViewById(R.id.menu_payment_payment_details_spnCountry);

		if(mPaymentMethod!=null){
			String expMonth = mPaymentMethod.getBraintreeCreditCard().getCardExpirationMonth();
			String expYear	= mPaymentMethod.getBraintreeCreditCard().getCardExpirationYear();
			menu_payment_payment_details_edtCardNo.setText(mPaymentMethod.getBraintreeCreditCard().getCardMaskedNumber());
			menu_payment_payment_details_edtExpDt.setText(expMonth + "/" + expYear.substring(expYear.length()-2));
		}
		menu_payment_payment_details_imgExpDtExplanation.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				Toast.makeText(MenuPaymentActivity_AddPaymentMethod_PaymentDetails_Add.this, Params.MSG_CARD_EXPDT_EXPLANATION, Toast.LENGTH_LONG).show();
			}
		});
		menu_payment_payment_details_imgCvvExplanation.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View view) {
				Toast.makeText(MenuPaymentActivity_AddPaymentMethod_PaymentDetails_Add.this, Params.MSG_CARD_CVV_EXPLANATION, Toast.LENGTH_LONG).show();
			}
		});
		countrySpinner = new CountryStateCitySpinner(menu_payment_payment_details_spnCountry, null, null, MenuPaymentActivity_AddPaymentMethod_PaymentDetails_Add.this);
		countrySpinner.isCountryStandardalone = true;//Country is alone, NOT in conjunction with State and City
		countrySpinner.getInitialDataSpinners();
		menu_payment_payment_details_spnCountry.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
			@Override
			public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
				if (position >= 1) {
					Country country = (Country) menu_payment_payment_details_spnCountry.getItemAtPosition(position);
					String countrySortName = country.getCountryShortName().toLowerCase();
					ArrayList<String> params = new ArrayList();
					params.add(0, countrySortName);
					params.add(1, "PNG");
					params.add(2, Params.IMAGE_COUNTRY_FLAG_DIR);
					params.add(3,Params.AWS_S3_BUCKET_COUNTRY_FLAG);
					AWS_LoadFileFromS3BucketAsync aws_loadFileFromS3BucketAsync = new AWS_LoadFileFromS3BucketAsync(MenuPaymentActivity_AddPaymentMethod_PaymentDetails_Add.this);
					//LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(MenuPaymentActivity_AddPaymentMethod_PaymentDetails_Add.this);
					try {
						byte[] countryFlag = aws_loadFileFromS3BucketAsync.execute(params).get();
						//byte[] countryFlag = loadPhotoFileFromServerAsync.execute(params).get();
						if (countryFlag != null) {
							Bitmap bitmap = BitmapFactory.decodeByteArray(countryFlag, 0, countryFlag.length);
							menu_payment_payment_details_spnCountryFlag.setImageBitmap(bitmap);
						}
					} catch (ExecutionException e) {
						e.printStackTrace();
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
			}
			@Override
			public void onNothingSelected(AdapterView<?> adapterView) {

			}
		});
		menu_payment_payment_details_edtExpDt.addTextChangedListener(new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

			}
			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
				if (s.length() == 2) {
					if(start==2 && before==1 && !s.toString().contains("/")){
						menu_payment_payment_details_edtExpDt.setText(""+s.toString().charAt(0));
						menu_payment_payment_details_edtExpDt.setSelection(1);
					}
					else {
						menu_payment_payment_details_edtExpDt.setText(s + "/");
						menu_payment_payment_details_edtExpDt.setSelection(3);
					}
				}
			}
			@Override
			public void afterTextChanged(Editable editable) {

			}
		});
	}
	private void saveCard(){
		menu_payment_payment_details_btnSave = (ImageButton)findViewById(R.id.menu_payment_payment_details_btnSave);
		menu_payment_payment_details_btnSave.setEnabled(true);
		menu_payment_payment_details_btnSave.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				String returnPaymentMethod = createPaymentMethod(mUser.getUserId(), String.valueOf(mCustomer.getCustomerCk()), mPaymentMethodType, paymentMethod_CC);
			}
		});
	}
	private String createPaymentMethod(String userId, String customerCk, String paymentMethodType, String paymentMethod){
		String resultString 		= null;
		JSONObject jsonParams = new JSONObject();
		String cardNo	= menu_payment_payment_details_edtCardNo.getText().toString();
		String expDt	= menu_payment_payment_details_edtExpDt.getText().toString();
		System.out.println("Inside updateCustomerToGateway, expDt: " + expDt);
		System.out.println("Inside updateCustomerToGateway, expDt.indexOf(\"//\"): " + expDt.indexOf("//"));
		System.out.println("Inside updateCustomerToGateway, expDt.indexOf(\"\\\\\"): " + expDt.indexOf("\\"));
		System.out.println("Inside updateCustomerToGateway, expDt.indexOf(\"/\"): " + expDt.indexOf("/"));
		String cvv		= menu_payment_payment_details_edtCVV.getText().toString();
		String zip		= menu_payment_payment_details_edtZip.getText().toString();
		String country 	= (menu_payment_payment_details_spnCountry !=null && menu_payment_payment_details_spnCountry.getSelectedItem()!=null) ?
				menu_payment_payment_details_spnCountry.getSelectedItem().toString(): "";
		if (cardNo.length()!=0 && expDt.length()!=0 && cvv.length()!=0 && zip.length()!=0) {
			String expMonth = expDt.substring(0, 2);
			String expYear	= expDt.substring(expDt.indexOf("/") + 1, expDt.length());
			try {
				jsonParams.put("userId", userId);
				jsonParams.put("customerCk", customerCk);
				jsonParams.put("paymentMethodType", paymentMethodType);
				jsonParams.put("paymentMethod", paymentMethod);
				jsonParams.put("cardNumber", cardNo);
				jsonParams.put("cardExpirationMonth", expMonth);
				jsonParams.put("cardExpirationYear", expYear);
				jsonParams.put("cardCvv", cvv);
				jsonParams.put("cardCountry", country);
				jsonParams.put("cardZip", zip);
				jsonParams.put("modifyUser", userId);
				Braintree_SaveCustomerAsync braintree_saveCustomerAsync = new Braintree_SaveCustomerAsync(this);
				String result = braintree_saveCustomerAsync.execute(jsonParams.toString()).get();
				JSONObject json = new JSONObject(result);
				try {
					if (json.getString("braintree_interaction_status").equals("CUSTOMER_UPDATE_SUCCESS")) {
						String strPaymentMethod = json.getString("braintree_payment_method");
						JSONObject jsonPaymentMethod = new JSONObject(strPaymentMethod);
						String strCreditCard = jsonPaymentMethod.getString("braintree_credit_card");
						JSONObject jsonCreditCard = new JSONObject(strCreditCard);
						JSONArray jsonArray = new JSONArray();
						jsonArray.put(jsonCreditCard);
						BrainTree_CreditCard brainTreeCreditCard = BrainTree_CreditCard.fromJsonToJava(jsonArray.toString()).get(0);
						BrainTree_PaymentMethod brainTreePaymentMethod = new BrainTree_PaymentMethod(Integer.valueOf(customerCk), paymentMethodType, brainTreeCreditCard);
						Intent returnIntent = new Intent();
						returnIntent.putExtra(Params.EXTRA_PAYMENTMETHOD, (Serializable) brainTreePaymentMethod);
						returnIntent.putExtra(Params.EXTRA, Params.EXTRA_FROM_ADDPAYMENTMETHOD);
						setResult(Activity.RESULT_OK, returnIntent);
						resultString = Params.MSG_SAVE_CARD_SUCCESS;
					} else {
						resultString = Params.MSG_SAVE_CARD_ERROR;
					}
				} catch (JSONException e) {
					resultString = Params.MSG_JSON_RESPONSE_ERROR;
					e.printStackTrace();
				} catch (Exception e) {
					resultString = Params.MSG_JSON_RESPONSE_ERROR;
					e.printStackTrace();
				}
				Toast.makeText(this, resultString, Toast.LENGTH_LONG).show();
			} catch (JSONException | InterruptedException | ExecutionException e) {
				e.printStackTrace();
			}
		} else {
			Toast.makeText(this, Params.MSG_NO_REQUIRED_DATA, Toast.LENGTH_LONG).show();
		}
		return resultString;
	}
	private void goBack(){
		menu_payment_payment_details_btnBack = (ImageButton)findViewById(R.id.menu_payment_payment_details_btnBack);
		menu_payment_payment_details_btnBack.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				finish();
			}
		});
	}
}
