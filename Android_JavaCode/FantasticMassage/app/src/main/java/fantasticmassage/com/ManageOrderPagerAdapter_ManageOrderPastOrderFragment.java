package fantasticmassage.com;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;

import DAO.User;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import DAO.Order;
/**
 * Created by mien.nguyen on 12/23/2020.
 **/
public class ManageOrderPagerAdapter_ManageOrderPastOrderFragment extends Fragment {
    public static final String BUNDLE_ORDER_PAST_LIST = "ORDERPASTLIST";
    private static Context mContext;
    private static User mUser;
    private static ArrayList<Order> mOrderList;
    public static ManageOrderPagerAdapter_ManageOrderPastOrderFragment newInstance(Context context, User user, ArrayList<Order> orderList){
        mContext = context;
        mUser = user;
        ManageOrderPagerAdapter_ManageOrderPastOrderFragment manageOrderPagerAdapterManageOrderPastOrderFragment = new ManageOrderPagerAdapter_ManageOrderPastOrderFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(BUNDLE_ORDER_PAST_LIST, orderList);
        manageOrderPagerAdapterManageOrderPastOrderFragment.setArguments(bundle);
        return manageOrderPagerAdapterManageOrderPastOrderFragment;
    }
    // Store instance variables based on arguments passed
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        if (bundle!=null) {
            System.out.println("Inside ManageOrdersPastFragment, onCreate, bundle is not null");
            mOrderList = (ArrayList<Order>) bundle.getSerializable(BUNDLE_ORDER_PAST_LIST);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the fragment_menu_orders_second resource that'll be returned
        View pastOrderView = inflater.inflate(R.layout.fragment_manage_orders_tab_past, container, false);
        FragmentTransaction transaction = getFragmentManager().beginTransaction();
        /*
         * When this container fragment is created, we fill it with our first
         * "real" fragment
         */
        transaction.replace(R.id.activity_manage_orders_past_root, ManageOrderPastOrder_FirstFragment.newInstance(mContext, mUser, mOrderList));
        transaction.commit();
        return pastOrderView;
    }
}

