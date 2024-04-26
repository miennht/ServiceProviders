package fantasticmassage.com;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import java.io.Serializable;

import DAO.BrainTree_PaymentMethod;
import DAO.Customer;
import DAO.User;
import androidx.activity.result.ActivityResult;
import androidx.appcompat.app.AppCompatActivity;
import utility.ActivityResultUtils;
import utility.Params;

public class MenuPaymentActivity_AddPaymentMethod extends AppCompatActivity {
    private static ImageButton  menu_payment_add_payment_method_btnBack;
    private static LinearLayout menu_payment_add_payment_method_lytCreditCard;
    private static LinearLayout menu_payment_add_payment_method_lytPayPal;
    private static String       mPaymentMethodType;
    private static User         mUser;
    private static Customer     mCustomer;
    private static BrainTree_PaymentMethod mPaymentMethod;
    protected ActivityResultUtils<Intent, ActivityResult> mActivityLauncher = ActivityResultUtils.registerActivityForResult(this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_payment_add_payment_method);
        //Obtain the data from the previous screen
        Bundle bundle   = getIntent().getExtras();
        String strData  = bundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_MENUPAYMENT)) {
            mUser       = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
            mCustomer   = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            mPaymentMethod = null; //To clear the mPaymentMethod that was created in the previous flow
        }
        System.out.println("Inside MenuPaymentActivity_AddPaymentMethod, onCreate(), mPaymentMethod: " + mPaymentMethod);
        menu_payment_add_payment_method_btnBack = (ImageButton) findViewById(R.id.menu_payment_add_payment_method_btnBack);
        menu_payment_add_payment_method_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Send Payment Method (if any) back to the parents activity.
                //If the users does NOT create a new payment method then the mPaymentMethod will be null
                Intent returnIntent = new Intent();
                returnIntent.putExtra(Params.EXTRA_PAYMENTMETHOD, (Serializable) mPaymentMethod);
                returnIntent.putExtra(Params.EXTRA, Params.EXTRA_FROM_INITADDPAYMENTMETHOD);
                setResult(Activity.RESULT_OK, returnIntent);
                //Close the current activity
                finish();
            }
        });
        menu_payment_add_payment_method_lytCreditCard = (LinearLayout) findViewById(R.id.menu_payment_add_payment_method_lytCreditCard);
        menu_payment_add_payment_method_lytCreditCard.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mPaymentMethodType = Params.PARAM_PAYMENT_METHOD_CC;
                displayPaymentDetailsAdd(mUser, mCustomer, mPaymentMethodType);
            }
        });
        menu_payment_add_payment_method_lytPayPal = (LinearLayout) findViewById(R.id.menu_payment_add_payment_method_lytPayPal);
        menu_payment_add_payment_method_lytPayPal.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                mPaymentMethodType = Params.PARAM_PAYMENT_METHOD_PAYPAL;
                displayPaymentDetailsAdd_PayPal(mUser, mCustomer, mPaymentMethodType);
            }
        });
    }
    private void displayPaymentDetailsAdd(User mUser, Customer mCustomer, String paymentMethodType){
        Intent paymentDetailsAdd = new Intent(this, MenuPaymentActivity_AddPaymentMethod_PaymentDetails_Add.class);
        paymentDetailsAdd.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        paymentDetailsAdd.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        paymentDetailsAdd.putExtra(Params.EXTRA_PAYMENTMETHODTYPE, paymentMethodType);
        paymentDetailsAdd.putExtra(Params.EXTRA, Params.EXTRA_FROM_INITADDPAYMENTMETHOD);
        //startActivity(paymentDetailsAdd);
        mActivityLauncher.launch(paymentDetailsAdd, result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                // There are no request codes
                Intent data = result.getData();
                String strData  = data.getStringExtra(Params.EXTRA);
                if (strData.equals(Params.EXTRA_FROM_ADDPAYMENTMETHOD)) {
                    System.out.println("User saves the payment method successfully");
                    mPaymentMethod = (BrainTree_PaymentMethod) data.getSerializableExtra(Params.EXTRA_PAYMENTMETHOD);
                }
            }
        });
    }
    private void displayPaymentDetailsAdd_PayPal (User mUser, Customer mCustomer, String paymentMethodType){

    }
}