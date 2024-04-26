package fantasticmassage.com;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;
import DAO.FileItem;
import DAO.Order;
import DAO.User;
import utility.Params;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

public class ManageOrderActivity_TOBEDELETED extends AppCompatActivity{
    private static final String ORDER_UPCOMING = "UPCOMING";
    private static final String ORDER_PAST = "PAST";
    ImageButton activity_manage_orders_btnBack;
    User mUser;
    FileItem mArtistFileItem;
    ArrayList<Order> mUpcomingOrderList;
    ArrayList<Order> mPastOrderList;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_orders_tobedeleted);
        //Obtain the username from the previous screen
        Bundle bundle = getIntent().getExtras();
        String strData = bundle.getString(Params.EXTRA);
        if (strData.equals(Params.EXTRA_FROM_CUST)) {
            mUser = (User)getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
            mArtistFileItem = (FileItem) getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPHOTO_FILEITEM);
        }
        //Go back button
        goBack();
        //Obtain the list of orders for the logged in User
        mUpcomingOrderList = getOrdersForArtist(mUser.getUserId(), "UPCOMING");
        mPastOrderList = getOrdersForArtist(mUser.getUserId(), "PAST");
        //Setup TabLayout and ViewPager
        TabLayout tabLayout = (TabLayout) findViewById(R.id.activity_manage_orders_tabLayout);
        ViewPager viewPager = (ViewPager) findViewById(R.id.activity_manage_orders_pager);
        ManageOrderPagerAdapter adapter = new ManageOrderPagerAdapter(this, getSupportFragmentManager(), tabLayout.getTabCount(),
                                                                        mUser, mArtistFileItem, mUpcomingOrderList, mPastOrderList);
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

    }

    private void goBack(){
        activity_manage_orders_btnBack = (ImageButton) findViewById(R.id.activity_manage_orders_btnBack);
        activity_manage_orders_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
    private ArrayList<Order> getOrdersForArtist(String userId, String upcomingOrPast) {
        ArrayList<Order> orderList = new ArrayList<>();
        LoadOrdersForArtistAsync loadOrdersForArtistAsync = new LoadOrdersForArtistAsync(this);
        try {
            if (upcomingOrPast.equals("UPCOMING")) {
                orderList = loadOrdersForArtistAsync.execute(userId,"UPCOMING").get();
            } else if (upcomingOrPast.equals("PAST")){
                orderList = loadOrdersForArtistAsync.execute(userId, "PAST").get();
            } else orderList = null;
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return orderList;
    }
}