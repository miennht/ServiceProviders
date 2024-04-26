package fantasticmassage.com;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;

import androidx.fragment.app.Fragment;
import DAO.Order;
import DAO.OrderDetails;
import utility.Params;
import utility.Utils;

/**
 * Created by Mien on 12/23/2020.
 */
public class ManageOrderPastOrder_SecondFragment extends Fragment {
    private static final String TAG = "SecondFragment";
    public  static final String BUNDLE_ORDER_DETAIL_LIST = "ORDERDETAILSLIST";
    private static Context  mContext;
    private static Order    mOrder;
    private ArrayList<OrderDetails> mOrderDetailsList = null;
    private ManageOrderPastOrder_SecondFragment_DetailsListAdapter mAdapter;
    public  static ManageOrderPastOrder_SecondFragment newInstance(Context context, Order order){
        mContext = context;
        mOrder   = order;
        //Obtain the list of order details for the selected order
        ArrayList<OrderDetails> list = Order.getOrderDetailsList(context, order.getOrderCk());
        ManageOrderPastOrder_SecondFragment manageOrderPastOrder_SecondFragment = new ManageOrderPastOrder_SecondFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(BUNDLE_ORDER_DETAIL_LIST, list);
        manageOrderPastOrder_SecondFragment.setArguments(bundle);
        return manageOrderPastOrder_SecondFragment;
    }
    // Store instance variables based on arguments passed
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle       = getArguments();
        mOrderDetailsList   = (ArrayList<OrderDetails>)bundle.getSerializable(BUNDLE_ORDER_DETAIL_LIST);
        System.out.println("Inside MenuOrdersSecondFragment_PastOrder, onCreate(), mOrderDetailsList: " + mOrderDetailsList);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        System.out.println("Inside second fragment, past order");
        // Inflate the fragment_menu_orders_second for this fragment
        View        rootView = inflater.inflate(R.layout.fragment_manage_orders_second, container, false);
        ListView    listView = (ListView)rootView.findViewById(R.id.fragment_manage_orders_second_lstOrderDetailsList);
        Button      button = (Button)rootView.findViewById(R.id.fragment_manage_orders_second_btn);
        listView.setVisibility(View.VISIBLE);
        mAdapter = new ManageOrderPastOrder_SecondFragment_DetailsListAdapter(mContext, mOrderDetailsList);
        listView.setAdapter(mAdapter);
        TextView orderNumber = (TextView) rootView.findViewById(R.id.fragment_manage_orders_second_txtOrderNumber);
        orderNumber.setText(String.valueOf(mOrder.getOrderCk()));

        TextView orderDate = (TextView) rootView.findViewById(R.id.fragment_manage_orders_second_txtOrderDate);
        Date orderedDt = mOrder.getOrderPlacedDt();
        orderDate.setText(String.valueOf (Utils.JAVA_SDF_WITH_TIME1.format(orderedDt)));

        TextView orderTotal = (TextView) rootView.findViewById(R.id.fragment_manage_orders_second_txtTotalAmount);
        orderTotal.setText(String.valueOf(mOrder.getOrderTotalAmt()));

        BigDecimal mSubTotalAmt = Order.getOrderSubTotalAmount(mOrderDetailsList);
        BigDecimal mTaxAmt 		= mSubTotalAmt.multiply(Params.FLAT_PERCENTAGE_TAX).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        BigDecimal mPromotionAmt= Order.getOrderPromotionAmount(mContext, mOrderDetailsList);
        System.out.println("Inside ManageOrderPastOrder, mPromotionAmt: " + mPromotionAmt);

        TextView orderSubTotal = (TextView) rootView.findViewById(R.id.fragment_manage_orders_second_txtSubTotal);
        orderSubTotal.setText(String.valueOf(mSubTotalAmt));

        TextView orderTax = (TextView) rootView.findViewById(R.id.fragment_manage_orders_second_txtTax);
        orderTax.setText(String.valueOf(mTaxAmt ));

        TextView orderPromotion = (TextView) rootView.findViewById(R.id.fragment_manage_orders_second_txtPromotion);
        orderPromotion.setText(String.valueOf(mPromotionAmt));
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().popBackStackImmediate();
            }
        });
        return rootView;
    }
}

