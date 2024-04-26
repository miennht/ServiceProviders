package fantasticmassage.com;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;

import DAO.Customer;
import DAO.Stripe_PaymentMethod;
import DAO.SharedViewModel;
import DAO.User;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import utility.Params;
import utility.UISettings;

import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import com.stripe.android.PaymentConfiguration;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

public class RegisterCustomer_BankAccountFragment extends Fragment implements LoadCustomerAsyncResponseInterface{
    private static final String MSG_MISSING_REQUIRED_DATA = "Please enter required data.";
    private static final String MSG_SAVE_PAYMENT_METHOD_ERROR = "Error occured when processing the payment method, please contact Administrator!";
    private static final String MSG_SAVE_PAYMENT_METHOD_SUCCESS = "The payment method was saved: ";
    private static final String MSG_SAVE_STRIPE_ACCOUNT_ERROR = "Error occured when creating the Stripe account, please contact Administrator!";
    private static final String MSG_SAVE_STRIPE_ACCOUNT_SUCCESS = "The Stripe account was saved: ";
    private static final String MSG_SAVE_STRIPE_ACCOUNT_LINK_ERROR = "Error occured when creating the Stripe account link, please contact Administrator!";
    private static final String MSG_SAVE_STRIPE_ACCOUNT_LINK_SUCCESS = "The Stripe account link was created ";
    private static final String MSG_SAVE_STRIPE_EXTERNAL_ACCOUNT_ERROR = "Error occured when creating the Stripe bank account.";
    private static final String MSG_SAVE_STRIPE_EXTERNAL_ACCOUNT_SUCCESS = "The Stripe bank account was created ";
    private static final String STRIPE_ACCOUNT_LINK_REFRESH_URL = "";//"https://example.com/reauth";
    private static final String STRIPE_ACCOUNT_LINK_RETURN_URL = "";//https://example.com/return";
    private static final String STRIPE_ACCOUNT_LINK_TYPE = "account_onboarding";
    private static final String MSG_FINISH_ONBOARDING = "You haven't finished the onboarding process.";

    private static Spinner  spnPaymentOption;
    private static Spinner  spnAccountType;
    private static EditText txtBankName;
    private static EditText txtRoutingNumber;
    private static EditText txtAccountNumber;
    private static ImageButton btnBack;
    private static Button   btnBankAccountSave;
    private static TextView txtError;
    private static TextView txtFinishOnboarding;
    private static TextView txtToAccountLink;
    private static WebView  mWebView;

    private static final String ARG_PARAM1 = "param1";
    private static Context  mContext;
    private static Bundle   mBundle;
    private static User     mUser;
    private static Customer mCustomer;
    private static String   mStripeAccountId;
    private SharedViewModel viewModel;

    public RegisterCustomer_BankAccountFragment() {
        // Required empty public constructor
    }
    public static RegisterCustomer_BankAccountFragment newInstance(Context context, Bundle bundle){
        RegisterCustomer_BankAccountFragment fragment = new RegisterCustomer_BankAccountFragment();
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
        viewModel = new ViewModelProvider(getActivity()).get(SharedViewModel.class);
        viewModel.getUser().observe(getActivity(), new Observer<User>(){
            @Override
            public void onChanged(@Nullable User updatedObject) {
                if (updatedObject != null) {
                    mUser = updatedObject;
                }
            }
        });
        PaymentConfiguration.init(
                mContext,
                "pk_test_51IsdQkK3GIdAPzMtNQHygfatTfzbHrhP7bdW66yAAT3oHQOcAV7BxMqU0JoBnD0GpTZ5OgoDOfbmyp2A0TANKIzZ00RBq5GwQI"
        );
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_register_customer_bank_account, container, false);
        UISettings.setupUI(rootView.findViewById(R.id.fragment_register_bank_account),getActivity());
        declareAndInitializeData(rootView);
        return rootView;
    }
    private void declareAndInitializeData(View rootView) {
        spnPaymentOption    = (Spinner) rootView.findViewById(R.id.register_bank_account_spnPaymentOption);
        spnAccountType      = (Spinner) rootView.findViewById(R.id.register_bank_account_spnAccountType);
        txtBankName         = (EditText) rootView.findViewById(R.id.register_bank_account_edtBankName);
        txtRoutingNumber    = (EditText) rootView.findViewById(R.id.register_bank_account_edtRoutingNo);
        txtAccountNumber    = (EditText) rootView.findViewById(R.id.register_bank_account_edtAccountNo);
        txtError            = (TextView) rootView.findViewById(R.id.register_bank_account_txtError);
        txtFinishOnboarding = (TextView) rootView.findViewById(R.id.register_bank_account_txtFinishOnboarding);
        txtToAccountLink    = (TextView) rootView.findViewById(R.id.register_bank_account_txtToAccountLink);
        btnBack             = (ImageButton) rootView.findViewById(R.id.register_bank_account_btnBack);
        mWebView            = (WebView) rootView.findViewById(R.id.register_bank_account_webView1); //mWebView is invisible in GUI
        mCustomer           = getCustomer(mUser.getUserId());
        mStripeAccountId    = Stripe_PaymentMethod.getStripeAccountId(mCustomer.getCustomerCk(),mContext);
        displayPaymentMethod(mCustomer.getCustomerCk());
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().finish();
            }
        });
        btnBankAccountSave  = (Button) rootView.findViewById(R.id.register_bank_account_btnSaveBankAccount);
        btnBankAccountSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String result = createStripeAccount_CreateExternalAccount_SavePaymentMethod_Onboarding();
                txtError.setText(result);
            }
        });
        //Remind actor to onboard if there is an account created for her
        //Mien 09/27/2022: It needs a variable to check if the customer is onboarding
        if(mStripeAccountId!=null) {
            showOnboardingReminderAndAccountLink(mCustomer.getCustomerCk(), mStripeAccountId);
        }
    }
    private void displayPaymentMethod(int customerCk){
        Stripe_GetArtistPaymentMethodAsync stripeGetArtistPaymentMethodAsync = new Stripe_GetArtistPaymentMethodAsync(mContext);
        try {
            ArrayList<Stripe_PaymentMethod> stripePaymentMethods = stripeGetArtistPaymentMethodAsync.execute(customerCk).get();
            if (!stripePaymentMethods.isEmpty()) {
                Stripe_PaymentMethod stripePaymentMethod = stripePaymentMethods.get(0);
                if (stripePaymentMethod != null) {
                    txtBankName.setText(stripePaymentMethod.getBankName());
                    txtRoutingNumber.setText(stripePaymentMethod.getRoutingNo());
                    txtAccountNumber.setText(stripePaymentMethod.getBankAccountNo());
                }
            }
        } catch (ExecutionException|InterruptedException e) {
            e.printStackTrace();
        }
    }
    private String createStripeAccount_CreateExternalAccount_SavePaymentMethod_Onboarding(){
        String stripeAccountCreationResult = null;
        if (Utility.isNotNull(spnPaymentOption.getSelectedItem().toString())&&
                Utility.isNotNull(spnAccountType.getSelectedItem().toString())&&
                Utility.isNotNull(txtBankName.getText().toString())&&
                Utility.isNotNull(txtRoutingNumber.getText().toString())&&
                Utility.isNotNull(txtAccountNumber.getText().toString())) {
            JSONObject  jsonAccountParams  = new JSONObject();
            String  userId      = mUser.getUserId();
            int     custCk      = mCustomer.getCustomerCk();
            String  custEmail   = mCustomer.getEmail();
            String  custFullName= mCustomer.getFirstName()+ " " + mCustomer.getLastName();
            String  stripeAccountType= null;
            String  stripeAccountCapabilities_CardPayments = null;
            String  stripeAccountCapabilities_Transfers = null;
            try {
                jsonAccountParams.put("userId", userId);
                jsonAccountParams.put("custCk", custCk);
                jsonAccountParams.put("custEmail", custEmail);
                //I. Create Stripe Account
                if (mStripeAccountId==null) {
                    Stripe_CreateAccountAsync stripeCreateAccountAsync = new Stripe_CreateAccountAsync(mContext);
                    stripeAccountCreationResult = stripeCreateAccountAsync.execute(jsonAccountParams.toString()).get();
                    JSONObject jsonStripeAccountResult = new JSONObject(stripeAccountCreationResult);

                    if (jsonStripeAccountResult.getBoolean("status")) {
                        //stripeAccountCreationResult = MSG_SAVE_STRIPE_ACCOUNT_SUCCESS + jsonStripeAccountResult.getString("object") ;
                        //String accountId = jsonStripeAccountResult.getString("error_msg");
                        //mStripeAccountId = jsonStripeAccountResult.getString("error_msg");
                        JSONObject jsonStripeAccount= new JSONObject(jsonStripeAccountResult.getString("error_msg"));
                        mStripeAccountId 			= jsonStripeAccount.getString("id");
                        stripeAccountType			= jsonStripeAccount.getString("type");
                        JSONObject stripeAccountCapabilities 	= jsonStripeAccount.getJSONObject("capabilities");
                        stripeAccountCapabilities_CardPayments = stripeAccountCapabilities.getString("card_payments");
                        stripeAccountCapabilities_Transfers = stripeAccountCapabilities.getString("transfers");
                        System.out.println("Inside StripeWS, accountCapabilities_CardPayments:" + stripeAccountCapabilities_CardPayments);
                        System.out.println("Inside StripeWS, accountCapabilities_Transfers:" + stripeAccountCapabilities_CardPayments);
                        stripeAccountCreationResult = MSG_SAVE_STRIPE_ACCOUNT_SUCCESS + mStripeAccountId;
                    } else {
                        stripeAccountCreationResult = MSG_SAVE_STRIPE_ACCOUNT_ERROR + jsonStripeAccountResult.getString("error_msg");
                        return stripeAccountCreationResult;
                    }
                }
                //jsonAccountParams.put("stripeAccountId", accountId);
                jsonAccountParams.put("stripeAccountId", mStripeAccountId);
                jsonAccountParams.put("stripeAccountType", stripeAccountType);
                jsonAccountParams.put("stripeAccountCapabilities_CardPayments", stripeAccountCapabilities_CardPayments);
                jsonAccountParams.put("stripeAccountCapabilities_Transfers", stripeAccountCapabilities_Transfers);
                jsonAccountParams.put("custFullName", custFullName);
                jsonAccountParams.put("paymentOption", spnPaymentOption.getSelectedItem().toString());
                jsonAccountParams.put("bankAccountType", spnAccountType.getSelectedItem().toString());
                jsonAccountParams.put("bankName", txtBankName.getText());
                jsonAccountParams.put("routingNo", txtRoutingNumber.getText());
                jsonAccountParams.put("accountNo", txtAccountNumber.getText());
                jsonAccountParams.put("modifyUser", userId);
                //II. Create external account (bank account)--There are two ways:
                // 1) using backendAPI - pass all the bank information to server
                // 2) using stripe.js to validate bank information (recommended), create the token from client side and pass token to server side
                //Stripe_CreateBankToken(jsonAccountParams);
                if (!isExternalBankAccountExists(mStripeAccountId)) {
                    Stripe_CreateExternalAccountAsync stripe_createExternalAccountAsync = new Stripe_CreateExternalAccountAsync(mContext);
                    String saveBankAccountResult = stripe_createExternalAccountAsync.execute(jsonAccountParams.toString()).get();
                    JSONObject jsonStripeExternalAccountCreation = new JSONObject(saveBankAccountResult);
                    if (jsonStripeExternalAccountCreation.getBoolean("status")) {
                        String bankAccountId = jsonStripeExternalAccountCreation.getString("error_msg");
                        stripeAccountCreationResult = MSG_SAVE_STRIPE_EXTERNAL_ACCOUNT_SUCCESS + bankAccountId;
                    } else {
                        stripeAccountCreationResult = MSG_SAVE_STRIPE_EXTERNAL_ACCOUNT_ERROR + "\n" + jsonStripeExternalAccountCreation.getString("error_msg");
                        return stripeAccountCreationResult;
                    }
                } else {
                    //Mien Note 09/30/2022: System throws permission error when attempting to update an external account, delete an external account, create an extra external account
                    //Have found a solution to delete an old external account
                    Stripe_DeleteAndCreateExternalAccountAsync stripe_deleteAndCreateExternalAccountAsync = new Stripe_DeleteAndCreateExternalAccountAsync(mContext);
                    String saveBankAccountResult = stripe_deleteAndCreateExternalAccountAsync.execute(jsonAccountParams.toString()).get();
                    JSONObject jsonStripeExternalAccountCreation = new JSONObject(saveBankAccountResult);
                    if (jsonStripeExternalAccountCreation.getBoolean("status")) {
                        String bankAccountId = jsonStripeExternalAccountCreation.getString("error_msg");
                        stripeAccountCreationResult = MSG_SAVE_STRIPE_EXTERNAL_ACCOUNT_SUCCESS + bankAccountId;
                    } else {
                        stripeAccountCreationResult = MSG_SAVE_STRIPE_EXTERNAL_ACCOUNT_ERROR + "\n" + jsonStripeExternalAccountCreation.getString("error_msg");
                        return stripeAccountCreationResult;
                    }
                }
                //III. Save payment method to FMS
                SaveArtistPaymentMethodAsync saveArtistPaymentMethodAsync = new SaveArtistPaymentMethodAsync(mContext);
                String savePaymentMethodResult = saveArtistPaymentMethodAsync.execute(jsonAccountParams.toString()).get();
                JSONObject json = new JSONObject(savePaymentMethodResult);
                if (json.getBoolean("status")) {
                    stripeAccountCreationResult = MSG_SAVE_PAYMENT_METHOD_SUCCESS + (String.valueOf(json.getInt("value"))) ;
                } else {
                    stripeAccountCreationResult = MSG_SAVE_PAYMENT_METHOD_ERROR + json.getString("error_msg");
                    return stripeAccountCreationResult;
                }
                //IV. Create account link
                //String accountLink = generateAccountLink(mUser.getUserId(), custCk, accountId);
                String accountLink = generateAccountLink(mUser.getUserId(), custCk, mStripeAccountId);
                if (accountLink != null) {
                    redirectToAccountLink(accountLink);
                } else {
                    stripeAccountCreationResult = MSG_SAVE_STRIPE_ACCOUNT_LINK_ERROR;
                }
            } catch (JSONException|ParseException|InterruptedException|ExecutionException e) {
                e.printStackTrace();
            }
        } else{
            stripeAccountCreationResult = MSG_MISSING_REQUIRED_DATA;
        }
        return stripeAccountCreationResult;
    }
    private Customer getCustomer(String userId){
        Customer customer = null;
        LoadCustomerAsync_ByUserId loadCustomerAsyncByUserId = new LoadCustomerAsync_ByUserId(mContext);
        loadCustomerAsyncByUserId.delegate = this;
        try {
            customer = loadCustomerAsyncByUserId.execute(userId).get();
        } catch (ExecutionException|InterruptedException e) {
            e.printStackTrace();
        }
        return customer;
    }
    @Override
    public void processLoadCustomerFinish(Customer customer) {

    }
    private void Stripe_CreateBankToken(JSONObject json){
        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.getSettings().setBuiltInZoomControls(true);
        mWebView.requestFocusFromTouch();
        mWebView.setWebChromeClient(new WebChromeClient());
        mWebView.addJavascriptInterface(this, "AndroidLoader");
        mWebView.addJavascriptInterface(this, "HtmlViewer");
        mWebView.loadUrl(Params.EMAIL_TEMPLATE_BANKACCT_VALIDATION);//a. This method invoke the html file, where the two interface are invoked to populate data to the html
        //b. Populate html string to the error string
        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                mWebView.setWebViewClient(null);
                mWebView.loadUrl("javascript:window.HtmlViewer.showHtml('<html>'+document.getElementsByTagName('html')[0].innerHTML+'</html>');");//WORKING
            }
        });
    }
    private void showOnboardingReminderAndAccountLink(int custCk, String accountId){
        Boolean isAccountDetailsSubmitted = Stripe_PaymentMethod.isStripeAccountDetailsSubmitted(accountId,mContext);
        if (!isAccountDetailsSubmitted){
            txtFinishOnboarding.setVisibility(View.VISIBLE);
            txtFinishOnboarding.setClickable(true);
            txtFinishOnboarding.setText(MSG_FINISH_ONBOARDING);
            //Generate the accountLink
            String accountLink = generateAccountLink(mUser.getUserId(), custCk, accountId);
            if (accountLink!=null){
                txtToAccountLink.setVisibility(View.VISIBLE);
                txtToAccountLink.setClickable(true);
                txtToAccountLink.setMovementMethod(LinkMovementMethod.getInstance());
                String text = "<a href='" + accountLink + "'> ClICK HERE </a>";
                txtToAccountLink.setText(Html.fromHtml(text));
            }
        }
    }

    private String generateAccountLink(String userId, int custCk, String accountId){
        //IV. Create account link
        String accountLinkURL = null;
        JSONObject jsonAccountLinkParams = new JSONObject();
        try {
            jsonAccountLinkParams.put("userId", userId);
            jsonAccountLinkParams.put("custCk", custCk);
            jsonAccountLinkParams.put("accountId", accountId);
            jsonAccountLinkParams.put("refreshUrl", STRIPE_ACCOUNT_LINK_REFRESH_URL);
            jsonAccountLinkParams.put("returnUrl", STRIPE_ACCOUNT_LINK_RETURN_URL);
            jsonAccountLinkParams.put("accountLinkType", STRIPE_ACCOUNT_LINK_TYPE);
            Stripe_CreateAccountLinkAsync stripe_createAccountLinkAsync = new Stripe_CreateAccountLinkAsync(mContext);
            String stripeAccountLinkCreationResult = stripe_createAccountLinkAsync.execute(jsonAccountLinkParams.toString()).get();
            JSONObject jsonStripeAccountLinkCreation = new JSONObject(stripeAccountLinkCreationResult);
            if (jsonStripeAccountLinkCreation.getBoolean("status")){
                accountLinkURL = jsonStripeAccountLinkCreation.getString("error_msg");
                System.out.println("URL: " + accountLinkURL);
                return accountLinkURL;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return accountLinkURL;
    }
    @SuppressLint("ResourceType")
    private void redirectToAccountLink(String accountLink){
        FragmentTransaction trans;
        trans = ((AppCompatActivity)mContext).getSupportFragmentManager().beginTransaction();
        trans.replace(((ViewGroup)getView().getParent()).getId(), RegisterCustomer_BankAccountFragment_AccountLinkFragment.newInstance(mContext, accountLink));
        ((ViewGroup)getView().getParent()).getId();
        //trans.replace(R.layout.fragment_register_customer_bank_account, RegisterCustomer_AccountLink.newInstance(mContext, accountLink));
        trans.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        trans.addToBackStack(null);
        trans.commit();
    }
    //Check if the Stripe Account has an external account (bank account) associated to it.
    //Under construction
    private boolean isExternalBankAccountExists(String stripeAccountId){
        return false;
    }
    @JavascriptInterface
    public String loadCustomerFullName() {
        return mCustomer.getFirstName()+ " " + mCustomer.getLastName();
    }
    @JavascriptInterface
    public String loadAccountHolderType() {
        return "individual";
    }
    @JavascriptInterface
    public String loadBankName() {
        return txtBankName.getText().toString();
    }
    @JavascriptInterface
    public String loadRoutingNumber() {
        return txtRoutingNumber.getText().toString();
    }
    @JavascriptInterface
    public String loadAccountNumber() {
        return txtAccountNumber.getText().toString();
    }
    @JavascriptInterface
    public void showHtml(final String message){//NEED the final tag here
        //Mien Note 12/31/2019: NEED to add the "<![CDATA"
        System.out.println("message: " + message);
        String htmlError = "<![CDATA" + message;
        txtError.setText(htmlError);
    }

}