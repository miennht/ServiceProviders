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

public class MenuOrderUpcomingOrderFragment extends Fragment {
    public static final String BUNDLE_USER = "USER";
    public static final String BUNDLE_ORDER_LIST = "ORDERLIST";
    private static Context          mContext;
    private static User             mUser;
    private static ArrayList<Order> mOrderList;
    public static MenuOrderUpcomingOrderFragment newInstance(Context context, User user, ArrayList<Order> orderList){
        mContext = context;
        System.out.println("Inside MenuOrdersUpcomingFragment, newInstance, orderList: " + orderList);
        MenuOrderUpcomingOrderFragment menuOrderUpcomingOrderFragment = new MenuOrderUpcomingOrderFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(BUNDLE_USER, user);
        bundle.putSerializable(BUNDLE_ORDER_LIST, orderList);
        menuOrderUpcomingOrderFragment.setArguments(bundle);
        return menuOrderUpcomingOrderFragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        System.out.println("Inside MenuOrdersUpcomingFragment, onCreate, bundle: " + bundle);
        if (bundle!=null) {
            System.out.println("Inside MenuOrdersUpcomingFragment, onCreate, bundle is not null");
            mUser = (User) bundle.getSerializable(BUNDLE_USER);
            mOrderList = (ArrayList<Order>) bundle.getSerializable(BUNDLE_ORDER_LIST);
        }
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the fragment_menu_orders_second resource that'll be returned
        View upCompingOrderView = inflater.inflate(R.layout.fragment_menu_orders_tab_upcoming, container, false);
        FragmentTransaction transaction = getFragmentManager().beginTransaction();
        /*
         * When this container fragment is created, we fill it with our first
         * "real" fragment
         */
        transaction.replace(R.id.activity_menu_orders_upcoming_root, MenuOrderUpcomingOrder_FirstFragment.newInstance(mContext, mUser, mOrderList/*, mOrderListPast, mTabPosition*/));
        transaction.commit();
        System.out.println("Inside MenuOrdersUpcomingFragment, onCreateView, R.id.activity_menu_orders_upcoming_root: " + R.id.activity_menu_orders_upcoming_root);
        return upCompingOrderView;
    }
}
