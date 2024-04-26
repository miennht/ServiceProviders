package fantasticmassage.com;

import android.os.Bundle;
import android.view.MenuItem;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import DAO.SharedViewModel;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class RegisterCustomerActivity_Customer extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;
    private Bundle bundle;
    private SharedViewModel viewModel;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_customer);
        bundle 	= getIntent().getExtras();
        bottomNavigationView = findViewById(R.id.bottomNavigationView_customer);
        bottomNavigationView.setOnNavigationItemSelectedListener(navigationItemSelectedListener);
        openFragment(RegisterCustomer_ProfileFragment.newInstance(RegisterCustomerActivity_Customer.this, bundle));
    }
    private void openFragment(Fragment fragment){
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.register_cust_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }
    private BottomNavigationView.OnNavigationItemSelectedListener navigationItemSelectedListener = new BottomNavigationView.OnNavigationItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
            switch (menuItem.getItemId()) {
                case R.id.bottom_nav_mnuProfile_customer:
                    openFragment(RegisterCustomer_ProfileFragment.newInstance(RegisterCustomerActivity_Customer.this, bundle));
                    return true;
                /*
                Mien Note 10/03/2022: The Customer does not need to register for a Stripe account
                case R.id.bottom_nav_mnuBankAccount_customer:
                    openFragment(RegisterCustomer_BankAccountFragment.newInstance(RegisterCustomerActivity_Customer.this, bundle));
                    //Toast.makeText(RegisterCustomerActivity_Customer.this, "Account", Toast.LENGTH_SHORT).show();
                    return true;
                */
            }
            return false;
        }
    };
}
