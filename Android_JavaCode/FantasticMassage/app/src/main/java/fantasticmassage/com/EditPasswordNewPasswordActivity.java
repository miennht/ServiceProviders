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
import android.widget.Toast;

import java.io.Serializable;
import java.util.ArrayList;

import DAO.User;
import utility.Params;

public class EditPasswordNewPasswordActivity extends Activity implements UpdatePasswordAsyncResponseInterface,
                                                                            DeleteTokenAsyncResponseInterface {
    public static final String ERROR = "Password is invalid.";
    public static final String FORGET_PASSWORD_FINISH = "Your password has been updated successfully.";
    private EditText activity_edit_passwordnew_edtNewPassword;
    private TextView activity_edit_passwordnew_txtError;
    private ImageButton activity_edit_passwordnew_btnBack;
    private Button activity_edit_passwordnew_btnUpdate;
    private ProgressDialog update_prgDialog;
    private User mUser;
    private String mTagFromPrevActivity;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_password_new_password);
        update_prgDialog = new ProgressDialog(this);
        update_prgDialog.setMessage("Updating...");
        update_prgDialog.setCancelable(false);
        //Obtain data from previous screen
        getUserProfileFromPreviousActivity();
        goBack();
        updatePassword();
    }
    private void getUserProfileFromPreviousActivity() {
        Bundle bundle = getIntent().getExtras();
        mTagFromPrevActivity = bundle.getString(Params.EXTRA);;
        if (Utility.isNotNull(mTagFromPrevActivity) && mTagFromPrevActivity.equals(Params.EXTRA_FROM_EDITPASSWORD)) {
            mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        }
        else if (mTagFromPrevActivity.equals(Params.EXTRA_FROM_VALIDATETOKEN)) {
            mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        }
    }
    private void goBack(){
        activity_edit_passwordnew_btnBack = (ImageButton) findViewById(R.id.activity_edit_passwordnew_btnBack);
        activity_edit_passwordnew_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void updatePassword(){
        activity_edit_passwordnew_edtNewPassword = (EditText) findViewById(R.id.activity_edit_passwordnew_edtNewPassword);
        activity_edit_passwordnew_txtError = (TextView) findViewById(R.id.activity_edit_passwordnew_txtError);
        activity_edit_passwordnew_btnUpdate = (Button) findViewById(R.id.activity_edit_passwordnew_btnUpdate);
        activity_edit_passwordnew_btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String enteredPassword = activity_edit_passwordnew_edtNewPassword.getText().toString();
                if(Utility.isPasswordValid(enteredPassword)){
                    System.out.println ("Password is valid");
                        mUser.setPassword(enteredPassword);
                        updatePassword(mUser);
                } else {
                    activity_edit_passwordnew_txtError.setText(ERROR);
                }
            }
        });
    }

    private void updatePassword(User user){
        UpdatePasswordAsync updatePasswordAsync = new UpdatePasswordAsync(EditPasswordNewPasswordActivity.this);
        updatePasswordAsync.execute(user);
        updatePasswordAsync.delegate = this;
    }

    //Note: Since we used mUser to update to DB, the webservice returns the updatedId which should equal to the mUser id,
    //Therefore, the updatedId doesn't have a real usage in the processUpdateUserFinish below
    @Override
    public void processUpdatePasswordFinish(ArrayList<Integer> updatedUserIds){
        update_prgDialog.hide();
        //If EditPassword was initialized from the Profile >> Edit password feature
        if (mTagFromPrevActivity.equals(Params.EXTRA_FROM_EDITPASSWORD)) {
            Intent returnIntent = new Intent();
            returnIntent.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
            setResult(Activity.RESULT_OK, returnIntent);
            finish();
        }
        //If EditPassword was initialized from the Forget Password feature
        else if (mTagFromPrevActivity.equals(Params.EXTRA_FROM_VALIDATETOKEN)){
            //Delete the token for the current user
            deleteTokens(mUser.getUserId());
        }
    }

    private void deleteTokens(String userId){
        DeleteTokenAsync deleteTokenAsync = new DeleteTokenAsync(EditPasswordNewPasswordActivity.this);
        deleteTokenAsync.delegate = this;
        deleteTokenAsync.execute(userId);
    }
    @Override
    public void processDeleteTokenFinish(String result){
        //finishAffinity(); //NOT going back to login screen.
        Toast.makeText(EditPasswordNewPasswordActivity.this, FORGET_PASSWORD_FINISH, Toast.LENGTH_LONG).show();
        goToLogin();
    }
    private void goToLogin(){
        Intent loginIntent = new Intent(EditPasswordNewPasswordActivity.this, LoginActivity.class);
        loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(loginIntent);
    }
}
