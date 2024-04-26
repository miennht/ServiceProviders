package utility;

import java.math.BigDecimal;
import java.math.MathContext;

public class Params {
    public static final String IMAGE_DIR                    = "C:\\LENOVO\\TEMP\\FMSImages";
    public static final String AWS_S3_BUCKET                = "fms-customer-images";//"bucket1685031772569";
    public static final String IMAGE_COUNTRY_FLAG_DIR       = "C:\\LENOVO\\TEMP\\FMSWorldCountries\\flags\\48x48";//Download from https://stefangabos.github.io/world_countries/
    public static final String AWS_S3_BUCKET_COUNTRY_FLAG   = "bucket1680127471574/48x48";
    //Mien note 5/12/2023: If you connect to a local server, it needs to connect to the server's private IP address, not the public one.
    public static final String FMS_IP                       = "10.0.0.50";//"Fms-dev2-env.eba-wyv4zagz.us-west-1.elasticbeanstalk.com";//"fms-dev1-env.eba-h473myig.us-west-1.elasticbeanstalk.com";//get IPv4 from ipconfig command
    public static final String FMS_PORT                     = ":8080";//"";
    public static final String FMS_WEBSERVICE_PACKAGENAME   = "com.fms.FMSRestfulWS/rest";//"rest";
    //For FMSSmsMessage and FMSSmsResultReceiver
    public static final String SMS_SENT_ACTION              = "SMS_SENT";
    public static final String SMS_DELIVERED_ACTION         = "SMS_DELIVERED";
    public static final String SMS_EXTRA_NUMBER             = "number";
    public static final String SMS_EXTRA_MESSAGE            = "message";
    //Intent Extras
    public static final String EXTRA_EMAIL 		            = "EMAIL";
    public static final String EXTRA_USERPROFILE            = "USERPROFILE";
    public static final String EXTRA_CUSTOMERPROFILE        = "CUSTOMERPROFILE";
    public static final String EXTRA_CUSTOMERPHOTO          = "CUSTOMERPHOTO";
    public static final String EXTRA_ORDER_DETAIL_LIST      = "ORDERDETAILS";
    public static final String EXTRA_SELECTED_PRODUCT_ITEMS = "ORDERITEMS";
    public static final String EXTRA_ARTIST_PROFILE         = "ARTISTPROFILE";
    public static final String EXTRA_NEWPHONE               = "NEWPHONE";
    public static final String EXTRA_CONFIRMATIONCODE       = "PHONECONFIRMATIONCODE";
    public static final String EXTRA_CUSTOMERPHOTO_FILEITEM = "CUSTOMERPHOTOFILEITEM";
    public static final String EXTRA_USERCATEGORY           = "USERCATEGORY";
    public static final String EXTRA_MOBILE                 = "MOBILE";
    public static final String EXTRA_USERCK                 = "USERCK";
    public static final String EXTRA_PAYMENTMETHODTYPE      = "PAYMENTMETHODTYPE";
    public static final String EXTRA_PAYMENTMETHOD          = "PAYMENTMETHOD";
    public static final String EXTRA_PAYMENTMETHOD_TOKEN    = "PAYMENTMETHODTOKEN";
    
    public static final String EXTRA                        = "EXTRA";
    public static final String EXTRA_FROM_LOGIN             = "FROM_LOGIN";
    public static final String EXTRA_FROM_WELCOMEBACK       = "FROM_WELCOMEBACK";
    public static final String EXTRA_FROM_MAP               = "FROM_MAP";
    public static final String EXTRA_FROM_EDITACCOUNT       = "FROM_EDITACCOUNT";
    public static final String EXTRA_FROM_MENUSETTINGS      = "FROM_MENUSETTINGS";
    public static final String EXTRA_FROM_MENUPAYMENT       = "FROM_MENUPAYMENT";
    public static final String EXTRA_FROM_INITADDPAYMENTMETHOD = "FROM_MENUPAYMENT_INITADDPAYMENTMETHOD";
    public static final String EXTRA_FROM_VIEWPAYMENTMETHOD = "FROM_MENUPAYMENT_VIEWPAYMENTMETHOD";
    public static final String EXTRA_FROM_DELETEPAYMENTMETHOD = "FROM_MENUPAYMENT_DELETEPAYMENTMETHOD";
    public static final String EXTRA_FROM_ADDPAYMENTMETHOD  = "FROM_MENUPAYMENT_ADDPAYMENTMETHOD";
    public static final String EXTRA_FROM_PAYMENTMETHODLIST = "FROM_MENUPAYMENT_PAYMENTMETHODLIST";
    public static final String EXTRA_FROM_EDITPASSWORD      = "FROM_EDIT_PASSWORD";
    public static final String EXTRA_FROM_FORGETPASSWORD    = "FROM_FORGET_PASSWORD";
    public static final String EXTRA_FROM_CUST              = "FROM_CUST";
    public static final String EXTRA_FROM_REGISTER          = "FROM_REGISTER";
    public static final String EXTRA_FROM_PRODUCTMANAGER    = "FROM_PRODUCT_MANAGER";
    public static final String EXTRA_FROM_VALIDATETOKEN     = "FROM_VALIDATE_TOKEN";

    public static final String MSG_NO_REQUIRED_DATA		    = "Missing required data at the * fields";
    public static final String MSG_NO_USER_FOUND 		    = "No user found!";
    public static final String MSG_NO_RESOURCE_FOUND 	    = "Requested resource not found!";
    public static final String MSG_SERVER_ERROR 		    = "Something went wrong at server end!";
    public static final String MSG_UNEXPECTED_ERROR 	    = "Unexpected Error occcured! [Most common Error: Device might not be connected to Internet or remote server is not up and running]";
    public static final String MSG_JSON_RESPONSE_ERROR 	    = "Error Occured [Server's JSON response might be invalid]!";

    public static final String PARAM_CUST_CATEGORY_THERAPIST= "T";
    public static final String PARAM_CUST_CATEGORY_CUSTOMER = "C";
    public static final String PARAM_PAYMENT_METHOD_CC      = "credit_card";
    public static final String PARAM_PAYMENT_METHOD_PAYPAL  = "PayPal";
    public static final String PARAM_FMS_IMAGES_DIR         = "FMSImages";
    public static final int    PARAM_FMS_IMAGE_LIMIT_SIZE   = 500000;

    public static final String EMAIL_TEMPLATE_ORDER 		= "file:///android_asset/fms_email_order_template.html";
    public static final String EMAIL_TEMPLATE_ORDER_FINISH  = "file:///android_asset/fms_email_order_finish_template.html";
    public static final String EMAIL_TEMPLATE_BANKACCT_VALIDATION  = "file:///android_asset/fms_bank_account_validation.html";
    public static final String EMAIL_TEMPLATE_RESET_PASSWORD= "file:///android_asset/fms_email_reset_password_nobutton.html";
    public static final String EMAIL_TEMPLATE_RESET_PASSWORD_NOUSER= "file:///android_asset/fms_email_reset_password_nouser.html";
    public static final String EMAIL_SENDER_USERNAME 		= "roseng0201@gmail.com";
    public static final String EMAIL_SENDER_PASSWORD 		= "ruyawgkntdnxzcoh";//"rosenguyen@1180";
    public static final String EMAIL_SENDER_ADDRESS 		= "roseng0201@gmail.com";
    public static final String EMAIL_BANNER_IMAGE_NAME      = "fms_email_banner.jpg";
    public static final String EMAIL_BANNER_CID 			= "bannerimage";
    public static final String EMAIL_ARTIST_CID 			= "artistimage";

    public static final String STRIPE_CURRENCY			 	= "usd";
    public static final String STRIPE_PAYMENT_METHOD_TYPE 	= "card";
    public static final String STRIPE_TAX_CONNECT_ACCOUNT_CUSTCK 	    = "13261";
    public static final String STRIPE_INCOME_CONNECT_ACCOUNT_CUSTCK 	= "9168";

    public static final String BRAINTREE_TOKENIZATION_KEY   = "sandbox_cs23bwwr_vv42t4hp6hzqknxn";

    //Transaction and Accounting variables
    public 	static final BigDecimal FLAT_PERCENTAGE_TAX     = new BigDecimal(0.08, MathContext.DECIMAL64);//Tax
    public  static final BigDecimal FLAT_PERCENTAGE_CHARGE  = new BigDecimal(0.25, MathContext.DECIMAL64);//SERVICE_FEES that Fantastic Massage charges artist
    public  static final BigDecimal FLAT_AMOUNT_BOOKING_FEES= new BigDecimal(1, MathContext.DECIMAL64);//BOOKING_FEES that paid by the customer to cover regulatory, safety and operational costs, and the service fee, which funds payment processing, app development, and customer support
    public  static final int 		BIG_DECIMAL_SCALE       = 2;//Note: Keep this at 2, because BrainTree return a null transaction for any payment with scale > 2
    public static final int         TRANS_TYPE_ID_INVOICE   = 1;
    public static final int         TRANS_TYPE_ID_PAYMENT   = 3;
    public static final int         TRANS_TYPE_ID_REFUND    = 5;
    public static final int         ACCOUNT_CK_RECEIVABLE   = 2;
    public static final int         ACCOUNT_CK_DEPOSITED_FUNDS = 3;
    public static final int         ACCOUNT_CK_PAYABLE       = 4;
    public static final int         ACCOUNT_CK_ARTIST_PAYABLE= 5;
    public static final int         ACCOUNT_CK_TAX           = 6;
    public static final int         ACCOUNT_CK_INCOME        = 7;
    public static final int         TRANS_SPLIT_QUANTITY     = 1;
    public static final Boolean     TRANS_SPLIT_DELETED      = false;

    public static final String      TRANS_DESC               = "Invoice";
    public static final String      TRANS_DATA               = "Invoice";
    public static final String      TRANS_SPLIT0_DESC        = "Account Receivable";
    public static final String      TRANS_SPLIT1_DESC        = "Artist Payout";
    public static final String      TRANS_SPLIT2_DESC        = "Income";
    public static final String      TRANS_SPLIT3_DESC        = "Tax";
    public static final String      TRANS_MODIFY_USER        = "System";
    //END Transaction and Accounting

    public static final String      MSG_SAVE_PAYMENT_SUCCESS = "is processed successful!";
    public static final String      MSG_SAVE_PAYMENT_FAIL    = "fails";

    public static final String      MSG_ORDER_NO_CUSTOMER    = "The customer has not been registered yet, please sign up or contact Administrator!";
    public static final String      MSG_ORDER_NO_ACCOUNT     = "No User account setup.";
    public static final String      MSG_ORDER_NO_TOKEN       = "Cannot connect to the payment gateway, please contact Administrator!";
    public static final String      MSG_ORDER_CANCEL_PAYMENT = "User canceled payment!";
    public static final int         PAYMENT_REQUEST          = 0;
    public static final String      MSG_PAYMENT_INCOMPLETE   = "The order is failed, no payment is processed. Please contact administrator if you still want to order.";
    public static final String      MSG_SAVE_CARD_SUCCESS    = "Credit Card was saved successfully.";
    public static final String      MSG_SAVE_CARD_ERROR      = "Credit Card is not valid, please re-enter or contact Administrator.";
    public static final String      MSG_CARD_EXPDT_EXPLANATION= "Expiration dates appear on the front or back of a credit card in a two-digit month/year format. Credit cards expire at the end of the month written on the card.";
    public static final String      MSG_CARD_CVV_EXPLANATION = "The CVV for Visa, Mastercard and Discover credit cards is a three-digit number on the back of your card, to the right of the signature box.";
    public static final String      MSG_DELETE_CARD_SUCCESS  = "Credit Card was delete successfully.";
    public static final String      MSG_DELETE_CARD_FAIL     = "Credit Card was NOT deleted, please contact Administrator.";

    public static final int         DEFAULT_TIME_OUT_MINS    = 5;//5 mins
    public static final int         DEFAULT_TIME_FINISH_MINS = 5;//5 mins
    public static final String      DEFAULT_TERM_DT1         = "2099-12-31";
    public static final String      DEFAULT_TERM_DT2         = "12/31/2099";

    public static final String      PAYMENT_STATUS_AUTHORIZED= "AUTHORIZED";
    public static final String      PAYMENT_STATUS_SUBMITTED = "SUBMITTED_FOR_SETTLEMENT";
    public static final String      PAYMENT_STATUS_SETTLED   = "SETTLED";
    public static final String      PAYMENT_STATUS_VOIDED    = "VOIDED";
    public static final String      PAYMENT_STATUS_AUTHORIZING              = "AUTHORIZING";
    public static final String      PAYMENT_STATUS_AUTHORIZATION_EXPIRED    = "AUTHORIZATION_EXPIRED";
    public static final String      PAYMENT_STATUS_SETTLEMENT_PENDING       = "SETTLEMENT_PENDING";
    public static final String      PAYMENT_STATUS_SETTLEMENT_DECLINED      = "SETTLEMENT_DECLINED";
    public static final String      PAYMENT_STATUS_FAILED                   = "FAILED";
    public static final String      PAYMENT_STATUS_GATEWAY_REJECTED         = "GATEWAY_REJECTED";
    public static final String      PAYMENT_STATUS_PROCESSOR_DECLINED       = "PROCESSOR_DECLINED";
    public static final String      PAYMENT_STATUS_SETTLING                 = "SETTLING";
}
