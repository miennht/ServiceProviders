package fantasticmassage.com;

import android.content.Context;
import android.os.Bundle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import java.util.ArrayList;

import DAO.User;
import androidx.fragment.app.Fragment;
import DAO.Order;

/**
 * Created by mien.nguyen on 10/31/2017.
 */

public class MenuOrderUpcomingOrder_FirstFragment extends Fragment {
    private static final String TAG = "FirstFragment";
    public static final String BUNDLE_ORDER_LIST = "ORDERLIST";
    private static Context          mContext;
    private static User             mUser;
    private static ArrayList<Order> mOrderList;
    MenuOrderUpcomingOrder_FirstFragment_ListAdapter mAdapter;

    public static MenuOrderUpcomingOrder_FirstFragment newInstance(Context context, User user, ArrayList<Order> orderList/*, ArrayList<Order> orderListPast, int tabPosition*/){
        mContext = context;
        mUser    = user;
        MenuOrderUpcomingOrder_FirstFragment menuOrdersFirstFragmentUpcomingOrder = new MenuOrderUpcomingOrder_FirstFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(BUNDLE_ORDER_LIST, orderList);
        menuOrdersFirstFragmentUpcomingOrder.setArguments(bundle);
        return menuOrdersFirstFragmentUpcomingOrder;
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        mOrderList = (ArrayList<Order>)bundle.getSerializable(BUNDLE_ORDER_LIST);

    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_menu_orders_first, container, false);
        ListView listView = (ListView)rootView.findViewById(R.id.fragment_menu_orders_first_lstOrderList);
        listView.setVisibility(View.VISIBLE);
        mAdapter = new MenuOrderUpcomingOrder_FirstFragment_ListAdapter(mContext, mUser, mOrderList);
        listView.setAdapter(mAdapter);
        return rootView;
    }

}
