package fantasticmassage.com;

import android.app.Activity;
import android.content.Intent;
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

public class EditPhoneActivity extends Activity{ //implements FMSMessageListenerInterface{

    public static final int CONFIRM_PHONECODE_REQUEST = 1;
    public static final String ERROR = "Enter a valid mobile number.";
    private EditText activity_edit_phone_edtPhone;
    private TextView activity_edit_phone_txtError;
    private ImageButton activity_edit_phone_btnBack;
    private Button activity_edit_phone_btnUpdate;
    private User mUser;
    private Customer mCustomer;
    private String mConfirmationCode = "";
    private FMSSmsManager fmsSmsManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_phone);
        mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        mCustomer = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
        displayPhone();
        goBack();
        enterNewPhone();
    }

    private void displayPhone(){

        activity_edit_phone_edtPhone = (EditText)findViewById(R.id.activity_edit_phone_edtPhone);
        activity_edit_phone_edtPhone.setText(mUser.getPhone());
    }
    private void goBack(){
        activity_edit_phone_btnBack = (ImageButton) findViewById(R.id.activity_edit_phone_btnBack);
        activity_edit_phone_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void enterNewPhone(){
        activity_edit_phone_txtError = (TextView) findViewById(R.id.activity_edit_phone_txtError);
        activity_edit_phone_btnUpdate = (Button) findViewById(R.id.activity_edit_phone_btnUpdate);
        activity_edit_phone_btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newPhone = activity_edit_phone_edtPhone.getText().toString().trim();
                if(Utility.isPhoneNumberValid(newPhone)){
                    if (!newPhone.equals(mUser.getPhone())) {
                        //Generate and send a code to the current phone
                        mConfirmationCode = Utility.random4Digits();
                        sendSMS(newPhone, mConfirmationCode);
                        //Update mConfirmationCode
                        //mConfirmationCode = generatedCode;
                        //Start the confirmCodeActivity
                        startPhoneCodeConfirmationActivity(mUser, newPhone, mConfirmationCode);
                    }
                } else {
                    activity_edit_phone_txtError.setText(ERROR);
                }
            }
        });
    }
    protected void sendSMS(String phoneNo, String text) {
        RuntimePermissionUtils.requestSendSmsPermission(EditPhoneActivity.this);
        if(this.checkCallingOrSelfPermission("android.permission.SEND_SMS")== PackageManager.PERMISSION_GRANTED) {
            List<String> numberList = new ArrayList<>();
            numberList.add(phoneNo);
            //numberList.add("5556");
            List<String> messageList = new ArrayList<>();
            messageList.add(text);
            fmsSmsManager = FMSSmsManager.newInstance(this, numberList, messageList);
            fmsSmsManager.sendNextMessage();
        }
    }
    private void startPhoneCodeConfirmationActivity(User user, String phone, String code){
        Intent phoneCodeConfirmationIntent = new Intent(this, EditPhoneConfirmationActivity.class);
        phoneCodeConfirmationIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        phoneCodeConfirmationIntent.putExtra(Params.EXTRA_NEWPHONE, phone);
        phoneCodeConfirmationIntent.putExtra(Params.EXTRA_CONFIRMATIONCODE, code);
        startActivityForResult(phoneCodeConfirmationIntent,CONFIRM_PHONECODE_REQUEST);
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CONFIRM_PHONECODE_REQUEST && resultCode == RESULT_OK && data != null) {
            //Get mUser from EditPhoneConfirmationActivity
            mUser = (User) data.getSerializableExtra(Params.EXTRA_USERPROFILE);
            //Send mUser back to EditAccountActivity
            Intent returnIntent = new Intent();
            returnIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
            setResult(Activity.RESULT_OK, returnIntent);
            finish();
        }
    }

}

