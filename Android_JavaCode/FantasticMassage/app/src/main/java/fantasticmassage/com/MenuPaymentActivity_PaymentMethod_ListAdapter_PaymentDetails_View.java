package fantasticmassage.com;

import DAO.BrainTree_PaymentMethod;
import DAO.Customer;
import DAO.User;
import androidx.appcompat.app.AppCompatActivity;
import utility.Params;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.concurrent.ExecutionException;

public class MenuPaymentActivity_PaymentMethod_ListAdapter_PaymentDetails_View extends AppCompatActivity {
    private static final String mPaymentMethodType = Params.PARAM_PAYMENT_METHOD_CC;
    private static User mUser = null;
    private static Customer mCustomer = null;
    private static BrainTree_PaymentMethod mBrainTreePaymentMethod = null;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_payment_payment_details_view);
        obtainAndInitializeData();
        goBack();
        deleteItem();
        editItem();
    }
    private void obtainAndInitializeData(){
        //Obtain the data from the previous screen
        Bundle bundle   = getIntent().getExtras();
        String strData  = bundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_PAYMENTMETHODLIST)) {
            mUser       = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
            mCustomer   = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
            mBrainTreePaymentMethod = (BrainTree_PaymentMethod) getIntent().getSerializableExtra(Params.EXTRA_PAYMENTMETHOD);
        }
        final TextView txtCardNo        = (TextView) findViewById(R.id.menu_payment_payment_details_view_txtCardNo);
        final TextView txtCardStatus    = (TextView) findViewById(R.id.menu_payment_payment_details_view_txtCardStatus);
        final TextView txtExpiredDt     = (TextView) findViewById(R.id.menu_payment_payment_details_view_edtExpDt);
        if(mBrainTreePaymentMethod!=null){
            txtCardNo.setText(txtCardNo.getText()+ String.valueOf(mBrainTreePaymentMethod.getBraintreeCreditCard().getCardLast4Digit()));
            if (mBrainTreePaymentMethod.getBraintreeCreditCard().getCardIsExpired()) {
                txtCardStatus.setText("Card expired");
            }
            String expMonth = mBrainTreePaymentMethod.getBraintreeCreditCard().getCardExpirationMonth();
            String expYear	= mBrainTreePaymentMethod.getBraintreeCreditCard().getCardExpirationYear();
            String expDt = mBrainTreePaymentMethod.getBraintreeCreditCard().getCardExpirationMonth() + mBrainTreePaymentMethod.getBraintreeCreditCard().getCardExpirationYear();
            txtExpiredDt.setText(expMonth + "/" + expYear.substring(expYear.length()-2));
        }
    }
    private void goBack(){
        final ImageButton menu_payment_payment_details_view_btnBack = (ImageButton) findViewById(R.id.menu_payment_payment_details_view_btnBack);
        menu_payment_payment_details_view_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void deleteItem(){
        final LinearLayout lytDeletePaymentMethod = (LinearLayout) findViewById(R.id.menu_payment_payment_details_view_lytDelete);
        lytDeletePaymentMethod.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String deleteResult = null;
                String resultString = null;
                JSONObject jsonParams = new JSONObject();
                if(mUser!=null && mCustomer!=null && mBrainTreePaymentMethod!=null){
                    try {
                        jsonParams.put("userId", mUser.getUserId());
                        jsonParams.put("customerCk", mCustomer.getCustomerCk());
                        jsonParams.put("paymentMethod", mBrainTreePaymentMethod.fromJavaToJson());
                        BrainTree_DeletePaymentMethodAsync deletePaymentMethodAsyncAsync = new BrainTree_DeletePaymentMethodAsync(MenuPaymentActivity_PaymentMethod_ListAdapter_PaymentDetails_View.this);
                        deleteResult = deletePaymentMethodAsyncAsync.execute(jsonParams.toString()).get();
                        JSONObject jsonObject = new JSONObject(deleteResult);

                        if (jsonObject.getBoolean("status")){
                            resultString = Params.MSG_DELETE_CARD_SUCCESS;
                            Intent returnIntent = new Intent();
                            returnIntent.putExtra(Params.EXTRA_PAYMENTMETHOD, mBrainTreePaymentMethod);
                            returnIntent.putExtra(Params.EXTRA, Params.EXTRA_FROM_DELETEPAYMENTMETHOD);
                            setResult(Activity.RESULT_OK, returnIntent);
                        } else {
                            resultString = Params.MSG_DELETE_CARD_FAIL;
                        }
                    } catch (JSONException|InterruptedException|ExecutionException e) {
                        resultString = Params.MSG_JSON_RESPONSE_ERROR;
                        e.printStackTrace();
                    }
                }

                Toast.makeText(MenuPaymentActivity_PaymentMethod_ListAdapter_PaymentDetails_View.this, resultString, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }
    private void editItem(){
        final LinearLayout lytEditItem = (LinearLayout) findViewById(R.id.menu_payment_payment_details_view_lytEdit);
        // Cache row position inside the button using `setTag`
        //lytDeletePaymentMethod.setTag(position);
        lytEditItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //int position = (Integer) v.getTag();
                Intent paymentDetailsIntent = new Intent(MenuPaymentActivity_PaymentMethod_ListAdapter_PaymentDetails_View.this, MenuPaymentActivity_AddPaymentMethod_PaymentDetails_Add.class);
                paymentDetailsIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
                paymentDetailsIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
                paymentDetailsIntent.putExtra(Params.EXTRA_PAYMENTMETHODTYPE, mPaymentMethodType);
                paymentDetailsIntent.putExtra(Params.EXTRA_PAYMENTMETHOD, (Serializable)mBrainTreePaymentMethod);
                paymentDetailsIntent.putExtra(Params.EXTRA, Params.EXTRA_FROM_VIEWPAYMENTMETHOD);
                startActivity(paymentDetailsIntent);
            }
        });
    }
}