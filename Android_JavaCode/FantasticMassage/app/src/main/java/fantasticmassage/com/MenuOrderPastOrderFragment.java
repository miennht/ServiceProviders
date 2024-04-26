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
 * Created by mien.nguyen on 9/25/2017.
 */

public class MenuOrderPastOrderFragment extends Fragment {
    public static final String BUNDLE_USER = "USER";
    public static final String BUNDLE_ORDER_PAST_LIST = "ORDERPASTLIST";
    private static Context mContext;
    private static User mUser;
    private static ArrayList<Order> mOrderList;
    public static MenuOrderPastOrderFragment newInstance(Context context, User user, ArrayList<Order> orderList){
        mContext = context;
        System.out.println("Inside MenuOrdersPastFragment, newInstance, orderList: " + orderList);
        MenuOrderPastOrderFragment menuOrderPastOrderFragment = new MenuOrderPastOrderFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(BUNDLE_USER, user);
        bundle.putSerializable(BUNDLE_ORDER_PAST_LIST, orderList);
        menuOrderPastOrderFragment.setArguments(bundle);
        return menuOrderPastOrderFragment;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        System.out.println("Inside MenuOrdersPastFragment, onCreate, bundle: " + bundle);
        if (bundle!=null) {
            System.out.println("Inside MenuOrdersPastFragment, onCreate, bundle is not null");
            mUser = (User) bundle.getSerializable(BUNDLE_USER);
            mOrderList = (ArrayList<Order>) bundle.getSerializable(BUNDLE_ORDER_PAST_LIST);
        }
        System.out.println("Inside MenuOrdersPastFragment, onCreate, mUser: " + mOrderList);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        System.out.println("Inside MenuOrdersPastFragment, onCreateView, inflater: " + inflater);
        System.out.println("Inside MenuOrdersPastFragment, onCreateView, container: " + container);
        // Inflate the fragment_menu_orders_second resource that'll be returned
        View pastOrderView = inflater.inflate(R.layout.fragment_menu_orders_tab_past, container, false);
        FragmentTransaction transaction = getFragmentManager().beginTransaction();
        /*
         * When this container fragment is created, we fill it with our first
         * "real" fragment
         */
        transaction.replace(R.id.activity_menu_orders_past_root, MenuOrderPastOrder_FirstFragment.newInstance(mContext, mUser, mOrderList));
        transaction.commit();
        return pastOrderView;
    }
}
