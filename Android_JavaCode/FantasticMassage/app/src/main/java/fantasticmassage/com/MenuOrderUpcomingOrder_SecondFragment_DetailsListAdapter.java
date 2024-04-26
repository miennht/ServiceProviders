package fantasticmassage.com;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

import DAO.OrderDetails;

/**
 * Created by Mien on 8/2/2018.
 */

public class MenuOrderUpcomingOrder_SecondFragment_DetailsListAdapter extends BaseAdapter {
    private static Context mContext;
    private static ArrayList<OrderDetails> mOrderDetailsList;
    private final LayoutInflater mInflater;
    public MenuOrderUpcomingOrder_SecondFragment_DetailsListAdapter(Context orderDetailsListFragment, ArrayList<OrderDetails> orderDetailsList){
        this.mContext = orderDetailsListFragment;
        this.mInflater = LayoutInflater.from(orderDetailsListFragment);
        this.mOrderDetailsList = orderDetailsList;
    }

    @Override
    public int getCount(){
        System.out.println("Inside MenuOrderDetailsListAdapter, mOrderDetailsList.size(): " + mOrderDetailsList.size());
        return mOrderDetailsList.size();
    }
    @Override
    public long getItemId(int pos) {
        return pos;
    }
    @Override
    public OrderDetails getItem(int pos) {
        System.out.println("Inside MenuOrderDetailsListAdapter, getItem, item at pos: " + pos + " is: " + mOrderDetailsList.get(pos));
        return mOrderDetailsList.get(pos);
    }
    // Note: The getView wasn't called because getCount() returned zero. The number you return in getCount() is the times the getView() will be called.
    // getView wasn't called because the fragment_menu_order_iteminlist_upcoming wasn't visible in the parent view
    @Override
    public View getView(final int position, View convertView, ViewGroup parent){
        System.out.println("Inside MenuOrderListAdapter.getView()");
        OrderDetails orderDetailsItem = getItem(position);
        System.out.println("Order item in MenuOrderListAdapter.getView(), position: " + position + " is:" + orderDetailsItem);
        // Inflate the View for this Order item
        if (convertView == null){
            convertView = mInflater.inflate(R.layout.fragment_menu_order_item_details, null);
        }
        final TextView orderProdNumber = (TextView) convertView.findViewById(R.id.menu_order_details_item_txtProdNumber);
        orderProdNumber.setText(String.valueOf(orderDetailsItem.getProductCk()));
        final TextView orderQuantity = (TextView) convertView.findViewById(R.id.menu_order_details_item_txtQuantity);
        orderQuantity.setText(String.valueOf (orderDetailsItem.getOrderDetailsQuantity()));
        final TextView orderFee = (TextView) convertView.findViewById(R.id.menu_order_details_item_txtFee);
        orderFee.setText(String.valueOf (orderDetailsItem.getOrderDetailsFee()));
        final TextView orderTotal = (TextView) convertView.findViewById(R.id.menu_order_details_item_txtTotal);
        orderTotal.setText(String.valueOf(orderDetailsItem.getOrderDetailsTotal()));

        // Return the View you just created
        return convertView;
    }

}
