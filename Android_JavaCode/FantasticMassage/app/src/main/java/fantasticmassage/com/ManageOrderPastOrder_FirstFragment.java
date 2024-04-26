package fantasticmassage.com;

import android.app.DialogFragment;
import android.app.FragmentManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import java.text.ParseException;
import java.util.ArrayList;

import DAO.User;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import DAO.Order;

public class ManageOrderPastOrder_FirstFragment extends Fragment {
    private static final String TAG = "FirstFragment";
    public static final String BUNDLE_ORDER_LIST = "ORDERLIST";
    private static Context mContext;
    private static User mUser;
    private static ArrayList<Order> mOrderList;
    ManageOrderPastOrder_FirstFragment_ListAdapter mAdapter;

    public static ManageOrderPastOrder_FirstFragment newInstance(Context context, User user, ArrayList<Order> orderList/*, ArrayList<Order> orderListPast, int tabPosition*/){
        mContext = context;
        mUser = user;
        ManageOrderPastOrder_FirstFragment manageOrderPastOrder_FirstFragment = new ManageOrderPastOrder_FirstFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(BUNDLE_ORDER_LIST, orderList);
        manageOrderPastOrder_FirstFragment.setArguments(bundle);
        return manageOrderPastOrder_FirstFragment;
    }
    // Store instance variables based on arguments passed
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        mOrderList = (ArrayList<Order>)bundle.getSerializable(BUNDLE_ORDER_LIST);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the fragment_menu_orders_second for this fragment
        View rootView = inflater.inflate(R.layout.fragment_manage_orders_first, container, false);

        ListView listView = (ListView)rootView.findViewById(R.id.fragment_manage_orders_first_lstOrderList);
        listView.setVisibility(View.VISIBLE);
        mAdapter = new ManageOrderPastOrder_FirstFragment_ListAdapter(mContext, mUser, mOrderList);
        listView.setAdapter(mAdapter);
        TextView dateFrom = (TextView)rootView.findViewById(R.id.fragment_manage_orders_first_txtFromDt);
        TextView dateTo = (TextView)rootView.findViewById(R.id.fragment_manage_orders_first_txtToDt);
        ImageButton btnSearch = (ImageButton) rootView.findViewById(R.id.fragment_manage_orders_first_btnSearch);
        ImageButton btnClearSearch = (ImageButton) rootView.findViewById(R.id.fragment_manage_orders_first_btnClear);
        dateFrom.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                DialogFragment newFragment = new DatePickerFragment() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        String strSelectedDate = month + 1 + "/" + day + "/" + year;//08/02/2019
                        dateFrom.setText(strSelectedDate);
                    }
                };
                FragmentManager fm = getActivity().getFragmentManager();
                newFragment.show(fm, "datePicker");
            }
        });
        dateTo.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                DialogFragment newFragment = new DatePickerFragment() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        String strSelectedDate = month + 1 + "/" + day + "/" + year;//08/02/2019
                        dateTo.setText(strSelectedDate);
                    }
                };
                FragmentManager fm = getActivity().getFragmentManager();
                newFragment.show(fm, "datePicker");
            }
        });
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.N)
            @Override
            public void onClick(View view) {
                try {
                    ArrayList<Order> newOrderList = (ArrayList<Order>) Order.filterOrdersByDeliveredDt(mOrderList, dateFrom.getText().toString(), dateTo.getText().toString());
                    if(newOrderList!=null) {
                        mAdapter.swapItems(newOrderList);
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        });
        btnClearSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dateFrom.setText("");
                dateTo.setText("");
                mAdapter.swapItems(mOrderList);
            }
        });
        return rootView;

    }
}


