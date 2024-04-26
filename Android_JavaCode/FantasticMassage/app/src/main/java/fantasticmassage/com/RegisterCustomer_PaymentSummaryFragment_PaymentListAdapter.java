package fantasticmassage.com;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import DAO.Payment;

public class RegisterCustomer_PaymentSummaryFragment_PaymentListAdapter extends BaseAdapter {
    private static Context mContext;
    private static List<Payment> mItems  = new ArrayList<Payment>();
    private final LayoutInflater mInflater;
    public RegisterCustomer_PaymentSummaryFragment_PaymentListAdapter(Context context, ArrayList<Payment> paymentList){
        this.mContext = context;
        this.mInflater  = LayoutInflater.from(context);
        this.mItems  = paymentList;
    }

    //Note: The getView wasn't called because because getCount() returned zero. The number you return in getCount() is the times the getView() will be called.
    @Override
    public int getCount(){
        return mItems.size();
    }
    @Override
    public long getItemId(int pos) {
        return pos;
    }
    @Override
    public Payment getItem(int pos) {
        return mItems.get(pos);
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent){
        Payment payment = (Payment) getItem(position);
        if (convertView == null){
            //LayoutInflater inflater = (LayoutInflater) mContext.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            //convertView = (LinearLayout) inflater.inflate(R.layout.fragment_register_customer_paymentsummary_iteminlist, null);
            convertView = mInflater.inflate(R.layout.fragment_register_customer_paymentsummary_iteminlist, null);
        }
        final TextView orderNumber   = (TextView) convertView.findViewById(R.id.manage_payment_item_txtOrderNumber);
        orderNumber.setText(String.valueOf(payment.getOrderCk()));
        final TextView paymentNumber = (TextView) convertView.findViewById(R.id.manage_payment_item_txtPaymentNumber);
        paymentNumber.setText(String.valueOf(payment.getPaymentCk()));
        final TextView total        = (TextView) convertView.findViewById(R.id.manage_payment_item_txtTotal);
        total.setText(String.valueOf(payment.getBrainTreePaymentAmount()));
        final TextView createdDate  = (TextView) convertView.findViewById(R.id.manage_payment_item_txtCreatedDt);
        createdDate.setText(String.valueOf(payment.getBrainTreeTransactionCreatedDt()));
        final TextView status       = (TextView) convertView.findViewById(R.id.manage_payment_item_txtStatus);
        status.setText(String.valueOf(payment.getBrainTreeTransactionStatus()));
        return convertView;
    }
}
