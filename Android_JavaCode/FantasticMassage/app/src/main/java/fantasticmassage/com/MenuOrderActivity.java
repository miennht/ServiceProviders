package fantasticmassage.com;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;
import DAO.Order;
import DAO.User;
import utility.Params;

public class MenuOrderActivity extends AppCompatActivity {
    private static final String ORDER_UPCOMING = "UPCOMING";
    private static final String ORDER_PAST = "PAST";
    ImageButton activity_orders_btnBack;
    User mUser;
    ArrayList<Order> mUpcomingOrderList;
    ArrayList<Order> mPastOrderList;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_orders);
        //Obtain the username from the previous screen
        Bundle bundle = getIntent().getExtras();
        String strData = bundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_MAP)) {
            mUser = (User)getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        }
        //Obtain the list of orders for the logged in User
        mUpcomingOrderList = getOrderListForUser(mUser.getUserId(), "UPCOMING");
        mPastOrderList = getOrderListForUser(mUser.getUserId(), "PAST");
        TabLayout tabLayout = (TabLayout) findViewById(R.id.activity_orders_tabLayout);
        final ViewPager viewPager = (ViewPager) findViewById(R.id.activity_orders_pager);
        final MenuOrderPagerAdpater adapter = new MenuOrderPagerAdpater(this, mUser, getSupportFragmentManager(), tabLayout.getTabCount(), mUpcomingOrderList, mPastOrderList);
        viewPager.setAdapter(adapter);
        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }
            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
        goBack();
    }

    private void goBack(){
        activity_orders_btnBack = (ImageButton) findViewById(R.id.activity_orders_btnBack);
        activity_orders_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private ArrayList<Order> getOrderListForUser(String userId, String upcomingOrPast) {
        ArrayList<Order> orderList = new ArrayList<>();
        LoadOrdersForCustomerAsync loadOrdersForCustomerAsync = new LoadOrdersForCustomerAsync(this);
        try {
            if (upcomingOrPast.equals("UPCOMING")) {
                orderList = loadOrdersForCustomerAsync.execute(userId,"UPCOMING").get();
            } else if (upcomingOrPast.equals("PAST")){
                orderList = loadOrdersForCustomerAsync.execute(userId, "PAST").get();
            } else orderList = null;
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return orderList;
    }
}
