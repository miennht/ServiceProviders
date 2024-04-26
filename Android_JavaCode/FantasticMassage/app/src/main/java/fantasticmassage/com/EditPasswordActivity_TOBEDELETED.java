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
import java.util.concurrent.ExecutionException;

import DAO.Customer;
import DAO.User;
import utility.Params;

public class EditPasswordActivity_TOBEDELETED extends Activity{

    public static final String ERROR = "The password you've entered is not correct.";
    public static final int ENTER_PASSWORD_REQUEST = 1;
    private ProgressDialog update_prgDialog;
    private EditText activity_edit_password_edtPassword;
    private TextView activity_edit_password_txtError;
    private ImageButton activity_edit_password_btnBack;
    private Button activity_edit_password_btnVerify;
    private User mUser;
    private String mEmail;
    private Customer mCustomer;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_password);
        update_prgDialog = new ProgressDialog(this);
        update_prgDialog.setMessage("Updating...");
        update_prgDialog.setCancelable(false);
        mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        mEmail = mUser.getUserId();
        mCustomer = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
        displayPassword();
        goBack();
        validatePassword();
    }
    private void displayPassword(){
        activity_edit_password_edtPassword = (EditText)findViewById(R.id.activity_edit_password_edtPassword);
        activity_edit_password_edtPassword.setText("");
    }
    private void goBack(){
        activity_edit_password_btnBack = (ImageButton) findViewById(R.id.activity_edit_password_btnBack);
        activity_edit_password_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void validatePassword(){
        activity_edit_password_txtError = (TextView) findViewById(R.id.activity_edit_password_txtError);
        activity_edit_password_btnVerify = (Button) findViewById(R.id.activity_edit_password_btnVerify);
        activity_edit_password_btnVerify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newPassword = activity_edit_password_edtPassword.getText().toString().trim();
                if(Utility.isNotNull(newPassword)&& isPasswordValid(mUser.getUserId(),newPassword)) {
                    enterNewPassword();
                } else {
                    activity_edit_password_txtError.setText(ERROR);
                }
            }
        });
    }
    private Boolean isPasswordValid(String username, String password){
        ValidatePasswordAsync_TOBEDELETED validatePasswordAsync = new ValidatePasswordAsync_TOBEDELETED(this);
        //validatePasswordAsync.delegate = this;
        boolean isPasswordValid = false;
        try {
            isPasswordValid = validatePasswordAsync.execute(username, password).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return isPasswordValid;
    }
    private void enterNewPassword(){
        Intent newPasswordIntent = new Intent(this, EditPasswordNewPasswordActivity.class);
        if (mUser!=null) {
            newPasswordIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        }
        newPasswordIntent.putExtra(Params.EXTRA, Params.EXTRA_FROM_EDITPASSWORD);
        startActivityForResult(newPasswordIntent, ENTER_PASSWORD_REQUEST);
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data){
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ENTER_PASSWORD_REQUEST && resultCode == RESULT_OK && data != null) {
            //Get mUser from EditPasswordNewPasswordActivity
            mUser = (User) data.getSerializableExtra(Params.EXTRA_USERPROFILE);
            //Send mUser back to EditAccountActivity
            Intent returnIntent = new Intent();
            returnIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
            setResult(Activity.RESULT_OK, returnIntent);
            //activity_edit_password_edtPassword.setText(mUser.getPassword().toString());
            finish();
        }
    }
}
