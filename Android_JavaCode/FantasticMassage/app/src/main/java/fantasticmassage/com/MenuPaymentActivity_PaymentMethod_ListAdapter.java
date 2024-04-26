package fantasticmassage.com;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.Serializable;
import java.util.ArrayList;

import DAO.BrainTree_PaymentMethod;
import DAO.Customer;
import DAO.User;
import androidx.activity.result.ActivityResult;
import utility.ActivityResultUtils;
import utility.Params;

public class MenuPaymentActivity_PaymentMethod_ListAdapter extends BaseAdapter {
    private static Context  mContext;
    private static User     mUser;
    private static Customer mCustomer;
    private static ArrayList<BrainTree_PaymentMethod> mItems;
    private static ActivityResultUtils<Intent, ActivityResult> mActivityLauncher;
    public MenuPaymentActivity_PaymentMethod_ListAdapter(Context context,
                                                         User user,
                                                         Customer customer,
                                                         ArrayList<BrainTree_PaymentMethod> items,
                                                         ActivityResultUtils<Intent, ActivityResult> activityLauncher){
        this.mContext           = context;
        this.mUser              = user;
        this.mCustomer          = customer;
        this.mItems             = items;
        this.mActivityLauncher  = activityLauncher;
    }
    @Override
    public int getCount() {
        if (mItems != null)
            return mItems.size();
        else
            return 0;
    }

    @Override
    public BrainTree_PaymentMethod getItem(int pos) {
        return mItems.get(pos);
    }

    @Override
    public long getItemId(int pos) {
        return pos;
    }

    public void deleteItemFromAdapter(int pos) {
        // ALso remove product from the Adapter
        mItems.remove(pos);
        notifyDataSetChanged();
    }
    public void updateData(ArrayList<BrainTree_PaymentMethod> data) {
        this.mItems = new ArrayList<>(data);
        notifyDataSetChanged();
    }
    public void add(BrainTree_PaymentMethod item) {
        System.out.println("MenuPaymentActivity_PaymentMethod_ListAdapter, add, item: " + item);
        mItems.add(item);
        System.out.println("MenuPaymentActivity_PaymentMethod_ListAdapter, add, mItems: " + mItems);
        notifyDataSetChanged();
    }
    @Override
    public View getView(final int position, View view, ViewGroup viewGroup) {
        BrainTree_PaymentMethod paymentMethodItem = (BrainTree_PaymentMethod) getItem(position);
        if (view == null){
            LayoutInflater inflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = (LinearLayout) inflater.inflate(R.layout.fragment_menu_payment_item_list, null);
        }

        final TextView txtCardNo = (TextView) view.findViewById(R.id.menu_payment_item_list_txtCardNo);
        txtCardNo.setText(txtCardNo.getText()+ String.valueOf(paymentMethodItem.getBraintreeCreditCard().getCardLast4Digit()));

        final TextView txtCardStatus = (TextView) view.findViewById(R.id.menu_payment_item_list_txtCardStatus);
        if (paymentMethodItem.getBraintreeCreditCard().getCardIsExpired()) {
            txtCardStatus.setText("Card expired");
        }
        final LinearLayout lytNext = (LinearLayout) view.findViewById(R.id.menu_payment_item_list_lytNext);
        lytNext.setTag(position);
        lytNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int position = (Integer) view.getTag();
                displayPaymentDetailsView(position);
            }
        });
        return view;
    }

    private void displayPaymentDetailsView(int position) {
        BrainTree_PaymentMethod paymentMethodItem = getItem(position);
        System.out.println("paymentMethodItem.getCustomerCk(): " + paymentMethodItem.getCustomerCk());
        Intent viewPaymentMethod = new Intent(mContext, MenuPaymentActivity_PaymentMethod_ListAdapter_PaymentDetails_View.class);
        viewPaymentMethod.putExtra(Params.EXTRA_PAYMENTMETHOD, (Serializable) paymentMethodItem);
        viewPaymentMethod.putExtra(Params.EXTRA_CUSTOMERPROFILE, (Serializable) mCustomer);
        viewPaymentMethod.putExtra(Params.EXTRA_USERPROFILE, (Serializable) mUser);
        viewPaymentMethod.putExtra(Params.EXTRA, Params.EXTRA_FROM_PAYMENTMETHODLIST);
        //mContext.startActivity(viewPaymentMethod);
        mActivityLauncher.launch(viewPaymentMethod, result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                // There are no request codes
                Intent data = result.getData();
                System.out.println("Inside displayPaymentDetailsView, data: " + data);
                BrainTree_PaymentMethod paymentMethod = (BrainTree_PaymentMethod) data.getExtras().get(Params.EXTRA_PAYMENTMETHOD);
                System.out.println("Inside displayPaymentDetailsView, position: " + position);
                String strData  = data.getStringExtra(Params.EXTRA);
                if (strData.equals(Params.EXTRA_FROM_DELETEPAYMENTMETHOD)) {
                    System.out.println("Inside displayPaymentDetailsView, user delete the payment method");
                    deleteItemFromAdapter(position);
                }
            }
        });
    }
}
