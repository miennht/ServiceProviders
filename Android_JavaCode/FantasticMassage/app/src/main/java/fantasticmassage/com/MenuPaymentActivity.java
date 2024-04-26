package fantasticmassage.com;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import DAO.BrainTree_PaymentMethod;
import DAO.User;
import androidx.activity.result.ActivityResult;
import androidx.appcompat.app.AppCompatActivity;

import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import DAO.Customer;
import utility.ActivityResultUtils;
import utility.Params;
public class MenuPaymentActivity extends AppCompatActivity {
    private static ImageButton  menu_payment_btnBack;
    private static Button       menu_payment_btnAddPaymentMethod;
    private static User                mUser;
    private static Customer            mCustomer;
    private ArrayList<BrainTree_PaymentMethod>   mPaymentMethodList;
    private MenuPaymentActivity_PaymentMethod_ListAdapter mAdapter;

    protected final ActivityResultUtils<Intent, ActivityResult> mActivityLauncher = ActivityResultUtils.registerActivityForResult(this);
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_payment);
        //Obtain the data from the previous screen
        Bundle bundle   = getIntent().getExtras();
        String strData  = bundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_MAP)) {
            mUser       = (User) getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
            mCustomer   = (Customer) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPROFILE);
        }

        menu_payment_btnBack = (ImageButton) findViewById(R.id.menu_payment_btnBack);
        menu_payment_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        menu_payment_btnAddPaymentMethod = (Button) findViewById(R.id.menu_payment_btnAddPaymentMethod);
        menu_payment_btnAddPaymentMethod.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                displayAddPaymentMethod();
            }
        });
        mPaymentMethodList = getPaymentMethodList(mCustomer.getCustomerCk());
        ListView listView = (ListView)findViewById(R.id.menu_payment_lstPaymentMethod);
        listView.setVisibility(View.VISIBLE);
        mAdapter = new MenuPaymentActivity_PaymentMethod_ListAdapter(getApplicationContext(), mUser, mCustomer, mPaymentMethodList, mActivityLauncher);
        listView.setAdapter(mAdapter);

    }
    private ArrayList<BrainTree_PaymentMethod> getPaymentMethodList(int customerCk){
        ArrayList<BrainTree_PaymentMethod> paymentMethodList = new ArrayList<>();
        BrainTree_GetPaymentMethodAsync brainTree_getPaymentMethodAsync = new BrainTree_GetPaymentMethodAsync(this, customerCk);
        try {
            paymentMethodList = brainTree_getPaymentMethodAsync.execute().get();
        } catch (ExecutionException|InterruptedException e) {
            e.printStackTrace();
        }
        return paymentMethodList;
    }
    private void displayAddPaymentMethod(){
        Intent addPaymentMethod 	= new Intent(MenuPaymentActivity.this, MenuPaymentActivity_AddPaymentMethod.class);
        Bundle bundle = new Bundle();
        addPaymentMethod.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        addPaymentMethod.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        bundle.putString(Params.EXTRA,Params.EXTRA_FROM_MENUPAYMENT);
        addPaymentMethod.putExtras(bundle);
        //startActivity(addPaymentMethod);
        mActivityLauncher.launch(addPaymentMethod, result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                // There are no request codes
                Intent data = result.getData();
                String strData  = data.getStringExtra(Params.EXTRA);
                BrainTree_PaymentMethod paymentMethod = (BrainTree_PaymentMethod) data.getSerializableExtra(Params.EXTRA_PAYMENTMETHOD);
                System.out.println("Inside displayAddPaymentMethod, paymentMethod: " + paymentMethod);
                //If user comes back from _AddPaymentMethod and the paymentMethod is not null, add the payment method to the adapter
                if (strData.equals(Params.EXTRA_FROM_INITADDPAYMENTMETHOD) && paymentMethod!=null) {
                    System.out.println("Inside startAddPaymentMethod, user add the payment method");
                    mAdapter.add(paymentMethod);
                }
            }
        });
    }

}
