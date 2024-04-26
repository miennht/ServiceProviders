package fantasticmassage.com;

import android.content.Context;
import java.util.ArrayList;

import DAO.User;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import DAO.Order;

/**
 * Created by mien.nguyen on 9/25/2017.
 */

public class MenuOrderPagerAdpater extends FragmentStatePagerAdapter {
    private static Context mContext;
    private static User mUser;
    int mNumOfTabs;
    ArrayList<Order> mUpcomingOrderList;
    ArrayList<Order> mPastOrderList;
    public MenuOrderPagerAdpater(Context context, User user, FragmentManager fm, int NumOfTabs, ArrayList<Order> upComingOrders, ArrayList<Order> pastOrders) {
        super(fm);
        this.mContext = context;
        this.mUser  = user;
        this.mNumOfTabs = NumOfTabs;
        this.mUpcomingOrderList = upComingOrders;
        this.mPastOrderList = pastOrders;
    }
    // Returns the fragment to display for that page
    //Mien note 8/8/2018: Tried to use the same fragment for two tabs (Upcoming Orders and Past Order) unsuccessfully,
    //need to implement different fragments
    //Mien note 07/03/2019: It is working now.
    @Override
    public Fragment getItem(int position) {
        System.out.println("Inside MenuOrdersPagerAdpater, getItem, mUpcomingOrderList: " + mUpcomingOrderList);
        System.out.println("Inside MenuOrdersPagerAdpater, getItem, mPastOrderList: " + mPastOrderList);
        switch (position) {
            case 0:
                System.out.println("Inside MenuOrdersPagerAdpater, getItem, case 0: " + position);
                MenuOrderUpcomingOrderFragment tab1 = MenuOrderUpcomingOrderFragment.newInstance(mContext, mUser, mUpcomingOrderList);
                return tab1;
            case 1:
                System.out.println("Inside MenuOrdersPagerAdpater, getItem, case 1: " + position);
                MenuOrderPastOrderFragment tab2 = MenuOrderPastOrderFragment.newInstance(mContext, mUser, mPastOrderList);
                return tab2;
            default:
                return null;
        }
    }

    /*
    @Override
    public Fragment getItem(int position) {
        System.out.println("Inside MenuOrdersPagerAdpater, getItem, mUpcomingOrderList: " + mUpcomingOrderList);
        System.out.println("Inside MenuOrdersPagerAdpater, getItem, mPastOrderList: " + mPastOrderList);
        System.out.println("Inside MenuOrdersPagerAdpater, getItem, position: " + position);
        MenuOrdersUpcomingFragment tab1 = MenuOrdersUpcomingFragment.newInstance(mContext, mUpcomingOrderList, mPastOrderList, position);
        return tab1;
    }
    */
    @Override
    public int getCount() {
        return mNumOfTabs;
    }
}
