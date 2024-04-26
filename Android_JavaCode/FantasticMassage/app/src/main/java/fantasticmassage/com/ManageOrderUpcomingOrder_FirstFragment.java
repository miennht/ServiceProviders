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

import java.io.Serializable;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import DAO.Customer;
import DAO.Stripe_PaymentMethod;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import DAO.FileItem;
import DAO.Order;
import DAO.User;

/**
 * Created by mien.nguyen on 12/23/2020
 **/
public class ManageOrderUpcomingOrder_FirstFragment extends Fragment implements LoadCustomerAsyncResponseInterface {
    public static final String BUNDLE_ORDER_LIST        = "ORDERLIST";
    public static final String BUNDLE_ARTIST            = "ARTIST";
    public static final String BUNDLE_ARTIST_FILEITEM   = "ARTIST_FILEITEM";
    public static final String MSG_ARTIST_NOT_REGISTERED_IN_STRIPE = "You cannot 'Finish' an order until you have a Stripe account. Please go to the Account tab to register for a bank account.";
    private static Context      mContext;
    private static User         mUser;
    private static FileItem     mArtistFileItem;
    private ArrayList<Order>    mOrderList;
    private static Boolean      mIsArtistRegisteredInStripe;
    ManageOrderUpcomingOrder_FirstFragment_ListAdapter mAdapter;

    public static ManageOrderUpcomingOrder_FirstFragment newInstance(Context context, User user, FileItem artistFileItem, ArrayList<Order> orderList){
        mContext = context;
        ManageOrderUpcomingOrder_FirstFragment manageOrderUpcomingOrder_FirstFragment = new ManageOrderUpcomingOrder_FirstFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(BUNDLE_ARTIST, user);
        bundle.putSerializable(BUNDLE_ARTIST_FILEITEM, (Serializable) artistFileItem);
        bundle.putSerializable(BUNDLE_ORDER_LIST, orderList);
        manageOrderUpcomingOrder_FirstFragment.setArguments(bundle);
        return manageOrderUpcomingOrder_FirstFragment;
    }
    // Store instance variables based on arguments passed
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        mUser = (User)bundle.getSerializable(BUNDLE_ARTIST);
        mArtistFileItem = (FileItem)bundle.getSerializable(BUNDLE_ARTIST_FILEITEM);
        mOrderList = (ArrayList<Order>)bundle.getSerializable(BUNDLE_ORDER_LIST);
        mIsArtistRegisteredInStripe = isArtistRegisteredForStripeAccount(mUser);
    }
    @Override
    public void onResume() {
        super.onResume();
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the fragment_menu_orders_second for this fragment
        View rootView = inflater.inflate(R.layout.fragment_manage_orders_first, container, false);
        ListView listView = (ListView)rootView.findViewById(R.id.fragment_manage_orders_first_lstOrderList);
        listView.setVisibility(View.VISIBLE);
        mAdapter = new ManageOrderUpcomingOrder_FirstFragment_ListAdapter(mContext, mUser, mArtistFileItem, mOrderList, mIsArtistRegisteredInStripe);
        listView.setAdapter(mAdapter);
        TextView dateFrom = (TextView)rootView.findViewById(R.id.fragment_manage_orders_first_txtFromDt);
        TextView dateTo = (TextView)rootView.findViewById(R.id.fragment_manage_orders_first_txtToDt);
        ImageButton btnSearch = (ImageButton) rootView.findViewById(R.id.fragment_manage_orders_first_btnSearch);
        ImageButton btnClearSearch = (ImageButton) rootView.findViewById(R.id.fragment_manage_orders_first_btnClear);
        TextView txtNotice = (TextView)rootView.findViewById(R.id.fragment_manage_orders_first_txtNotice);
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
        if (!mIsArtistRegisteredInStripe){
            txtNotice.setVisibility(TextView.VISIBLE);
            txtNotice.setText(MSG_ARTIST_NOT_REGISTERED_IN_STRIPE);
            //Disable the Finish button, can transfer this isArtistRegisteredForStripeAccount parameter to the list adapter
        }
        return rootView;
    }
    private boolean isArtistRegisteredForStripeAccount(User user){
        String stripeAccountId = null;
        Boolean isAccountDetailsSubmitted = false;
        Customer customer = null;
        //Get Customer by userId
        LoadCustomerAsync_ByUserId loadCustomerAsyncByUserId = new LoadCustomerAsync_ByUserId(mContext);
        loadCustomerAsyncByUserId.delegate = this;
        try {
            customer = loadCustomerAsyncByUserId.execute(user.getUserId()).get();
        } catch (ExecutionException |InterruptedException e) {
            e.printStackTrace();
        }
        //Get Stripe Account Id
        stripeAccountId = Stripe_PaymentMethod.getStripeAccountId(customer.getCustomerCk(), mContext);
        System.out.println("Inside ManageOrderUpcomingOrder_FirstFragment, stripeAccountId: " + stripeAccountId);
        if (stripeAccountId!=null) {
            //Check if the Artist finishes the registration in Stripe
            isAccountDetailsSubmitted = Stripe_PaymentMethod.isStripeAccountDetailsSubmitted(stripeAccountId, mContext);
            System.out.println("Inside ManageOrderUpcomingOrder_FirstFragment, isAccountDetailsSubmitted: " + isAccountDetailsSubmitted);
        }
        return isAccountDetailsSubmitted;
    }
    @Override
    public void processLoadCustomerFinish(Customer customer) {

    }
    /*
    //MIEN 4/27/2021 - NOT WORKING Callback from ManageOrderUpcomingOrder_FirstFragment
    @Override
    public void onRequestPermissionsResult(final int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case RuntimePermissionUtils.PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE:
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Map<String, String> mapImages = new HashMap<String, String>();
                    mapImages = mAdapter.populateBannerAndArtistImage(mArtistFileItem);
                    Artist mArtist = new Artist();
                    try {
                        mArtist = mAdapter.getArtist(mUser.getUserId()).get(0);
                    } catch (ExecutionException e) {
                        e.printStackTrace();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    mAdapter.sendEmail(mapImages, mArtist);
                } else {
                    Toast.makeText(mContext, PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE_REQUIRED, Toast.LENGTH_LONG).show();
                }
                return;
        }
    }
    */
}

