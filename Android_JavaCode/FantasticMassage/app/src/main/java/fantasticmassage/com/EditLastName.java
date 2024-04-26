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

public class EditLastName extends Activity implements UpdateCustomerAsyncResponseInterface{
    private EditText activity_edit_lastname_edtLastName;
    private ImageButton activity_edit_lastname_btnBack;
    private Button activity_edit_lastname_btnUpdate;
    private ProgressDialog update_prgDialog;
    private User mUser;
    private Customer mCustomer;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_last_name);
        update_prgDialog = new ProgressDialog(this);
        update_prgDialog.setMessage("Updating...");
        update_prgDialog.setCancelable(false);
        mUser = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        mCustomer = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
        displayLastName();
        goBack();
        updateLastName();
    }
    private void displayLastName(){

        activity_edit_lastname_edtLastName = (EditText)findViewById(R.id.activity_edit_lastname_edtLastName);
        activity_edit_lastname_edtLastName.setText(mCustomer.getLastName());
    }
    private void goBack(){
        activity_edit_lastname_btnBack = (ImageButton) findViewById(R.id.activity_edit_lastname_btnBack);
        activity_edit_lastname_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void updateLastName(){
        activity_edit_lastname_btnUpdate = (Button) findViewById(R.id.activity_edit_lastname_btnUpdate);
        activity_edit_lastname_btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateLastNameWS(mCustomer);
            }
        });
    }
    private void updateLastNameWS(Customer customer){
        String newLastName = activity_edit_lastname_edtLastName.getText().toString().trim();
        if (newLastName!=customer.getLastName()){
            update_prgDialog.show();
            customer.setLastName(newLastName);
            //Save the newFirstName to global mCustomer
            mCustomer.setLastName(newLastName);
            UpdateCustomerAsync updateCustomerAsync = new UpdateCustomerAsync(EditLastName.this);
            updateCustomerAsync.delegate = this;
            updateCustomerAsync.execute(customer);

        }
    }
    @Override
    public void processUpdateCustomerFinish(ArrayList<Integer> updatedCustomerIds){
        update_prgDialog.dismiss();
        Intent returnIntent = new Intent();
        returnIntent.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        setResult(Activity.RESULT_OK, returnIntent);
        finish();
    }
}

