package fantasticmassage.com;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;

import java.io.Serializable;
import java.util.ArrayList;

import DAO.Customer;
import DAO.User;
import utility.Params;

public class EditFirstName extends Activity implements UpdateCustomerAsyncResponseInterface{
    private EditText activity_edit_firstname_edtFirstName;
    private ImageButton activity_edit_firstname_btnBack;
    private Button activity_edit_firstname_btnUpdate;
    private ProgressDialog update_prgDialog;
    private User mUser;
    private Customer mCustomer;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_first_name);
        update_prgDialog = new ProgressDialog(this);
        update_prgDialog.setMessage("Updating...");
        update_prgDialog.setCancelable(false);
        mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        mCustomer = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
        displayFirstName();
        goBack();
        updateFirstName();
    }
    private void displayFirstName(){

        activity_edit_firstname_edtFirstName = (EditText)findViewById(R.id.activity_edit_firstname_edtFirstName);
        activity_edit_firstname_edtFirstName.setText(mCustomer.getFirstName());
    }
    private void goBack(){
        activity_edit_firstname_btnBack = (ImageButton) findViewById(R.id.activity_edit_firstname_btnBack);
        activity_edit_firstname_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void updateFirstName(){
        activity_edit_firstname_btnUpdate = (Button) findViewById(R.id.activity_edit_firstname_btnUpdate);
        activity_edit_firstname_btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateFirstNameWS(mCustomer);
            }
        });
    }
    private void updateFirstNameWS(Customer customer){
        String newFirstName = activity_edit_firstname_edtFirstName.getText().toString().trim();
        if (newFirstName!=customer.getFirstName()){
            update_prgDialog.show();
            customer.setFirstName(newFirstName);
            //Save the newFirstName to global mCustomer
            mCustomer.setFirstName(newFirstName);
            UpdateCustomerAsync updateCustomerAsync = new UpdateCustomerAsync(EditFirstName.this);
            updateCustomerAsync.delegate = this;
            updateCustomerAsync.execute(customer);

        }
    }
    @Override
    public void processUpdateCustomerFinish(ArrayList<Integer> updatedCustomerIds){
        //update_prgDialog.hide();
        update_prgDialog.dismiss();//Dismiss the dialog before closing the activity. Otherwise it would cause window leaking.
        Intent returnIntent = new Intent();
        returnIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        setResult(Activity.RESULT_OK, returnIntent);
        finish();
    }
}
