package fantasticmassage.com;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.RadioButton;

import utility.Params;

public class RegisterInitActivity extends Activity {
    ImageButton register_init_btnBack,
                register_init_btnNext;
    RadioButton register_init_rdoTherapist,
                register_init_rdoCustomer;

    String      custCat="";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_init);
        setRegistrationCategory();
        goBack();
        goNext();
    }
    private void setRegistrationCategory(){
        register_init_rdoTherapist  = (RadioButton) findViewById(R.id.register_init_rdoTherapist);
        register_init_rdoCustomer   = (RadioButton) findViewById(R.id.register_init_rdoCustomer);
        register_init_rdoTherapist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                custCat = Params.PARAM_CUST_CATEGORY_THERAPIST;
            }
        });

        register_init_rdoCustomer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                custCat = Params.PARAM_CUST_CATEGORY_CUSTOMER;
            }
        });
    }
    private void goBack(){
        register_init_btnBack = (ImageButton)findViewById(R.id.register_init_btnBack);
        register_init_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private void goNext(){
        register_init_btnNext = (ImageButton)findViewById(R.id.register_init_btnNext);
        register_init_btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent registerIntent   = new Intent(RegisterInitActivity.this,RegisterActivity.class);
                Bundle bundle           = new Bundle();
                bundle.putString(Params.EXTRA_USERCATEGORY,custCat);
                registerIntent.putExtras(bundle);
                startActivity(registerIntent);
            }
        });
    }
}
