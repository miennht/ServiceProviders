package fantasticmassage.com;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DialogFragment;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.braintreepayments.api.dropin.DropInActivity;
import com.braintreepayments.api.dropin.DropInRequest;
import com.braintreepayments.api.dropin.DropInResult;
import com.braintreepayments.api.models.PaymentMethodNonce;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.net.PlacesClient;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import DAO.Artist;
import DAO.Customer;
import DAO.Order;
import DAO.ProductItem;
import DAO.Transaction;
import DAO.TransactionSplit;
import DAO.User;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import utility.AndroidFileUtils;
import utility.Params;
import utility.RuntimePermissionUtils;
import utility.Utils;

import static utility.Utils.USER_FRIENDLY_SDF_WITH_TIME;

/*
* Updated by mien.nguyen on 08/26/2022: Change to the new SaveTransactionSplitsAsync class
* 										Change from HashMap parameter to JSON in stripe_TransferToTransactionSplit method
* 										Test PASSED on a physical device
*/
public class OrderPaymentActivity extends Activity implements
		BrainTree_SavePaymentAsyncResponseInterface,
		SaveOrdersAsyncResponseInterface,
		SaveTransactionsAsyncResponseInterface,
		SaveTransactionSplitsAsyncResponseInterface,
        SendEmailAsyncResponseInterface,
		FMSMessageListenerInterface {
	private static final String ORDER_ENTER_AMOUNT_PROMPT_MESSAGE = "Please enter a valid amount!";
	private static final String ORDER_NO_PRODUCT_MESSAGE = "No Products selected.";
	private static final String ORDER_NO_ARTIST_MESSAGE = "No Artists selected.";
	private static final String ORDER_COMPLETE_MESSAGE = "Thank you for your order, an email with the order # and details will be sent to your email address!";
	private static final String ORDER_INCOMPLETE_MESSAGE = "The order and transactions have not been saved. Please contact administrator if you still want to order.";
	private static final String STRIPE_TRANSFER_INCOMPLETE_MESSAGE = "The fund transfer to one of the accounts is not successful. Please contact Administrator.";
	private static final String EMAIL_INCOMPLETE_MESSAGE = "The order is placed but email has not been send. Please contact administrator for the order details.";
	private static final String ORDER_SMS_MESSAGE = "FMS: You've got a new order. You can text your customer saying the order is acknowledged.";
	public static final String PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE_REQUIRED =
			"The artist photo is unavailable, the system needs to grant permission access the artist photo.";
	public static final String PERMISSIONS_REQUEST_SEND_SMS_REQUIRED =
			"The message to the artist is unavailable, the system needs to grant permission send an order notification to the artist.";

	//EMAIL
	private static Bitmap EMAIL_ORDER_BANNER_BITMAP	= null;
	private static String EMAIL_RECIPIENTS_ADDRESS 	= "";
	private static String EMAIL_SUBJECT 			= "Thank you for your purchase!";
	private static String EMAIL_BODY 				= "Thank you for your order, an email will be sent to you shortly!";
	private static ArrayList<HashMap<String, Bitmap>> EMAIL_ATTACHMENTS = new ArrayList<HashMap<String,Bitmap>>();
    //END Email

	//For SMSMessage
	private FMSSmsManager 		 fmsSmsManager;
	private IntentFilter 		 mIntentFilter;
	private FMSSmsResultReceiver mFMSSmsResultReceiver;
	//Mien 4/23/2021: UNDER CONSTRUCTION, we could create a receiver to listen to the Acceptance message from the Artist and response to the customer.

	private ImageButton order_payment_btnBack;
	private Button		order_payment_btnPayment;
	private EditText 	order_payment_edtTotalAmount;
	private EditText 	order_payment_edtSubTotal;
	private EditText 	order_payment_edtTax;
	private EditText 	order_payment_edtPromotion;
	private EditText 	order_payment_edtWhere;
	private TextView 	order_payment_txtDate;
	private TextView 	order_payment_txtTime;
    private TextView 	order_payment_txtPaymentFinish;
    private String 	 	mClientToken;
    String 		mUserId;
    User 		mUser;
    Customer 	mCustomer;
    Artist 		mArtist;
	BigDecimal 	mOrderTotalAmount 	= new BigDecimal(0.0,MathContext.DECIMAL64);
    BigDecimal 	mPaymentAmount 		= new BigDecimal(0.0,MathContext.DECIMAL64);
    BigDecimal 	mSubTotalAmt 		= new BigDecimal(0.0,MathContext.DECIMAL64);
    BigDecimal 	mTaxAmt;
    BigDecimal 	mGeneralIncome;
	BigDecimal 	mArtistIncome;
	BigDecimal 	mPromotionAmt;
    String 		mSelectedProductItems;
    int    		mOrderNo;
    Transaction mTransaction;
    int			mTransactionCk;
	String 		mWhereTo;
	String 		mWhenTo;
	String 		mPaymentInstrumentType;
	String 		mPaymentStatus;
	String 		mPaymentCreditCard;
	String 		mBrainTreeTransactionId;
	String 		mBrainTreeTransactionCreatedDt;
	Boolean		mBrainTreeIsRefunded;
	private 	Braintree_GetClientTokenAsync 	braintreeGetClientTokenAsync;
	private 	Braintree_GetCustomerAsync 		braintreeGetCustomerAsync;

	@Override
	public void onResume(){
		super.onResume();
		//Receive result from the FMSMessageReceiver
		mFMSSmsResultReceiver 	= new FMSSmsResultReceiver();
		mIntentFilter     		= new IntentFilter(Params.SMS_SENT_ACTION);
		mIntentFilter.addAction(Params.SMS_DELIVERED_ACTION);
		FMSSmsResultReceiver.bindListener(this);
		registerReceiver(mFMSSmsResultReceiver, mIntentFilter);

		//UNDER CONSTRUCTION
		//RuntimePermissionUtils.requestReceiveSmsPermission(OrderPaymentActivity.this);
		//mFmsSmsOrderAcceptanceReceiver = new FMSSmsOrderAcceptanceReceiver();
		//mIntentFilter1 = new IntentFilter(Telephony.Sms.Intents.SMS_RECEIVED_ACTION);//This is SMS app action
		//registerReceiver(mFmsSmsOrderAcceptanceReceiver, mIntentFilter1);
	}
	@Override
	public void onPause(){
		super.onPause();
		unregisterReceiver(mFMSSmsResultReceiver);
		//unregisterReceiver(mFmsSmsOrderAcceptanceReceiver);
	}
	@Override
	protected void onCreate(Bundle savedInstanceState){
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_order_payment);

		EMAIL_ORDER_BANNER_BITMAP	= BitmapFactory.decodeResource(getResources(), R.drawable.fms_banner);

		//Obtain the data from the previous screen
		Bundle bundle 	= getIntent().getExtras();
		String strData 	= bundle.getString(Params.EXTRA);
		if (strData.equals(Params.EXTRA_FROM_MAP)) {
			mUser 		= (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
			mCustomer 	= (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
			mArtist 	= (Artist) getIntent().getSerializableExtra(Params.EXTRA_ARTIST_PROFILE);
			mSelectedProductItems = bundle.getString(Params.EXTRA_SELECTED_PRODUCT_ITEMS);
		}
		if (strData.equals(Params.EXTRA_FROM_CUST)) {
			mUserId 	= bundle.getString(Params.EXTRA_EMAIL);
		}
		if (mSelectedProductItems != null){
			System.out.println("Inside OrderPaymentActivity, onCreate, mSelectedOrderItems: " + mSelectedProductItems);
			//Parse mSelectedOrderItems to obtain the orderTotalAmount
			mSubTotalAmt 		= getOrderSubTotalAmount(mSelectedProductItems);
			mTaxAmt 			= mSubTotalAmt.multiply(Params.FLAT_PERCENTAGE_TAX).setScale(Params.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
			mOrderTotalAmount 	= mSubTotalAmt.add(mTaxAmt).setScale(Params.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
			mPromotionAmt 		= getOrderPromotionAmount(mSelectedProductItems);
		}
		else
			Toast.makeText(this, ORDER_NO_PRODUCT_MESSAGE, Toast.LENGTH_LONG).show();
		order_payment_btnPayment	= (Button) findViewById(R.id.order_payment_btnPayment);
		order_payment_btnBack 		= (ImageButton) findViewById(R.id.order_payment_details_btnBack);
		order_payment_edtTotalAmount= (EditText) findViewById(R.id.order_payment_edtTotalAmount);
		order_payment_edtSubTotal 	= (EditText) findViewById(R.id.order_payment_edtSubTotal);
		order_payment_edtTax 		= (EditText) findViewById(R.id.order_payment_edtTax);
		order_payment_edtPromotion 	= (EditText) findViewById(R.id.order_payment_edtPromotion);
		order_payment_edtWhere 		= (EditText) findViewById(R.id.order_payment_edtWhere);
		order_payment_txtDate 		= (TextView) findViewById(R.id.order_payment_txtDate);
		order_payment_txtTime 		= (TextView) findViewById(R.id.order_payment_txtTime);
		order_payment_edtTotalAmount.setText(mOrderTotalAmount.toPlainString());
		order_payment_edtTotalAmount.setEnabled(false);
		order_payment_edtSubTotal.setText(mSubTotalAmt.toPlainString());
		order_payment_edtSubTotal.setEnabled(false);
		order_payment_edtTax.setText(mTaxAmt.toPlainString());
		order_payment_edtTax.setEnabled(false);
		order_payment_edtPromotion.setText(mPromotionAmt.toPlainString());
		order_payment_edtPromotion.setEnabled(false);
		// Initialize place API
		if (!Places.isInitialized()) {
			Places.initialize(getApplicationContext(), this.getString(R.string.google_map_API_key));
		}
		PlacesClient placesClient = Places.createClient(this);
		String customerAddress = "";
		if (mCustomer!=null) {
			customerAddress = mCustomer.getAdd1()!=null? mCustomer.getAdd1(): "" + "" +
									 mCustomer.getAdd2()!=null? mCustomer.getAdd2(): "" + "\n" +
									 mCustomer.getCity()!=null? mCustomer.getCity(): "" + " " +
									 mCustomer.getState()!=null? mCustomer.getState(): "";
		} else Toast.makeText(this, Params.MSG_ORDER_NO_CUSTOMER, Toast.LENGTH_LONG).show();
		order_payment_edtWhere.setText(customerAddress.replace("+"," "));
		order_payment_txtDate.setText(USER_FRIENDLY_SDF_WITH_TIME.format(new Date()).substring(0,16));
		order_payment_txtTime.setText(USER_FRIENDLY_SDF_WITH_TIME.format(new Date()).substring(16));
		order_payment_txtDate.setOnClickListener(new View.OnClickListener(){
			@Override
			public void onClick(View v) {
				DialogFragment newFragment 		= new DatePickerFragment() {
					@Override
					public void onDateSet(DatePicker view, int year, int month, int day) {
						String strSelectedDate 	= month + 1 + "-" + day + "-" + year;//08-02-2019
						Date javaSelectedDate	= null;
						try {
							javaSelectedDate 	= Utils.JAVA_SDF_WITHOUT_TIME.parse(strSelectedDate);//MM-dd-yyyy
						} catch (ParseException e) {
							e.printStackTrace();
						}
						strSelectedDate  		= Utils.USER_FRIENDLY_SDF_WITHOUT_TIME.format(javaSelectedDate);//Fri, 2 Aug 2019
						order_payment_txtDate.setText(strSelectedDate);
					}
				};
				newFragment.show(getFragmentManager(), "datePicker");
			}
		});
		order_payment_txtTime.setOnClickListener(new View.OnClickListener(){
			@Override
			public void onClick(View v) {
				DialogFragment newFragment 		= new TimePickerFragment(){
				    @Override
                    public void onTimeSet(TimePicker view, int hourOfDay, int minute) {
                        String strSelectedTime 	= hourOfDay + ":" + minute; //18:36
						order_payment_txtTime.setText(strSelectedTime);
                    }
                };
				newFragment.show(getFragmentManager(), "timePicker");
			}
		});
		order_payment_btnBack.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				finish();
			}
		});
		//NOTE MIEN 2/21/2021: ERROR, user can't make the orders for the same Artist in a row, need TESTING,
		order_payment_btnPayment.setOnClickListener(new View.OnClickListener(){
			@Override
			public void onClick(View v) {
				submitPayment();
			}
		});
	}
	private void submitPayment(){
		DropInRequest dropInRequest = new DropInRequest();
		if (mCustomer!=null) {
			mClientToken = getClientToken(String.valueOf(mCustomer.getCustomerCk()));
		} else Toast.makeText(this, Params.MSG_ORDER_NO_CUSTOMER, Toast.LENGTH_LONG).show();
		if (mClientToken!=null) {
			//Mien note 07/15/2020: The Dropin request doesn't show up for the brand new customer
			//Mien 07/27/2020: FIXED
			dropInRequest.clientToken(mClientToken);
			startActivityForResult(dropInRequest.getIntent(this), Params.PAYMENT_REQUEST);
		} else Toast.makeText(this, Params.MSG_ORDER_NO_TOKEN, Toast.LENGTH_LONG).show();
	}
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == Params.PAYMENT_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                DropInResult result = data.getParcelableExtra(DropInResult.EXTRA_DROP_IN_RESULT);
                //Use the result to update your UI and send the payment method nonce to your server
				//Save Payment
				String dropInTotalAmount = order_payment_edtTotalAmount.getText().toString().trim();
				if (Utility.isNotNull(dropInTotalAmount)){
					mPaymentAmount 		= new BigDecimal(dropInTotalAmount, MathContext.DECIMAL64);
				} else mPaymentAmount 	= new BigDecimal(0, MathContext.DECIMAL64);
				PaymentMethodNonce nonce= result.getPaymentMethodNonce();
				String strNonce 		= nonce.getNonce();

				System.out.println("Inside OrderPaymentActivity, onActivityResult, strNonce:" + strNonce);
				if (mPaymentAmount.compareTo(new BigDecimal("0"))==1) {
					sendPayment(mPaymentAmount, strNonce, String.valueOf(mCustomer.getCustomerCk()),mUser.getUserId());
				}
				else {
					Toast.makeText(this, ORDER_ENTER_AMOUNT_PROMPT_MESSAGE, Toast.LENGTH_LONG).show();
				}
            } else if (resultCode == Activity.RESULT_CANCELED) {
				Toast.makeText(this, Params.MSG_ORDER_CANCEL_PAYMENT,Toast.LENGTH_LONG).show();
            } else {
                Exception error = (Exception) data.getSerializableExtra(DropInActivity.EXTRA_ERROR);
                Toast.makeText(this, Params.MSG_PAYMENT_INCOMPLETE + error, Toast.LENGTH_LONG).show();
            }
        }
    }
    private void sendPayment(BigDecimal paymentAmount, String nonce, String customerId, String userId){
		ArrayList parameter = new ArrayList();
		parameter.add(0,paymentAmount);
		parameter.add(1,nonce);
		parameter.add(2,customerId);
		parameter.add(3,userId);
		System.out.println("Inside OrderPaymentActivity, sendPayment, nonce:" + nonce);
		BrainTree_SavePaymentAsync brainTreeSavePaymentAsync = new BrainTree_SavePaymentAsync(this);
		brainTreeSavePaymentAsync.delegate = this;
		brainTreeSavePaymentAsync.execute(parameter);
	}
	@Override
	public void processSavePaymentFinish(String result){
	    mWhereTo = order_payment_edtWhere.getText().toString().replace("\n"," ").trim();
	    mWhenTo  = order_payment_txtDate.getText().toString() + " " + order_payment_txtTime.getText().toString();
		SaveOrdersAsync saveOrdersAsync = null;
	    System.out.println("Inside processSavePaymentFinish, result: " + result);
	    try {
			JSONObject jsonObject = new JSONObject(result);
			if (jsonObject.get("braintree_interaction_status").equals("SUCCESS")) {
				mBrainTreeTransactionId = jsonObject.getString("transaction_id");
				mPaymentInstrumentType 	= jsonObject.getString("payment_instrument_type");
				mPaymentStatus 			= jsonObject.getString("status");
				mBrainTreeTransactionCreatedDt = jsonObject.getString("created_date");

				String refundIds		= jsonObject.getString("refund_ids");
				JSONArray jarrRefundIds = new JSONArray(refundIds);
				String refundedTranId	= jsonObject.getString("refunded_transaction_id");
				if(jarrRefundIds.length()==0 && refundedTranId.equals("null")){
					//Mien Note 10/05/2022: refundIds.equals("null") means the current transaction does not have any refund transactions,
					//jarrRefundIds.length()==0 means the current transaction does not have a refunded transaction
					//The new order will always have isRefunded = false (stored 0 in the DB)
					mBrainTreeIsRefunded = false;
				} else
					mBrainTreeIsRefunded = true;
				if(mPaymentInstrumentType.equals(Params.PARAM_PAYMENT_METHOD_CC)) {
					JSONObject creditCard = jsonObject.getJSONObject("credit_card");
					mPaymentCreditCard 	= String.valueOf(creditCard);
				} else
					mPaymentCreditCard = null;
				Date date	= (Date) USER_FRIENDLY_SDF_WITH_TIME.parse(mWhenTo);//Fri, 2 Aug 2019 18:21
				mWhenTo 	= Utils.JAVA_SDF_WITH_TIME.format(date);//"MM-dd-yyyy HH:mm"
				if (mCustomer != null && mArtist != null) {
					saveOrdersAsync = new SaveOrdersAsync(this, mUser, mCustomer, mArtist, mPaymentAmount, mWhereTo, mWhenTo,
							mPaymentInstrumentType, mPaymentStatus, mPaymentCreditCard, mBrainTreeTransactionId, mBrainTreeTransactionCreatedDt, mBrainTreeIsRefunded);
				} else {
					Toast.makeText(this, ORDER_NO_ARTIST_MESSAGE, Toast.LENGTH_LONG).show();
				}
				saveOrdersAsync.delegate = this;
				if (mSelectedProductItems != null) {
					saveOrdersAsync.execute(mSelectedProductItems);
				} else {
					Toast.makeText(this, ORDER_NO_PRODUCT_MESSAGE, Toast.LENGTH_LONG).show();
				}
			} else {
				Toast.makeText(this, Params.MSG_PAYMENT_INCOMPLETE, Toast.LENGTH_LONG).show();
			}
		}catch (Exception e){
			e.printStackTrace();
		}
	}
	@Override
	public void processSaveOrdersFinish(String result) {
		//Clear the SharedPreference
		//SharedPreferencesExtension.removeFavoriteProductsList((MapsActivity)getParent());
		//IMPORTANT: THE USER HAS ABILITY TO ORDER PRODUCTS FROM MANY ARTISTS. IT NEEDS TO KNOW WHICH PAYMENT IS FOR WHICH ARTIST.
		//Mien Note 3/9/2021: ONE USER orders a certain ORDR_CK which associates with one or many ORDT_CK which associates to PDPD_CK and ARTS_CK
		//PAYMENT_CK associates with ORDR_CK.Therefore we can query which Payment_ck is for which order_ck and subsequently for which product_ck and artist_ck
        //Prepare the Transaction object to send to the server.
		JSONObject json = null;
		try {
			json = new JSONObject(result);
			if(json.getBoolean("status")){
				//Obtain the order No. for later use
				String orderNo = String.valueOf(json.getInt("value"));
				mOrderNo = Integer.parseInt(orderNo.replaceAll("[^0-9]", ""));

				//Process accounting transactions. Transaction is considered FINANCE HEADER (Another system considers this JOURNAL)
				mTransaction = new Transaction(mOrderNo,
												mUser.getUserCk(),
												mCustomer.getCustomerCk(),
												Params.TRANS_TYPE_ID_INVOICE,//1=Invoice
												Params.ACCOUNT_CK_RECEIVABLE,//2=AccountReceivable
												Utils.CURRENT_JAVA_DT,
												Params.TRANS_DESC,
												Params.TRANS_DATA,
												Params.TRANS_SPLIT_DELETED,
												Params.TRANS_MODIFY_USER);
				ArrayList<Transaction> transList = new ArrayList<>();
				transList.add(mTransaction);
				SaveTransactionsAsync saveTransactionsAsync;
				try {
					if (mUser != null && mCustomer != null) {
						saveTransactionsAsync = new SaveTransactionsAsync(this, mUser.getUserId());
						saveTransactionsAsync.delegate = this;
						saveTransactionsAsync.execute(transList);
					} else {
						Toast.makeText(this, Params.MSG_ORDER_NO_ACCOUNT, Toast.LENGTH_LONG).show();
					}
				} catch (ParseException e) {
					e.printStackTrace();
				}
			} else
				Toast.makeText(this, ORDER_INCOMPLETE_MESSAGE, Toast.LENGTH_LONG).show();
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
	@Override
	public void processSaveTransactionsFinish(String result){
		//If the transaction is saved successfully, 'result'  = TransactionCk
		mTransactionCk 	= Integer.valueOf(result);
        mGeneralIncome 	= mSubTotalAmt.multiply(Params.FLAT_PERCENTAGE_CHARGE).add(Params.FLAT_AMOUNT_BOOKING_FEES);
        mArtistIncome 	= (BigDecimal) mPaymentAmount.subtract(mGeneralIncome).subtract(mTaxAmt);//.subtract(FLAT_AMOUNT_BOOKING_FEES);
		//Transaction is considered FINANCE HEADER (Another system considers this JOURNAL)
        //Transaction Split is considered JOURNAL (Another system calls this POSTING)
		if (mTransactionCk > 0){
			//Establish transaction splits and save to DB
			saveTransactionSplit(mTransactionCk, mPaymentAmount, mArtistIncome, mGeneralIncome, mTaxAmt);//PASSED on physical device on 8/25/2022
			//Insert records to transaction relation tables (TRRL, TRRX) to indicate which transaction is related to which transaction
			//Ex: Payment transaction 2 is paid for Invoice transaction 1
			saveTransactionRelation(mTransactionCk);
			/*
			//Mien Note 09/09/2022: Consider to move this method to when the therapist click Finish the order.
			//Integrate with Stripe to Payout, using the "Separate charges and transfers",
			//Use the SOURCE_TRANSACTION parameter to tie a transfer to an existing charge
			//From Stripe:  By using source_transaction, the transfer request succeeds regardless of your available balance and the transfer itself only occurs once the charge’s funds become available.
			String transferResult = stripe_TransferToTransactionSplit(mOrderNo, mTransactionCk, mPaymentAmount, mArtistIncome, mGeneralIncome, mTaxAmt);
			try {
				JSONObject jsonObject = new JSONObject(transferResult);
				if(!jsonObject.getBoolean("status")){
					Toast.makeText(this, STRIPE_TRANSFER_INCOMPLETE_MESSAGE, Toast.LENGTH_LONG).show();
				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
			*/

			//Note Mien 6/29/2021: Need to show or log the exceptions from stripe_transfer
		} else
			Toast.makeText(this, ORDER_INCOMPLETE_MESSAGE, Toast.LENGTH_LONG).show();
	}
    //Prepare the EMAIL_BODY to send the order email
    @SuppressLint("JavascriptInterface")
	@Override
    public void processSaveTransactionSplitsFinish(String result) {
		//Note: At this point, we have mCustomer, mUser, mArtist, mOrderNo, orderTotalAmount, mSelectedOrderItem, everything was saved SUCCESSFULLY to DB
		//If they weren't saved successfully, this method wouldn't be executed.

		//Mien 12/12/2019: We can implement one of the solutions below, currently selecting 2.
		//1. Save the orderHtmlEmail.html to Database and storage, then Load the orderHtmlEmail.html file from storage to a string, using an AsyncTask like loading the image file
		//2. Load the html file to a webView webView.loadUrl("file:///android_asset/yourhtml.html");
		//3. Load the html string from an res/values/orderHtmlEmail--WORKING
		//String htmlAsString = getString(R.string.orderHtmlEmail); //used by WebView
		//content_web_view.loadData(content , "text/html; charset=utf-8","UTF-8");
		//Spanned htmlAsSpanned = Html.fromHtml(htmlAsString); //used by TextView

		//THIS METHOD IS WORKING
		//a. Obtain the json objects (mOrderNo, orderTotalAmount, mSelectedOrderItem) from this activity and populate the html email file
        WebView mWebView = (WebView) findViewById(R.id.webView1); //mWebView is invisible in GUI
        mWebView.getSettings().setJavaScriptEnabled(true);
		mWebView.getSettings().setBuiltInZoomControls(true);
		mWebView.requestFocusFromTouch();
		mWebView.setWebChromeClient(new WebChromeClient());
		mWebView.setWebContentsDebuggingEnabled(false);
        mWebView.addJavascriptInterface(this, "AndroidLoader");
        mWebView.addJavascriptInterface(this, "HtmlViewer");
        mWebView.loadUrl(Params.EMAIL_TEMPLATE_ORDER);//This method invoke the html file, where the two interface are invoked.

		//b. Populate html email string to EMAIL_BODY
		//WORKING
		mWebView.setWebViewClient(new WebViewClient() {

			@Override
            public void onPageFinished(WebView view, String url) {
				super.onPageFinished(view, url);
				mWebView.setWebViewClient(null);
				mWebView.loadUrl("javascript:window.HtmlViewer.showHtml('<html>'+document.getElementsByTagName('html')[0].innerHTML+'</html>');");//WORKING
            }
        });
	}
	@JavascriptInterface
	//Mien Note 07/28/2020: NOT_WORKING
	public String loadEmailBanner() {
		return Params.EMAIL_BANNER_IMAGE_NAME;
	}
	@JavascriptInterface
	public String loadProductsListJson() {
		//return "{\"key\":\"data\"}";//this return sample Json
		return mSelectedProductItems;
	}
    @JavascriptInterface
    public int loadOrderNo() {
        return mOrderNo;
    }
	@JavascriptInterface
	public String loadOrderWhereTo() {
		return mWhereTo;
	}
	@JavascriptInterface
	public String loadOrderWhenTo() {
		return mWhenTo;
	}
	@JavascriptInterface
	public String loadOrderSubTotal() {
		return mSubTotalAmt.toString();
	}
	@JavascriptInterface
	public String loadOrderTax() {
		return mTaxAmt.toString();
	}
	@JavascriptInterface
	public String loadOrderPromotion() {
		return mPromotionAmt.toString();
	}
	@JavascriptInterface
	public String loadOrderTotal() {
		return mSubTotalAmt.add(mTaxAmt).toString();
	}
	@JavascriptInterface
	public void showHtml(final String message){//NEED the final tag here
		//Mien Note 12/31/2019: NEED to add the "<![CDATA"
		EMAIL_BODY = "<![CDATA" + message;
		//Check permission to populate banner image
		Map<String, String> mapImages = new HashMap<String, String>();
		/*
		if (this.checkCallingOrSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE")==PackageManager.PERMISSION_GRANTED){

		}else {
			RuntimePermissionUtils.requestWriteExternalStoragePermission(this);
		}
		*/
		// Check if we have write permission
		int permissionWrite = ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
		int permissionRead = ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE);

		if ((permissionWrite != PackageManager.PERMISSION_GRANTED) || (permissionRead != PackageManager.PERMISSION_GRANTED)) {
			System.out.println("No write permission");
			// We don't have permission so prompt the user
			ActivityCompat.requestPermissions(
					this,
					RuntimePermissionUtils.PERMISSIONS,
					RuntimePermissionUtils.PERMISSIONS_CODE_WRITE_EXTERNAL_STORAGE
			);
		} else {
			if (!AndroidFileUtils.isExternalStorageReadOnly() && AndroidFileUtils.isExternalStorageWritable()) {
				System.out.println("Has write permission, start sending emails");
				mapImages = populateBannerImage();
				sendEmail(mapImages);
			}
		}

	}
	@Override
	public void onRequestPermissionsResult(final int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
		switch (requestCode) {
			case RuntimePermissionUtils.PERMISSIONS_REQUEST_SEND_SMS:
				if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
				} else {
					Toast.makeText(this, PERMISSIONS_REQUEST_SEND_SMS_REQUIRED, Toast.LENGTH_LONG).show();
				}
				return;
			case RuntimePermissionUtils.PERMISSIONS_REQUEST_RECEIVE_SMS:
				if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
				} else {
				}
				return;
			case RuntimePermissionUtils.PERMISSIONS_CODE_WRITE_EXTERNAL_STORAGE:
				if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
					System.out.println("Permission has just been granted, start sending emails");
					Map<String, String> mapImages = new HashMap<String, String>();
					mapImages = populateBannerImage();
					sendEmail(mapImages);
				} else {
					Toast.makeText(this, PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE_REQUIRED, Toast.LENGTH_LONG).show();
				}
				return;
		}
	}
	private Map<String, String> populateBannerImage (){
		Map<String, String> mapImages = new HashMap<String, String>();
		String imageId 		= "";
		String imagePath 	= "";
		File fileDir;
		//Populate banner image
		String fileName 	= Params.EMAIL_BANNER_IMAGE_NAME;//this.getString(R.string.fms_email_banner_image_name);
		Bitmap bitmap 		= BitmapFactory.decodeResource(this.getResources(), R.drawable.fms_banner);
		//To access the directory: Download/AndroidSDK built for x86/Picture/FMSImages/
		fileDir 			= AndroidFileUtils.getAlbumStorageDir(Params.PARAM_FMS_IMAGES_DIR);//this.getString(R.string.fms_image_sub_dir));
		imagePath 			= AndroidFileUtils.writeImage(bitmap, fileDir, fileName);
		imageId 			= Params.EMAIL_BANNER_CID;//this.getString(R.string.fms_email_banner_cid);
		mapImages.put(imageId, imagePath);//This is the banner image
		return mapImages;
	}
	private void sendEmail(Map<String, String> mapImages){
		ArrayList parameter = new ArrayList();
		EMAIL_RECIPIENTS_ADDRESS = mCustomer.getEmail();
		parameter.add(0, EMAIL_SUBJECT);
		parameter.add(1, EMAIL_BODY);
		parameter.add(2, Params.EMAIL_SENDER_ADDRESS);
		parameter.add(3, EMAIL_RECIPIENTS_ADDRESS);
		parameter.add(4, mapImages);
		//It is better to use matcher to validate the sender address and password before sending emails
		if ((Utility.isNotNull(Params.EMAIL_SENDER_USERNAME) && Utility.isNotNull(Params.EMAIL_SENDER_PASSWORD))) {
			try {
				SendEmailsAsync_WithEmbeddedImages sendEmailsAsyncWithEmbeddedImages = new SendEmailsAsync_WithEmbeddedImages(this, Params.EMAIL_SENDER_USERNAME, Params.EMAIL_SENDER_PASSWORD);
				sendEmailsAsyncWithEmbeddedImages.delegate = this;
				sendEmailsAsyncWithEmbeddedImages.execute(parameter);
			} catch (ParseException e) {
				e.printStackTrace();
			}
		}
	}

    @Override
    public void processSendEmailFinish(String output) {
        order_payment_txtPaymentFinish = (TextView) findViewById(R.id.order_payment_txtPaymentFinish);
        JSONObject jsonObject = null;
		try {
			jsonObject = new JSONObject(output);
			if (jsonObject.getBoolean("status")) {
				order_payment_txtPaymentFinish.setText(ORDER_COMPLETE_MESSAGE);
				//Send the artist a text message to notify him
				RuntimePermissionUtils.requestSendSmsPermission(OrderPaymentActivity.this);
				if(this.checkCallingOrSelfPermission("android.permission.SEND_SMS")==PackageManager.PERMISSION_GRANTED) {
					List<String> numberList = new ArrayList<>();
					//numberList.add(getArtistPhoneNumber(mArtist));
					numberList.add("5556");
					List<String> messageList = new ArrayList<>();
					messageList.add(ORDER_SMS_MESSAGE);
					fmsSmsManager = FMSSmsManager.newInstance(this, numberList, messageList);
					fmsSmsManager.sendNextMessage();
				}
			}
			else
				order_payment_txtPaymentFinish.setText(EMAIL_INCOMPLETE_MESSAGE);
		} catch (JSONException e) {
			e.printStackTrace();
		}
    }

	@Override
	public void messageReceived(String message) {
		//Toast.makeText(this, "The message is sent to the artist to notify him about your order. Message: "
		//		+ message, Toast.LENGTH_LONG).show();
		System.out.println("Inside OrderPaymentActivity, messageReceived, message: " + message);
		//UNDER CONSTRUCTION
		//1. Save result to database to keep track
		//2. Listen to the Accept/Decline message from the artist. Get the text message from the SMS dialog.
		//If it is a "YES", send message "The artist accepted your order, you are all set." to the sender phone number.
		//If it is a "NO", send message "The artist declined your order, please order another time or another service." to the sender phone number
		//Send the reply message

	}
	private String getClientToken(String customerId) {
		//Mien note 07/10/2020: Since customerId parameter is required to have the vault feature (display previous used CC for the customer),
		// It needs to check if the customer exists in Braintree
		braintreeGetCustomerAsync = new Braintree_GetCustomerAsync(this);
		braintreeGetClientTokenAsync = new Braintree_GetClientTokenAsync(this);
        String braintreeCustomer = "";
		String clientToken = "";
		try {
			//Note: Since BrainTree doesn't accept a customerId with special character while our customerId is always an email.
			//we should use customerCK which is always a number to communicate with BrainTree.
			//CustomerId MUST exist in BrainTree
			braintreeCustomer = braintreeGetCustomerAsync.execute(customerId).get();
			if (braintreeCustomer != null) {
				clientToken = braintreeGetClientTokenAsync.execute(customerId).get();
			} else {
				clientToken = Params.BRAINTREE_TOKENIZATION_KEY;
			}
		} catch (ExecutionException|InterruptedException e) {
			e.printStackTrace();
		}
		return clientToken;
	}
	private BigDecimal getOrderSubTotalAmount(String selectedItems){
		List<ProductItem> list = Order.getOrderProductList(selectedItems);
		BigDecimal totalAmt = new BigDecimal(0.0, MathContext.DECIMAL64);
		if (list!= null){
			for(ProductItem item:list){
				totalAmt = (BigDecimal)totalAmt.add(item.getProductPriceFinal());
			}
		}
		return totalAmt;
	}
	private BigDecimal getOrderPromotionAmount(String selectedItems){
		List<ProductItem> list = Order.getOrderProductList(selectedItems);
		BigDecimal promotionAmt = new BigDecimal(0.0, MathContext.DECIMAL64);
		promotionAmt = Order.getOrderPromotionAmount(this, list);
		return promotionAmt;
	}
	private String getArtistPhoneNumber(Artist artist){
		Customer customer = new Customer();
		customer = artist.getCustomer();
		String artistPhoneNumer = customer.getMobile();
		System.out.println("artistPhoneNumer: " + artistPhoneNumer);
		return artistPhoneNumer;
	}
	private void saveTransactionSplit(int transactionCk, BigDecimal paymentAmt, BigDecimal artistIncome, BigDecimal generalIncome, BigDecimal taxAmt){
		ArrayList<TransactionSplit> transSplitList = new ArrayList<>();
		TransactionSplit transactionSplit0 = new TransactionSplit(0,
				transactionCk,//TransactionCk
				Params.ACCOUNT_CK_RECEIVABLE,//2(AccountReceivable)
				Utils.CURRENT_SQL_DT,
				Params.TRANS_SPLIT0_DESC,
				Params.TRANS_SPLIT_QUANTITY,//1
				paymentAmt,
				paymentAmt.multiply(new BigDecimal(Params.TRANS_SPLIT_QUANTITY,MathContext.DECIMAL64)),
				paymentAmt.multiply(new BigDecimal(Params.TRANS_SPLIT_QUANTITY,MathContext.DECIMAL64)),
				Params.TRANS_SPLIT_DELETED,
				Params.TRANS_MODIFY_USER );
		transSplitList.add(transactionSplit0);

		TransactionSplit transactionSplit1 = new TransactionSplit(1,
				transactionCk,//TransactionCk
				Params.ACCOUNT_CK_ARTIST_PAYABLE,//5(AccountPayable)
				Utils.CURRENT_SQL_DT,
				Params.TRANS_SPLIT1_DESC,
				Params.TRANS_SPLIT_QUANTITY,//1
				artistIncome.negate(),
				artistIncome.multiply(new BigDecimal(Params.TRANS_SPLIT_QUANTITY,MathContext.DECIMAL64)).negate(),
				artistIncome.multiply(new BigDecimal(Params.TRANS_SPLIT_QUANTITY,MathContext.DECIMAL64)).negate(),
				Params.TRANS_SPLIT_DELETED,
				Params.TRANS_MODIFY_USER);
		transSplitList.add(transactionSplit1);

		TransactionSplit transactionSplit2 = new TransactionSplit(2,
				transactionCk,//TransactionCk
				Params.ACCOUNT_CK_INCOME,//7=General Income.
				Utils.CURRENT_SQL_DT,
				Params.TRANS_SPLIT2_DESC,
				Params.TRANS_SPLIT_QUANTITY,//1
				generalIncome.negate(),
				generalIncome.multiply(new BigDecimal(Params.TRANS_SPLIT_QUANTITY,MathContext.DECIMAL64)).negate(),
				generalIncome.multiply(new BigDecimal(Params.TRANS_SPLIT_QUANTITY,MathContext.DECIMAL64)).negate(),
				Params.TRANS_SPLIT_DELETED,
				Params.TRANS_MODIFY_USER );
		transSplitList.add(transactionSplit2);

		TransactionSplit transactionSplit3 = new TransactionSplit(3,
				transactionCk,//TransactionCk
				Params.ACCOUNT_CK_TAX,//6=Tax
				Utils.CURRENT_SQL_DT,
				Params.TRANS_SPLIT3_DESC,
				Params.TRANS_SPLIT_QUANTITY,//1
				taxAmt.negate(),
				taxAmt.multiply(new BigDecimal(Params.TRANS_SPLIT_QUANTITY,MathContext.DECIMAL64)).negate(),
				taxAmt.multiply(new BigDecimal(Params.TRANS_SPLIT_QUANTITY,MathContext.DECIMAL64)).negate(),
				Params.TRANS_SPLIT_DELETED,
				Params.TRANS_MODIFY_USER );
		transSplitList.add(transactionSplit3);

		try {
			if (mUser != null && mCustomer != null) {
				SaveTransactionSplitsAsync saveTransactionSplitsAsync = new SaveTransactionSplitsAsync(this, mUser, mCustomer);
				saveTransactionSplitsAsync.delegate = this;
				saveTransactionSplitsAsync.execute(transSplitList);
			} else {
				Toast.makeText(this, Params.MSG_ORDER_NO_ACCOUNT, Toast.LENGTH_LONG).show();
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
	}
	/*
	private String stripe_TransferToTransactionSplit(int orderCk, int transactionCk, BigDecimal paymentAmt,
												   BigDecimal artistIncome, BigDecimal generalIncome, BigDecimal taxAmt) {
		String retVal = null;
		//HashMap<String, Object> chargesTransfers = new HashMap();
		JSONArray chargesTransfers = new JSONArray();
		try{
			//HashMap<String, Object> charge = new HashMap();
			JSONObject charge = new JSONObject();
			charge.put("amount", paymentAmt);
			charge.put("destination", "CHARGE");
			charge.put("index", 0);
			//chargesTransfers.put("charge", charge);
			chargesTransfers.put(charge);

			//HashMap<String, Object> transfer1 = new HashMap();
			JSONObject transfer1 = new JSONObject();
			transfer1.put("amount", artistIncome);
			transfer1.put("destination", mArtist.getCustomer().getCustomerCk());
			transfer1.put("index", 1);
			//chargesTransfers.put("artist", transfer1);
			chargesTransfers.put(transfer1);

			//HashMap<String, Object> transfer2 = new HashMap();
			JSONObject transfer2 = new JSONObject();
			transfer2.put("amount", generalIncome);
			transfer2.put("destination", Params.STRIPE_INCOME_CONNECT_ACCOUNT_CUSTCK);//"PLATFORM");
			transfer2.put("index", 2);
			//chargesTransfers.put("platform", transfer2);
			chargesTransfers.put(transfer2);

			//HashMap<String, Object> transfer3 = new HashMap();
			JSONObject	transfer3 = new JSONObject();
			transfer3.put("amount", taxAmt);
			transfer3.put("destination", Params.STRIPE_TAX_CONNECT_ACCOUNT_CUSTCK);
			transfer3.put("index", 3);
			//chargesTransfers.put("tax", transfer3);
			chargesTransfers.put(transfer3);

			//Integrate with Stripe to Payout, using the "Separate charges and transfers",
			//using the source_transaction parameter to tie a transfer to an existing charge
			JSONObject chargesTranfersAsyncParams = new JSONObject();

			//jsonArrayChargesTransfer = new JSONArray(chargesTransfers.toString());
			chargesTranfersAsyncParams.put("chargesTransfers", chargesTransfers);
			//chargesTranfersAsyncParams.put("chargesTransfers", jsonArrayChargesTransfer);
			chargesTranfersAsyncParams.put("userId", mUser.getUserId());
			chargesTranfersAsyncParams.put("custCk", mCustomer.getCustomerCk());
			chargesTranfersAsyncParams.put("orderCk", orderCk);
			chargesTranfersAsyncParams.put("paymentMethodType", Params.STRIPE_PAYMENT_METHOD_TYPE);
			chargesTranfersAsyncParams.put("currency", Params.STRIPE_CURRENCY);
			chargesTranfersAsyncParams.put("transactionCk", transactionCk);

			Stripe_SeparateChargesTransfersAsync stripe_separateChargesTransfersAsync = new Stripe_SeparateChargesTransfersAsync(this);
			retVal = stripe_separateChargesTransfersAsync.execute(chargesTranfersAsyncParams.toString()).get();
		} catch (JSONException | ExecutionException | InterruptedException e){
			e.printStackTrace();
		}
		return retVal;
	}
	*/

	private void saveTransactionRelation(int transactionCk){
		SaveRelationAsync saveRelationAsync = null;
		SaveTransactionRelationAsync saveTransactionRelationAsync = null;
		int relationCk = -1;
		try {
			saveRelationAsync = new SaveRelationAsync(this);
			relationCk = saveRelationAsync.execute().get();
			ArrayList<Integer> param = new ArrayList<>();
			if (relationCk >= 0){
				param.add(0,relationCk);
				param.add(1,transactionCk);
				saveTransactionRelationAsync = new SaveTransactionRelationAsync(this);
				saveTransactionRelationAsync.execute(param);
			}
		} catch (InterruptedException | ExecutionException e) {
			e.printStackTrace();
		}
	}
}


