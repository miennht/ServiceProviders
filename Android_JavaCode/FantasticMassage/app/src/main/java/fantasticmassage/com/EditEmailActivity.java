package fantasticmassage.com;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import java.io.Serializable;
import java.util.ArrayList;

import DAO.Customer;
import DAO.User;
import utility.Params;

public class EditEmailActivity extends Activity implements UpdateUserAsyncResponseInterface{
    public static final String ERROR = "Enter a valid email address.";
    private ProgressDialog update_prgDialog;
    private EditText activity_edit_email_edtEmail;
    private TextView activity_edit_email_txtError;
    private ImageButton activity_edit_email_btnBack;
    private Button activity_edit_email_btnUpdate;
    private User mUser;
    private Customer mCustomer;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_email);
        update_prgDialog = new ProgressDialog(this);
        update_prgDialog.setMessage("Updating...");
        update_prgDialog.setCancelable(false);
        mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        mCustomer = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
        displayEmail();
        goBack();
        updateEmail();
    }
    private void displayEmail(){

        activity_edit_email_edtEmail = (EditText)findViewById(R.id.activity_edit_emai_edtEmail);
        activity_edit_email_edtEmail.setText(mUser.getUserId().toString());
    }
    private void goBack(){
        activity_edit_email_btnBack = (ImageButton) findViewById(R.id.activity_edit_email_btnBack);
        activity_edit_email_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void updateEmail(){
        activity_edit_email_txtError = (TextView) findViewById(R.id.activity_edit_email_txtError);
        activity_edit_email_btnUpdate = (Button) findViewById(R.id.activity_edit_email_btnUpdate);
        activity_edit_email_btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newEmail = activity_edit_email_edtEmail.getText().toString().trim();
                if(Utility.isEmailValid(newEmail)) {
                    updateEmailWS();
                } else {
                    activity_edit_email_txtError.setText(ERROR);
                }
            }
        });
    }
    //Mien note 09/21/2017: Since Email/UserId is primary key in thr USUS table, update Email/UserId need to process more carefully
    private void updateEmailWS(){
        String newEmail = activity_edit_email_edtEmail.getText().toString().trim();
        if (newEmail!=mUser.getUserId()){
            update_prgDialog.show();
            mUser.setUserId(newEmail);
            System.out.println("mUser.getUserId(): " + mUser.getUserId());
            UpdateUserAsync updateUserAsync = new UpdateUserAsync(EditEmailActivity.this);
            updateUserAsync.delegate = this;
            updateUserAsync.execute(mUser);

        }
    }
    @Override
    public void processUpdateUserFinish(ArrayList<Integer> updatedCustomerIds){
        update_prgDialog.hide();
        Intent returnIntent = new Intent();
        returnIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        setResult(Activity.RESULT_OK, returnIntent);
        finish();
    }

}

