package fantasticmassage.com;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import DAO.Customer;
import DAO.User;
import utility.Params;
import utility.RuntimePermissionUtils;

public class EditPhoneConfirmationActivity extends Activity implements UpdateUserAsyncResponseInterface,
        FMSMessageListenerInterface{
    public static final String ERROR = "The code you entered isn't correct, try again.";
    private EditText    activity_edit_phoneconfirmation_edtConfirmCode;
    private TextView    activity_edit_phoneconfirmation_txtError;
    private ImageButton activity_edit_phoneconfirmation_btnBack;
    private Button      activity_edit_phoneconfirmation_btnConfirm,
                        activity_edit_phoneconfirmation_btnResend;
    private ProgressDialog  update_prgDialog;
    private User            mUser;
    private Customer        mCustomer;
    private String          mNewPhoneNo;
    private String          mConfirmationCode;
    //For SMSMessage
    private FMSSmsManager 		 fmsSmsManager;
    private IntentFilter         mIntentFilter;
    private FMSSmsResultReceiver mFMSSmsResultReceiver;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_phone_confirmation);
        update_prgDialog = new ProgressDialog(this);
        update_prgDialog.setMessage("Updating...");
        update_prgDialog.setCancelable(false);
        //Obtain data from previous screen
        mUser               = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        mCustomer           = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
        mNewPhoneNo         = getIntent().getStringExtra(Params.EXTRA_NEWPHONE);
        mConfirmationCode   = getIntent().getStringExtra(Params.EXTRA_CONFIRMATIONCODE);
        goBack();
        confirmConfirmationCode(mNewPhoneNo);
        resendConfirmationCode(mNewPhoneNo);
    }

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

    private void goBack(){
        activity_edit_phoneconfirmation_btnBack = (ImageButton) findViewById(R.id.activity_edit_phoneconfirmation_btnBack);
        activity_edit_phoneconfirmation_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void confirmConfirmationCode(String phoneNo){
        activity_edit_phoneconfirmation_edtConfirmCode  = (EditText) findViewById(R.id.activity_edit_phoneconfirmation_edtConfirmCode);
        activity_edit_phoneconfirmation_txtError        = (TextView) findViewById(R.id.activity_edit_phoneconfirmation_txtError);
        activity_edit_phoneconfirmation_btnConfirm      = (Button) findViewById(R.id.activity_edit_phoneconfirmation_btnConfirm);
        activity_edit_phoneconfirmation_btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String enteredCode = activity_edit_phoneconfirmation_edtConfirmCode.getText().toString();
                System.out.println("mUser.getPhone(): " + mUser.getPhone() + " phoneNo " + phoneNo + ", mConfirmationCode: " + mConfirmationCode + ", enteredCode: " + enteredCode);
                if(enteredCode.equals(mConfirmationCode)){
                    mUser.setPhone(phoneNo);
                    updatePhoneWS(mUser);
                } else {
                    activity_edit_phoneconfirmation_txtError.setText(ERROR);
                }
            }
        });
    }
    private void updatePhoneWS(User user){
        UpdateUserAsync updateUserAsync = new UpdateUserAsync(EditPhoneConfirmationActivity.this);
        updateUserAsync.delegate = this;
        //4/24/2022, ERROR: When updating user, system updates the user's password along with the phone number, NEED TO FIX
        //4/30/2022 FIXED
        updateUserAsync.execute(user);
    }
    //Note: The webservice returned the updatedId which
    // isn't taken into account in the processUpdateCustomerFinish below
    @Override
    public void processUpdateUserFinish(ArrayList<Integer> updatedUserIds){
        update_prgDialog.hide();
        Intent returnIntent = new Intent();
        returnIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        setResult(Activity.RESULT_OK, returnIntent);
        finish();
    }
    private void resendConfirmationCode(String phoneNo){
        activity_edit_phoneconfirmation_btnResend = (Button) findViewById(R.id.activity_edit_phoneconfirmation_btnResend);
        activity_edit_phoneconfirmation_btnResend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mConfirmationCode = Utility.random4Digits();
                sendSMS(phoneNo, mConfirmationCode);
            }
        });
    }
    protected void sendSMS(String phoneNo, String text) {
        RuntimePermissionUtils.requestSendSmsPermission(EditPhoneConfirmationActivity.this);
        if(this.checkCallingOrSelfPermission("android.permission.SEND_SMS")== PackageManager.PERMISSION_GRANTED) {
            List<String> numberList = new ArrayList<>();
            numberList.add(phoneNo);
            List<String> messageList = new ArrayList<>();
            messageList.add(text);
            fmsSmsManager = FMSSmsManager.newInstance(EditPhoneConfirmationActivity.this, numberList, messageList);
            fmsSmsManager.sendNextMessage();
        }
    }

    @Override
    public void messageReceived(String message) {
        unregisterReceiver(mFMSSmsResultReceiver);
    }

}

