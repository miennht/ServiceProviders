package fantasticmassage.com;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import DAO.Order;
import androidx.fragment.app.Fragment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.ExecutionException;

import DAO.OrderDetails;
import utility.Params;
import utility.Utils;
/**
 * Created by mien.nguyen on 10/31/2017.
 */
public class MenuOrderUpcomingOrder_SecondFragment extends Fragment {
    private static final String TAG = "SecondFragment";
    public static final String BUNDLE_ORDER_DETAIL_LIST = "ORDERDETAILSLIST";
    private static Context  mContext;
    private static Order    mOrder;
    ArrayList<OrderDetails> mOrderDetailsList = null;
    MenuOrderUpcomingOrder_SecondFragment_DetailsListAdapter mAdapter;
    public static MenuOrderUpcomingOrder_SecondFragment newInstance(Context context, Order order){
        mContext = context;
        mOrder   = order;
        //Obtain the list of order details for the selected order
        ArrayList<OrderDetails> list=getOrderDetailsListForOrder(order.getOrderCk());
        MenuOrderUpcomingOrder_SecondFragment menuOrdersSecondFragmentUpcomingOrder = new MenuOrderUpcomingOrder_SecondFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(BUNDLE_ORDER_DETAIL_LIST, list);
        menuOrdersSecondFragmentUpcomingOrder.setArguments(bundle);
        return menuOrdersSecondFragmentUpcomingOrder;
    }
    // Store instance variables based on arguments passed
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        mOrderDetailsList = (ArrayList<OrderDetails>)bundle.getSerializable(BUNDLE_ORDER_DETAIL_LIST);
        System.out.println("Inside MenuOrdersSecondFragment, onCreate(), mOrderDetailsList: " + mOrderDetailsList);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        System.out.println("Inside second fragment");
        // Inflate the fragment_menu_orders_second for this fragment
        View rootView = inflater.inflate(R.layout.fragment_menu_orders_second, container, false);
        ListView listView = (ListView)rootView.findViewById(R.id.fragment_menu_orders_second_lstOrderDetailsList);
        Button button = (Button)rootView.findViewById(R.id.fragment_menu_orders_second_btn);
        listView.setVisibility(View.VISIBLE);
        mAdapter = new MenuOrderUpcomingOrder_SecondFragment_DetailsListAdapter(mContext, mOrderDetailsList);
        listView.setAdapter(mAdapter);

        TextView orderNumber = (TextView) rootView.findViewById(R.id.fragment_menu_orders_second_txtOrderNumber);
        orderNumber.setText(String.valueOf(mOrder.getOrderCk()));

        TextView orderDate = (TextView) rootView.findViewById(R.id.fragment_menu_orders_second_txtOrderDate);
        Date orderedDt = mOrder.getOrderPlacedDt();
        orderDate.setText(String.valueOf (Utils.JAVA_SDF_WITH_TIME1.format(orderedDt)));

        TextView orderTotal = (TextView) rootView.findViewById(R.id.fragment_menu_orders_second_txtTotalAmount);
        orderTotal.setText(String.valueOf(mOrder.getOrderTotalAmt()));

        BigDecimal mSubTotalAmt 	= Order.getOrderSubTotalAmount(mOrderDetailsList);
        BigDecimal mTaxAmt 			= mSubTotalAmt.multiply(Params.FLAT_PERCENTAGE_TAX).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        BigDecimal mPromotionAmt 	= Order.getOrderPromotionAmount(mContext, mOrderDetailsList);

        TextView orderSubTotal = (TextView) rootView.findViewById(R.id.fragment_menu_orders_second_txtSubTotal);
        orderSubTotal.setText(String.valueOf(mSubTotalAmt));

        TextView orderTax = (TextView) rootView.findViewById(R.id.fragment_menu_orders_second_txtTax);
        orderTax.setText(String.valueOf(mTaxAmt ));

        TextView orderPromotion = (TextView) rootView.findViewById(R.id.fragment_menu_orders_second_txtPromotion);
        orderPromotion.setText(String.valueOf(mPromotionAmt));
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getFragmentManager().popBackStackImmediate();
            }
        });
        return rootView;
    }
    private static ArrayList<OrderDetails> getOrderDetailsListForOrder(int orderCk){
        ArrayList<OrderDetails> orderDetailsList = new ArrayList<>();
        LoadOrderDetailsAsync loadOrderDetailsAsync;
        loadOrderDetailsAsync = new LoadOrderDetailsAsync(mContext);
        System.out.println("Inside MenuOrdersSecondFragment, getOrderDetailsListForOrder");
        try {
            orderDetailsList=loadOrderDetailsAsync.execute(orderCk).get();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        System.out.println("Inside MenuOrdersSecondFragment, getOrderDetailsListForOrder, orderDetailsList.get(0).getOrderDetailsCk():" + orderDetailsList.get(0).getOrderDetailsCk());
        return orderDetailsList;
    }
}
