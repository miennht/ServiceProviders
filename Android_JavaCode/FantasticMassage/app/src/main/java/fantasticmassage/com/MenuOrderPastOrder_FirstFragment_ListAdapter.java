package fantasticmassage.com;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

import DAO.Artist;
import DAO.OrderDetails;
import DAO.User;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import DAO.Order;
import utility.Utils;

/**
 * Created by Mien on 8/9/2018.
 */

public class MenuOrderPastOrder_FirstFragment_ListAdapter extends BaseAdapter {
    private static Context mContext;
    private static User mUser;
    private static Artist mArtist;
    private static ArrayList<Order> mOrderList  = new ArrayList<Order>();
    private static ArrayList<OrderDetails>  mOrderDetailList;
    private final LayoutInflater mInflater;
    public MenuOrderPastOrder_FirstFragment_ListAdapter(Context orderListFragment, User user, ArrayList<Order> orderList){
        this.mContext   = orderListFragment;
        this.mInflater  = LayoutInflater.from(orderListFragment);
        this.mUser      = user;
        this.mOrderList = orderList;
    }

    @Override
    public int getCount(){
        if (mOrderList!=null)
            return mOrderList.size();
        else return 0;
    }
    @Override
    public long getItemId(int pos) {
        return pos;
    }
    @Override
    public Order getItem(int pos) {
        System.out.println("Inside MenuOrderListAdapter_PastOrder, getItem, item at pos: " + pos + " is: " + mOrderList.get(pos));
        return mOrderList.get(pos);
    }
    // Note: The getView wasn't called because getCount() returned zero. The number you return in getCount() is the times the getView() will be called.
    // getView wasn't called because the fragment_menu_order_iteminlist_upcoming wasn't visible in the parents view
    @Override
    public View getView(final int position, View convertView, ViewGroup parent){
        Order orderItem = getItem(position);
        /*
        try {
            List<Artist> artistArrayList = getArtist(mUser.getUserId());
            if(artistArrayList.size()>0)
                mArtist = artistArrayList.get(0);//Mien, Note 2/19/2021: the getArtist returns a list of artists, each of which is an association of the customer and productCk
                //The .get(0) will return the first record in the list, which carries ONE Artist(Customer) object relevant for the UserId
            else
                mArtist = null;
        } catch (ExecutionException |InterruptedException e) {
            e.printStackTrace();
        }
        */
        //Mien, note 07/30/2022: The method to get relevant artist above was alledgely wrong, it should be orderItem --> orderDetail --> productItem --> customer (Artist)
        mOrderDetailList    = Order.getOrderDetailsList(mContext, orderItem.getOrderCk());
        OrderDetails orderDetails = mOrderDetailList.get(0);
        int productCk = orderDetails.getProductCk();
        try {
            mArtist = getArtist_ByProductCk(productCk).get(0);
        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        // Inflate the View for this Order item
        if (convertView == null){
            convertView = mInflater.inflate(R.layout.fragment_menu_order_iteminlist_past, null);
        }
        TextView orderNumber = (TextView) convertView.findViewById(R.id.menu_order_item_txtOrderNumber);
        orderNumber.setText(String.valueOf(orderItem.getOrderCk()));

        final TextView deliveredDate = (TextView) convertView.findViewById(R.id.menu_order_item_txtDeliveredDate);
        Date deliveredDt = orderItem.getOrderDeliveredDt();
        deliveredDate.setText(String.valueOf (Utils.JAVA_SDF_WITH_TIME1.format(deliveredDt)));

        final TextView orderStatus = (TextView) convertView.findViewById(R.id.menu_order_item_txtOrderStatus);
        orderStatus.setText(orderItem.getOrderStatus().toString());
        //Note Mien 12/25/2020: Need to get customer name which can be derived from customerCk - research Lamda
        final TextView orderArtist = (TextView) convertView.findViewById(R.id.menu_order_item_txtOrderArtist);
        orderArtist.setText(mArtist!=null?mArtist.getCustomer().getFirstName() + " " + mArtist.getCustomer().getLastName():"");

        final TextView orderAddress = (TextView) convertView.findViewById(R.id.menu_order_item_txtOrderAddress);
        String address = orderItem.getOrderDeliveredAddress().replace("+", " ");
        orderAddress.setText(address);

        final TextView orderTotal = (TextView) convertView.findViewById(R.id.menu_order_item_txtOrderTotal);
        orderTotal.setText(String.valueOf(orderItem.getOrderTotalAmt()));

        final Button btnOrderDetails = (Button) convertView.findViewById(R.id.menu_order_item_btnOrderDetails);
        // Cache row position inside the button using `setTag`
        btnOrderDetails.setTag(position);
        btnOrderDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = (Integer) v.getTag();
                gotoOrderDetails(position);

            }
        });
        // Return the View you just created
        return convertView;
    }
    private void gotoOrderDetails(int position){
        Order order = getItem(position);
        FragmentTransaction trans;
        trans = ((AppCompatActivity)mContext).getSupportFragmentManager()
                .beginTransaction();
        /*
         * IMPORTANT: We use the "root frame" defined in
         * "root_fragment.xml" as the reference to replace fragment
         */
        trans.replace(R.id.activity_menu_orders_past_root, MenuOrderPastOrder_SecondFragment.newInstance(mContext, order));

        /*
         * IMPORTANT: The following lines allow us to add the fragment
         * to the stack and return to it later, by pressing back
         */
        trans.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        trans.addToBackStack(null);
        trans.commit();
    }
    /*
    protected List<Artist> getArtist(String userId) throws ExecutionException, InterruptedException {
        List<Artist> artistList = new ArrayList<Artist>();
        LoadArtistsAsync_ByUserId_TOBEDELETED loadArtistsAsyncByUserId = new LoadArtistsAsync_ByUserId_TOBEDELETED(mContext);
        artistList = loadArtistsAsyncByUserId.execute(userId).get();
        return artistList;
    }
    */
    private List<Artist> getArtist_ByProductCk(int productCk) throws ExecutionException, InterruptedException {
        List<Artist> artistList = new ArrayList<Artist>();
        LoadArtistsAsync_ByProductCk LoadArtistAsync_ByProductCk = new LoadArtistsAsync_ByProductCk(mContext);
        artistList = LoadArtistAsync_ByProductCk.execute(productCk).get();
        return artistList;
    }
}

