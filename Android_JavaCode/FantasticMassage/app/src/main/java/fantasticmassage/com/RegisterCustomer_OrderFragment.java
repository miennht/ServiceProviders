package fantasticmassage.com;

import android.content.Context;
import android.os.Bundle;

import DAO.FileItem;
import DAO.Order;
import DAO.SharedViewModel;
import DAO.User;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager.widget.ViewPager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

/**
 * Created by Mien Nguyen 5/1/2021
 **/
public class RegisterCustomer_OrderFragment extends Fragment {
    private static final String ARG_PARAM1 = "param1";
    private static final String ORDER_UPCOMING = "UPCOMING";
    private static final String ORDER_PAST = "PAST";
    private static Context mContext;
    private static Bundle mBundle;
    private SharedViewModel viewModel;
    private ImageButton activity_manage_orders_btnBack;
    private User mUser;
    private FileItem mArtistFileItem;
    private ArrayList<Order> mUpcomingOrderList;
    private ArrayList<Order> mPastOrderList;

    public RegisterCustomer_OrderFragment() {

    }
    public static RegisterCustomer_OrderFragment newInstance(Context context, Bundle bundle) {
        RegisterCustomer_OrderFragment fragment = new RegisterCustomer_OrderFragment();
        mContext = context;
        Bundle args = new Bundle();
        args.putBundle(ARG_PARAM1, bundle);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mBundle = getArguments().getBundle(ARG_PARAM1);
        }
        viewModel = new ViewModelProvider(getActivity()).get(SharedViewModel.class);
        viewModel.getUser().observe(getActivity(), new Observer<User>(){
            @Override
            public void onChanged(@Nullable User updatedObject) {
                if (updatedObject != null) {
                    mUser = updatedObject;
                }
            }
        });

        viewModel.getFileItem().observe(getActivity(), new Observer<FileItem>(){
            @Override
            public void onChanged(@Nullable FileItem updatedObject) {
                if (updatedObject != null) {
                    mArtistFileItem = updatedObject;
                }
            }
        });
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_register_customer_order, container, false);
        declareAndInitializeData(rootView);
        return rootView;
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

    }
    private void declareAndInitializeData(View rootView){
        /*
        String strData = mBundle.getString(Params.EXTRA);
        String userID 	= mBundle.getString(Params.EXTRA_EMAIL); // This userID has to exist in USUS table
        if (strData.equals(Params.EXTRA_FROM_REGISTER)) {//If the actor selected to register from scratch, then display a fresh CustomerRegister screen
            mUser = getUser(userID);
        } else if (strData.equals(Params.EXTRA_FROM_LOGIN)) {//Else, obtain the userprofile from the previous screen (either Login or WelcomeBack or Map)
            mUser = (User) getActivity().getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        } else if (strData.equals(Params.EXTRA_FROM_WELCOMEBACK)) {
            mUser = (User) getActivity().getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        } else if (strData.equals(Params.EXTRA_FROM_MAP)){//User has not had a customer profile, display a fresh CustomerRegister screen
            mUser = (User) getActivity().getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
        } else if (strData.equals(Params.EXTRA_FROM_CUST)) {
            mUser = (User) getActivity().getIntent().getSerializableExtra(Params.EXTRA_USERPROFILE);
            mArtistFileItem = (FileItem) getActivity().getIntent().getSerializableExtra(Params.EXTRA_CUSTOMERPHOTO_FILEITEM);
        }
        */
        //Obtain the list of orders for the logged in User
        mUpcomingOrderList = getOrdersForArtist(mUser.getUserId(), "UPCOMING");
        mPastOrderList = getOrdersForArtist(mUser.getUserId(), "PAST");
        //Setup TabLayout and ViewPager
        TabLayout tabLayout = (TabLayout) rootView.findViewById(R.id.activity_manage_orders_tabLayout);
        ViewPager viewPager = (ViewPager) rootView.findViewById(R.id.activity_manage_orders_pager);
        ManageOrderPagerAdapter adapter = new ManageOrderPagerAdapter(mContext, getActivity().getSupportFragmentManager(), tabLayout.getTabCount(),
                mUser, mArtistFileItem, mUpcomingOrderList, mPastOrderList);
        viewPager.setAdapter(adapter);
        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }
            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
        activity_manage_orders_btnBack = (ImageButton) rootView.findViewById(R.id.activity_manage_orders_btnBack);
        activity_manage_orders_btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().finish();
            }
        });
    }

    private ArrayList<Order> getOrdersForArtist(String userId, String upcomingOrPast) {
        ArrayList<Order> orderList = new ArrayList<>();
        LoadOrdersForArtistAsync loadOrdersForArtistAsync = new LoadOrdersForArtistAsync(mContext);
        try {
            if (upcomingOrPast.equals("UPCOMING")) {
                orderList = loadOrdersForArtistAsync.execute(userId,"UPCOMING").get();
            } else if (upcomingOrPast.equals("PAST")){
                orderList = loadOrdersForArtistAsync.execute(userId, "PAST").get();
            } else orderList = null;
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return orderList;
    }
    //Note 01/04/2020: If the userId doesn't exist, returns User = null
    private User getUser(String userId){
        LoadUserAsync_ByUserId loadUserAsyncByUserId = new LoadUserAsync_ByUserId();
        User user = null;
        try {
            user = loadUserAsyncByUserId.execute(userId).get();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return user;
    }
}