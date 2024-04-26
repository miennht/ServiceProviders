package fantasticmassage.com;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.io.Serializable;
import java.util.ArrayList;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import DAO.FileItem;
import DAO.Order;
import DAO.User;

public class ManageOrderPagerAdapter_ManageOrderUpcomingOrderFragment extends Fragment {
    public static final String BUNDLE_ORDER_LIST = "ORDERLIST";
    public static final String BUNDLE_ARTIST = "ARTIST";
    public static final String BUNDLE_ARTIST_FILEITEM = "ARTIST_FILEITEM";
    private static Context mContext;
    private static User mUser;
    private static FileItem mArtistFileItem;
    private static ArrayList<Order> mOrderList;

    public static ManageOrderPagerAdapter_ManageOrderUpcomingOrderFragment newInstance(Context context, User user, FileItem artistFileItem, ArrayList<Order> orderList){
        mContext = context;
        System.out.println("Inside ManageOrdersUpcomingFragment, newInstance, orderList: " + orderList);
        //System.out.println("Inside MenuOrdersUpcomingFragment, newInstance, orderListPast: " + orderListPast);
        ManageOrderPagerAdapter_ManageOrderUpcomingOrderFragment manageOrderPagerAdapterManageOrderUpcomingOrderFragment = new ManageOrderPagerAdapter_ManageOrderUpcomingOrderFragment();
        Bundle bundle = new Bundle();
        //The user was passed from the ManageOrdersUpcomingFragment
        bundle.putSerializable(BUNDLE_ORDER_LIST, orderList);
        bundle.putSerializable(BUNDLE_ARTIST, user);
        bundle.putSerializable(BUNDLE_ARTIST_FILEITEM, (Serializable) artistFileItem);
        manageOrderPagerAdapterManageOrderUpcomingOrderFragment.setArguments(bundle);
        return manageOrderPagerAdapterManageOrderUpcomingOrderFragment;
    }
    // Store instance variables based on arguments passed
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        if (bundle!=null) {
            mOrderList = (ArrayList<Order>) bundle.getSerializable(BUNDLE_ORDER_LIST);
            mUser = (User) bundle.getSerializable(BUNDLE_ARTIST);
            mArtistFileItem = (FileItem) bundle.getSerializable(BUNDLE_ARTIST_FILEITEM);
        }
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the fragment_menu_orders_second resource that'll be returned
        View upCompingOrderView = inflater.inflate(R.layout.fragment_manage_orders_tab_upcoming, container, false);
        FragmentTransaction transaction = getFragmentManager().beginTransaction();
        /*
         * When this container fragment is created, we fill it with our first
         * "real" fragment
         */
        transaction.replace(R.id.activity_manage_orders_upcoming_root,
                ManageOrderUpcomingOrder_FirstFragment.newInstance(mContext, mUser, mArtistFileItem, mOrderList));
        transaction.commit();
        System.out.println("Inside ManageOrdersUpcomingFragment, onCreateView, R.id.activity_menu_orders_upcoming_root: " + R.id.activity_menu_orders_upcoming_root);
        return upCompingOrderView;
    }
}
