package fantasticmassage.com;

import DAO.SharedViewModel;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class RegisterCustomerActivity_Therapist extends AppCompatActivity {
    private BottomNavigationView bottomNavigationView;
    private Bundle bundle;
    private SharedViewModel viewModel;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_therapist);
        bundle 	= getIntent().getExtras();
        bottomNavigationView = findViewById(R.id.bottomNavigationView_Therapist);
        bottomNavigationView.setOnNavigationItemSelectedListener(navigationItemSelectedListener);
        openFragment(RegisterCustomer_ProfileFragment.newInstance(RegisterCustomerActivity_Therapist.this, bundle));
    }
    private void openFragment(Fragment fragment){
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.register_therapist_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }
    private BottomNavigationView.OnNavigationItemSelectedListener navigationItemSelectedListener = new BottomNavigationView.OnNavigationItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
            switch (menuItem.getItemId()) {
                case R.id.bottom_nav_mnuProfile:
                    openFragment(RegisterCustomer_ProfileFragment.newInstance(RegisterCustomerActivity_Therapist.this, bundle));
                    return true;
                case R.id.bottom_nav_mnuProduct:
                    openFragment(RegisterCustomer_ProductFragment.newInstance(RegisterCustomerActivity_Therapist.this, bundle));
                    return true;
                case R.id.bottom_nav_mnuOrder:
                    openFragment(RegisterCustomer_OrderFragment.newInstance(RegisterCustomerActivity_Therapist.this, bundle));
                    return true;
                case R.id.bottom_nav_mnuBankAccount:
                    openFragment(RegisterCustomer_BankAccountFragment.newInstance(RegisterCustomerActivity_Therapist.this, bundle));
                    return true;
                case R.id.bottom_nav_mnuDocument:
                    openFragment(RegisterCustomer_PaymentSummaryFragment.newInstance(RegisterCustomerActivity_Therapist.this, bundle));
                    return true;
            }
            return false;
        }
    };
}