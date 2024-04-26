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
 * Created by Mien on 12/23/2020.
 */
public class ManageOrderUpcomingOrder_SecondFragment_DetailsListAdapter extends BaseAdapter {
    private static  Context                  mContext;
    private final   LayoutInflater            mInflater;
    private static  ArrayList<OrderDetails>  mOrderDetailsList;
    public ManageOrderUpcomingOrder_SecondFragment_DetailsListAdapter(Context orderDetailsListFragment, ArrayList<OrderDetails> orderDetailsList){
        this.mContext           = orderDetailsListFragment;
        this.mInflater          = LayoutInflater.from(orderDetailsListFragment);
        this.mOrderDetailsList  = orderDetailsList;
    }

    @Override
    public int getCount(){
        return mOrderDetailsList.size();
    }
    @Override
    public long getItemId(int pos) {
        return pos;
    }
    @Override
    public OrderDetails getItem(int pos) {
        return mOrderDetailsList.get(pos);
    }
    // Note: The getView wasn't called because getCount() returned zero. The number you return in getCount() is the times the getView() will be called.
    // getView wasn't called because the fragment_menu_order_iteminlist_upcoming wasn't visible in the parent view
    @Override
    public View getView(final int position, View convertView, ViewGroup parent){
        OrderDetails orderDetailsItem = getItem(position);
        // Inflate the View for this Order item
        if (convertView == null){
            convertView = mInflater.inflate(R.layout.fragment_manage_order_item_details, null);
        }
        String currency = mContext.getResources().getString(R.string.fms_currency);

        final TextView orderProdNumber = (TextView) convertView.findViewById(R.id.manage_order_details_item_txtProdNumber);
        orderProdNumber.setText(String.valueOf(orderDetailsItem.getProductCk()));
        final TextView orderQuantity = (TextView) convertView.findViewById(R.id.manage_order_details_item_txtQuantity);
        orderQuantity.setText(String.valueOf (orderDetailsItem.getOrderDetailsQuantity()));
        final TextView orderFee = (TextView) convertView.findViewById(R.id.manage_order_details_item_txtFee);
        orderFee.setText(currency + String.valueOf (orderDetailsItem.getOrderDetailsFee()));
        final TextView orderTotal = (TextView) convertView.findViewById(R.id.manage_order_details_item_txtTotal);
        orderTotal.setText(currency + String.valueOf(orderDetailsItem.getOrderDetailsTotal()));

        // Return the View you just created
        return convertView;
    }

}
