package fantasticmassage.com;

import android.content.Context;

import java.util.ArrayList;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import DAO.FileItem;
import DAO.Order;
import DAO.User;

public class ManageOrderPagerAdapter extends FragmentStatePagerAdapter {
    private static Context mContext;
    int mNumOfTabs;
    User mUser;
    FileItem mArtistFileItem;
    ArrayList<Order> mUpcomingOrderForArtist;
    ArrayList<Order> mPastOrdersForArtist;
    public ManageOrderPagerAdapter(Context context, FragmentManager fm, int NumOfTabs,
                                   User mUser, FileItem mArtistFileItem,
                                   ArrayList<Order> mUpcomingOrderForArtist, ArrayList<Order> mPastOrdersForArtist) {
        super(fm);
        this.mContext = context;
        this.mNumOfTabs = NumOfTabs;
        this.mUser = mUser;
        this.mArtistFileItem = mArtistFileItem;
        this.mUpcomingOrderForArtist = mUpcomingOrderForArtist;
        this.mPastOrdersForArtist = mPastOrdersForArtist;
    }
    // Returns the fragment to display for that page
    //Mien note 8/8/2018: Tried to use the same fragment for two tabs (Upcoming Orders and Past Order) unsuccessfully,
    //need to implement different fragments
    //Mien note 07/03/2019: It is working now.
    @Override
    public Fragment getItem(int position) {
        System.out.println("Inside ManageOrdersPagerAdapter, getItem, mUpcomingOrderList: " + mUpcomingOrderForArtist);
        System.out.println("Inside ManageOrdersPagerAdapter, getItem, mPastOrderList: " + mPastOrdersForArtist);
        switch (position) {
            case 0:
                System.out.println("Inside ManageOrdersPagerAdapter, getItem, case 0: " + position);
                ManageOrderPagerAdapter_ManageOrderUpcomingOrderFragment tab1 = ManageOrderPagerAdapter_ManageOrderUpcomingOrderFragment.newInstance(mContext, mUser, mArtistFileItem, mUpcomingOrderForArtist);
                return tab1;
            case 1:
                System.out.println("Inside ManageOrdersPagerAdapter, getItem, case 1: " + position);
                ManageOrderPagerAdapter_ManageOrderPastOrderFragment tab2 = ManageOrderPagerAdapter_ManageOrderPastOrderFragment.newInstance(mContext, mUser, mPastOrdersForArtist);
                return tab2;
            default:
                return null;
        }
    }

    @Override
    public int getCount() {
        return mNumOfTabs;
    }
}
