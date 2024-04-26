package fantasticmassage.com;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.MathContext;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.ExecutionException;
//import java.util.stream.Collectors;
//import java.util.stream.*;

import DAO.Payment;
import Implementation.VoidPaymentImp;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import DAO.Customer;
import DAO.Order;
import DAO.Transaction;
import DAO.TransactionSplit;
import DAO.User;
import utility.Utils;
public class ManageOrderPastOrder_FirstFragment_ListAdapter extends BaseAdapter implements //BrainTree_VoidPaymentAsyncResponseInterface,
                                                                                BrainTree_RefundPaymentAsyncResponseInterface,
                                                                                SaveTransactionsAsyncResponseInterface,
                                                                                SaveTransactionSplitsAsyncResponseInterface{
    private static final String VOID_ORDER_CONFIRMATION = "The order will be submitted for void. Are you sure you want to proceed?";
    private static final String REFUND_ORDER_CONFIRMATION = "The order will be submitted for refund. Are you sure you want to proceed?";
    private static final String VOID_ORDER_PAYMENT_SUBMITTED = "Your order was voided.";
    private static final String REFUND_ORDER_PAYMENT_SUBMITTED = "Your order was refunded.";
    private static final String VOID_ORDER_COMMENTS = "Customer voided the order";
    private static final String REFUND_ORDER_COMMENTS = "Customer refunded the order";
    private static final String REFUND_ORDER_PAYMENT_ERROR = "Error when refunding the order, please contract Administrator.";

    private static final int TRANS_TYPE_ID_INVOICE = 1;
    private static final int TRANS_TYPE_ID_PAYMENT = 3;
    private static final int TRANS_TYPE_ID_REFUND = 5;
    private static final int ACCOUNT_CK_RECEIVABLE = 2;
    private static final int ACCOUNT_CK_DEPOSITED_FUNDS = 3;
    private static final int ACCOUNT_CK_PAYABLE = 4;
    private static final int ACCOUNT_CK_ARTIST_PAYABLE = 5;
    private static final int ACCOUNT_CK_TAX = 6;
    private static final int ACCOUNT_CK_INCOME = 7;
    private static final int TRANS_SPLIT_QUANTITY = 1;
    private static final Boolean TRANS_SPLIT_DELETED = false;

    private static final String TRANS_DESC = "Refund";
    private static final String TRANS_DATA = "Refund";
    private static final String TRANS_SPLIT0_ACCT_RECEIVABLE_DESC = "Account Receivable";
    private static final String TRANS_SPLIT1_ARTIST_FEE_DESC = "Artist Payout";
    private static final String TRANS_SPLIT2_INCOME_DESC = "Income";
    private static final String TRANS_SPLIT3_TAX_DESC = "Tax";
    private static final String TRANS_SPLIT4_ACCT_PAYABLE_DESC = "Account Payable";
    private static final String TRANS_MODIFY_USER = "System";

    private static  Context             mContext;
    private static  ArrayList<Order>    mOrderList  = new ArrayList<Order>();
    private static  Order               mOrder = null;
    private static  User                mUser = null;
    private static  Customer            mCustomer = null;
    private final   LayoutInflater      mInflater;
    private static  BigDecimal          mRefundAmount;
    private static  BigDecimal          mVoidAmount;
    public ManageOrderPastOrder_FirstFragment_ListAdapter(Context orderListFragment, User user, ArrayList<Order> orderList){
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
    public void swapItems(ArrayList<Order> orders) {
        this.mOrderList = orders;
        notifyDataSetChanged();
    }
    @Override
    public Order getItem(int pos) {
        return mOrderList.get(pos);
    }
    // Note: The getView wasn't called because getCount() returned zero. The number you return in getCount() is the times the getView() will be called.
    // getView wasn't called because the fragment_menu_order_iteminlist_upcoming wasn't visible in the parents view
    @Override
    public View getView(final int position, View convertView, ViewGroup parent){
        mOrder = getItem(position);
        if (!mOrder.equals(null)) {
            int mCustomerCk = mOrder.getCustomerCk();
            try {
                mCustomer = Customer.getCustomer(mContext, mCustomerCk);
            } catch (ExecutionException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        } else mCustomer = null;
        // Inflate the View for this Order item
        if (convertView == null){
            convertView = mInflater.inflate(R.layout.fragment_manage_order_iteminlist_past, null);
        }
        TextView orderNumber = (TextView) convertView.findViewById(R.id.manage_order_item_txtOrderNumber);
        orderNumber.setText(String.valueOf(mOrder.getOrderCk()));

        final TextView deliveredDate = (TextView) convertView.findViewById(R.id.manage_order_item_txtDeliveredDate);
        Date deliveredDt = mOrder.getOrderDeliveredDt();
        deliveredDate.setText(String.valueOf (Utils.JAVA_SDF_WITH_TIME1.format(deliveredDt)));

        final TextView orderStatus = (TextView) convertView.findViewById(R.id.manage_order_item_txtOrderStatus);
        String orderSts = mOrder.getOrderStatus();
        orderStatus.setText(orderSts);

        final TextView orderCustomer = (TextView) convertView.findViewById(R.id.manage_order_item_txtOrderCustomer);
        //orderCustomer.setText(String.valueOf(mOrder.getCustomerCk()));
        orderCustomer.setText(mCustomer!=null?(mCustomer.getCustomerCk() + "-" + mCustomer.getFirstName().replace("+"," ")
                                                + " " + mCustomer.getLastName().replace("+"," ")):"");

        final TextView orderAddress = (TextView) convertView.findViewById(R.id.manage_order_item_txtOrderAddress);
        String address = mOrder.getOrderDeliveredAddress().replace("+", " ");
        orderAddress.setText(address);

        final TextView orderTotal = (TextView) convertView.findViewById(R.id.manage_order_item_txtOrderTotal);
        orderTotal.setText(String.valueOf(mOrder.getOrderTotalAmt()));

        final Button btnOrderDetails = (Button) convertView.findViewById(R.id.manage_order_item_btnOrderDetails);
        // Cache row position inside the button using `setTag`
        btnOrderDetails.setTag(position);
        btnOrderDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = (Integer) v.getTag();
                gotoOrderDetails(position);
            }
        });

        final Button btnOrderVoid = (Button) convertView.findViewById(R.id.manage_order_item_btnOrderVoid);
        if (orderSts.equals("AUTHORIZED") || orderSts.equals("SUBMITTED_FOR_SETTLEMENT") || orderSts.equals("SETTLEMENT_PENDING")
            //orderSts.equals("AUTHORIZING") || orderSts.equals("PROCESSOR_DECLINED") || orderSts.equals("SETTLEMENT_DECLINED") ||
            //orderSts.equals("FAILED") || orderSts.equals("GATEWAY_REJECTED")
            ){
            btnOrderVoid.setBackgroundTintList(null);
            btnOrderVoid.setEnabled(true);
            btnOrderVoid.setClickable(true);
            btnOrderVoid.setTag(position);
            btnOrderVoid.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = (Integer) view.getTag();
                    voidOrder(position);//Mien Note 3/30/2021: PASSED. //Mien Note 09/01/2022: PASSED on physical device
                }
            });
        } else {
            btnOrderVoid.setBackgroundTintList(mContext.getResources().getColorStateList(R.color.FMSBackgroundColor));
            btnOrderVoid.setEnabled(false);
            btnOrderVoid.setClickable(false);
        }
        //Note Mien 02/13/2021: The Settling and settled status was updated by braintree, we don't have an event to update it back to FMS
        //Therefore this case is barely happening, need thoughts

        //Boolean isOrderRefunded = payment.getBrainTreeIsRefunded();
        final Button btnOrderRefund = (Button) convertView.findViewById(R.id.manage_order_item_btnOrderRefund);
        if ((orderSts.equals("SETTLING") || orderSts.equals("SETTLED") && !isOrderRefunded(mOrder))){
            btnOrderRefund.setBackgroundTintList(null);
            btnOrderRefund.setEnabled(true);
            btnOrderRefund.setClickable(true);
            btnOrderRefund.setTag(position);
            btnOrderRefund.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = (Integer) view.getTag();
                    refundOrder(position);//Mien Note 3/30/2021: PASSED. Mien Note 09/01/2022: PASSED on physical device
                }
            });
        } else {
            btnOrderRefund.setBackgroundTintList(mContext.getResources().getColorStateList(R.color.FMSBackgroundColor));
            btnOrderRefund.setEnabled(false);
            btnOrderRefund.setClickable(false);
        }

        return convertView;
    }
    private void gotoOrderDetails(int position){
        Order order = getItem(position);
        mOrder      = order;//Save order to the global variable for later use
        mUser       = readUser(mOrder.getCustomerCk());//Save user to the global variable for later use
        FragmentTransaction trans;
        trans = ((AppCompatActivity)mContext).getSupportFragmentManager().beginTransaction();
        trans.replace(R.id.activity_manage_orders_past_root, ManageOrderPastOrder_SecondFragment.newInstance(mContext, order));
        trans.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        trans.addToBackStack(null);
        trans.commit();
    }
    private void voidOrder(int position){
        Order order = getItem(position);
        mOrder      = order;//Save order to the global variable for later use
        mUser       = readUser(mOrder.getCustomerCk());//Save user to the global variable for later use
        VoidPaymentImp voidPaymentImp = new VoidPaymentImp(mContext, mUser.getUserId());
        voidPaymentImp.voidPayment(order);
    }
    private void refundOrder(int position){
        Order order = getItem(position);
        mOrder      = order;//Save order to the global variable for later use
        mUser       = readUser(mOrder.getCustomerCk());//Save user to the global variable for later use

        try {
            mCustomer = Customer.getCustomer(mContext, mOrder.getCustomerCk());
        } catch (ExecutionException|InterruptedException e) {
            e.printStackTrace();
        }
        //1. Checking if the order was already refunded (will be performed at backend)
        //2. If the order was not refunded, run BrainTreeWS.refundTransaction which includes PaymentCRUD.updatePayment to update the current payment which is being refunded to isRefunded = true.
        // The new created payment to refund the current payment has isRefunded = NULL
        //The new payment for the new order will have isRefunded = false
        BrainTree_RefundPaymentAsync brainTreeRefundPaymentAsync = new BrainTree_RefundPaymentAsync(mContext,
                                                                                                    mUser.getUserId(),
                                                                                                    String.valueOf(order.getCustomerCk()),
                                                                                                    String.valueOf(order.getOrderCk()));
        brainTreeRefundPaymentAsync.delegate = this;
        AlertDialogFragment mAlertDialog = new AlertDialogFragment();
        mAlertDialog.getConfirmDialog(mContext, "Finish Order", REFUND_ORDER_CONFIRMATION,
                "YES", "NO", false, new AlertInterface() {
            public void positiveMethod(DialogInterface dialog, int id) {
                //Invoke the BrainTree to finish the payment transaction
                //Check if the transaction is still AUTHORIZED.
                brainTreeRefundPaymentAsync.execute();
            }
            public void negativeMethod(DialogInterface dialog, int id) {
                dialog.dismiss();
            }
        });
    }
    @Override
    public void processBraintreeRefundPaymentFinish(String result){
        JSONObject json = null;
        try {
            json = new JSONObject(result);//When the refund is successful, the result carries the entire transaction object from BrainTree
            if (json.getBoolean("status")) {
                String paymentTransactionDetails = json.get("object").toString();
                JSONObject jsonPaymentTransactionDetails = new JSONObject(paymentTransactionDetails);
                String amount = jsonPaymentTransactionDetails.getString("amount");
                mRefundAmount = new BigDecimal(amount,MathContext.DECIMAL64);
                informUser(REFUND_ORDER_PAYMENT_SUBMITTED);
                //Note Mien 2021/3/18: When refunding, braintree creates a new transaction_id, insert this new transaction_id to FMS
                //The old transaction_id which has status of Settled in FMS is left as it is.
                //As soon as there is a payment(transaction_id) inserted, it needs to reconcile with accounting transaction too. Therefore insert relevant transaction and transaction split records
                insertPayment(paymentTransactionDetails, mUser, mOrder, "REFUND");
                Transaction transaction = new Transaction(mOrder.getOrderCk(),
                                                mUser.getUserCk(),
                                                mOrder.getCustomerCk(),
                                                TRANS_TYPE_ID_REFUND,//5=Refund
                                                ACCOUNT_CK_RECEIVABLE,//2=AccountReceivable
                                                Utils.CURRENT_JAVA_DT,
                                                TRANS_DESC,
                                                TRANS_DATA,
                                                TRANS_SPLIT_DELETED,
                                                TRANS_MODIFY_USER);
                ArrayList<Transaction> transList = new ArrayList<>();
                transList.add(transaction);
                SaveTransactionsAsync saveTransactionsAsync;
                try {
                    saveTransactionsAsync = new SaveTransactionsAsync(mContext, mUser.getUserId());
                    saveTransactionsAsync.delegate = this;
                    saveTransactionsAsync.execute(transList);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
            else {
                informUser(json.get("error_msg").toString());//When the refund has false status, the result carries the actual message returned from backend,
                //inform user that the transaction submission is: errMsg or noCustomer (error_msg: Only Settled or Settling transactions can be refunded. The transaction status is SUBMITTED_FOR_SETTLEMENT","tag":"braintree_refund","status":false})
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    @Override
    public void processSaveTransactionsFinish(String result) {
        //If the transaction is saved successfully, 'result'  = TransactionCk
        int refundTransactionCk                         = Integer.valueOf(result);
        ArrayList<Transaction>  invoiceTransactionList  = new ArrayList<Transaction>();
        Transaction             invoiceTransaction      = new Transaction();
        int                     invoiceTransactionCk    = -1;
        int                     invoiceCustCk           = -1;
        Boolean                 isInvoiceTransactionList;
        BigDecimal              generalIncome           = null;
        BigDecimal              artistFee               = null;
        BigDecimal              tax                     = null;
        BigDecimal              accountReceivable;
        //Transaction Split is considered JOURNAL (Another system calls this POSTING)
        if (refundTransactionCk > 0) {//The refund transaction was saved successfully, Mien Note 03/06/2022: PASSED
            invoiceTransactionList  = getInvoiceTransaction(mOrder.getOrderCk(), mOrder.getCustomerCk(), mUser.getUserCk(),TRANS_TYPE_ID_INVOICE);
            if(!invoiceTransactionList.isEmpty()) {//MIEN 3/30/2021: PASSED
                isInvoiceTransactionList = true;//There is a relevant Invoice for the Refund transactionCk
                invoiceTransaction       = invoiceTransactionList.get(0);
                invoiceTransactionCk     = invoiceTransaction.getTransactionCk();
                invoiceCustCk            = invoiceTransaction.getCustomerCk();

                ArrayList<TransactionSplit> invoiceTransactionSplitList = getInvoiceTransactionSplits(invoiceTransactionCk);
                //Mien NOTE 3/28/2021: invoiceTransactionSplitList is supposed to return 4 records
                TransactionSplit invoiceAccountReceivableRec   = invoiceTransactionSplitList.get(0);
                TransactionSplit invoiceArtistFeeRec           = invoiceTransactionSplitList.get(1);
                TransactionSplit invoiceGeneralIncomeRec       = invoiceTransactionSplitList.get(2);
                TransactionSplit invoiceTaxRec                 = invoiceTransactionSplitList.get(3);
                generalIncome                                  = invoiceGeneralIncomeRec.getTransactionSplitAmt().negate();
                artistFee                                      = invoiceArtistFeeRec.getTransactionSplitAmt().negate();
                tax                                            = invoiceTaxRec.getTransactionSplitAmt().negate();
                accountReceivable                              = mRefundAmount;
            }
            else{//MIEN 3/27/2021: PASSED
                isInvoiceTransactionList = false;//There is NOT any relevant Invoice for the Refund transactionCk
            }
            //3. Save refund transaction splits. //MIEN 9/01/2022: PASSED on physical device
            saveRefundTransactionSplit(refundTransactionCk, isInvoiceTransactionList, mRefundAmount, artistFee, generalIncome, tax);

            //4. Save a record to TRRX table
            saveRefundTransactionRelation(refundTransactionCk, invoiceTransactionCk);

            //5. Mien 6/16/2021: Integrate with Stripe to refund.
            //Refund the charges
            //Reverve Transfer ArtistFee (get from Artist connected account, back to the platform’s available balance)
            //Reverve Transfer Tax       (get from Tax connected account, back to the platform’s available balance)
            //Reverse Transfer General Income (get from General Income connected account, includes Braintree fee, Stripe fee, FMS NET income)
            //Mien Note 03/05/2022: PASSED. //MIEN 9/01/2022: PASSED on physical device
            try {
                String reversveResult = stripe_ReverseInvoiceTransactionSplit(invoiceTransactionCk, mUser.getUserId(), invoiceCustCk, mOrder.getOrderCk(), isInvoiceTransactionList, mRefundAmount, artistFee, generalIncome, tax);
            } catch (JSONException e) {
                e.printStackTrace();
            }

        }//The refund transaction was saved successfully
        else{
            informUser(REFUND_ORDER_PAYMENT_ERROR);
        }

    }
    @Override
    public void processSaveTransactionSplitsFinish(String result) {

    }
    private void informUser(String msg){
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setMessage(msg)
                .setCancelable(false)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.dismiss();
                    }
                });
        AlertDialog alert = builder.create();
        alert.show();
    }
    private void insertPayment(String paymentTransactionDetails, User user, Order order, String voidOrRefundFlag){
        String otherDetails = null;
        try {
            if (voidOrRefundFlag == "VOID")
                otherDetails = VOID_ORDER_COMMENTS;
            else if (voidOrRefundFlag == "REFUND")
                otherDetails = REFUND_ORDER_COMMENTS;
            SavePaymentAsync savePaymentAsync = null;
            savePaymentAsync = new SavePaymentAsync(mContext, user.getUserId(), order.getOrderCk(), order.getCustomerCk(), paymentTransactionDetails, otherDetails);
            savePaymentAsync.execute();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
    private User readUser(int customerCk){
        User user = new User();
        LoadCustomerAsync_ByCustomerCk loadCustomerAsyncByCk = new LoadCustomerAsync_ByCustomerCk(mContext);
        LoadUserAsync_ByUserId loadUserAsync_byUserId = new LoadUserAsync_ByUserId();
        try {
            Customer customer = loadCustomerAsyncByCk.execute(customerCk).get();
            user = loadUserAsync_byUserId.execute(customer.getUserId()).get();
        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return user;
    }
    private ArrayList<Transaction> getInvoiceTransaction(int orderCk, int customerCk, int userCk, int transactionType){
        ArrayList<Transaction> list = new ArrayList<>();
        LoadTransactionAsync loadTransactionAsync = new LoadTransactionAsync(mContext, orderCk, customerCk, userCk, transactionType);
        try {
            list = loadTransactionAsync.execute().get();
        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return list;
    }
    private ArrayList<TransactionSplit> getInvoiceTransactionSplits(int transactionCk){
        ArrayList<TransactionSplit> list = new ArrayList<>();
        LoadTransactionSplitAsync loadTransactionSplitAsync = new LoadTransactionSplitAsync(mContext, transactionCk);
        try {
            list = loadTransactionSplitAsync.execute().get();
        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        return list;
    }
    private void saveRefundTransactionSplit(int refundTransactionCk, Boolean isInvoiceTransactionList,
                                            BigDecimal mRefundAmount, BigDecimal artistFee, BigDecimal generalIncome, BigDecimal tax){
        ArrayList<TransactionSplit> refundTransactionSplitList = new ArrayList<>();
        //SaveTransactionSplitsAsync_OLD saveTransactionSplitsAsyncOLD;
        SaveTransactionSplitsAsync saveTransactionSplitsAsync;
        if(isInvoiceTransactionList){//There is a relevant Invoice for the Refund transactionCk. Once there is an Invoice, the artistFee, generalIncome, tax is NOT NULL
            TransactionSplit refundTransactionSplit0 = new TransactionSplit(0,
                    refundTransactionCk,//TransactionCk
                    ACCOUNT_CK_RECEIVABLE,//2(Account Receivable)
                    Utils.CURRENT_SQL_DT,
                    TRANS_SPLIT0_ACCT_RECEIVABLE_DESC,//"Account Receivable”
                    TRANS_SPLIT_QUANTITY,
                    mRefundAmount.negate(),
                    mRefundAmount.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)).negate(),
                    mRefundAmount.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)).negate(),
                    TRANS_SPLIT_DELETED,
                    TRANS_MODIFY_USER);

            TransactionSplit refundTransactionSplit1 = new TransactionSplit(1,
                    refundTransactionCk,//TransactionCk
                    ACCOUNT_CK_ARTIST_PAYABLE,//4(Artist Payable)
                    Utils.CURRENT_SQL_DT,
                    TRANS_SPLIT1_ARTIST_FEE_DESC,//"Artist Payable"
                    TRANS_SPLIT_QUANTITY,
                    artistFee,
                    artistFee.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)),
                    artistFee.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)),
                    TRANS_SPLIT_DELETED,
                    TRANS_MODIFY_USER);

            TransactionSplit refundTransactionSplit2 = new TransactionSplit(2,
                    refundTransactionCk,//TransactionCk
                    ACCOUNT_CK_INCOME,//6(Income)
                    Utils.CURRENT_SQL_DT,
                    TRANS_SPLIT2_INCOME_DESC,//"Income"
                    TRANS_SPLIT_QUANTITY,
                    generalIncome,
                    generalIncome.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)),
                    generalIncome.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)),
                    TRANS_SPLIT_DELETED,
                    TRANS_MODIFY_USER);

            TransactionSplit refundTransactionSplit3 = new TransactionSplit(3,
                    refundTransactionCk,//TransactionCk
                    ACCOUNT_CK_TAX,//5(Tax)
                    Utils.CURRENT_SQL_DT,
                    TRANS_SPLIT3_TAX_DESC,//"Tax"
                    TRANS_SPLIT_QUANTITY,
                    tax,
                    tax.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)),
                    tax.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)),
                    TRANS_SPLIT_DELETED,
                    TRANS_MODIFY_USER);

            refundTransactionSplitList.add(refundTransactionSplit0);
            refundTransactionSplitList.add(refundTransactionSplit1);
            refundTransactionSplitList.add(refundTransactionSplit2);
            refundTransactionSplitList.add(refundTransactionSplit3);

        }
        else{//invoiceTransactionList==null//MIEN 3/27/2021: PASSED
            //Insert new refund
            TransactionSplit refundTransactionSplit0 = new TransactionSplit(0,
                    refundTransactionCk,//TransactionCk
                    ACCOUNT_CK_RECEIVABLE,//2(Account Receivable)
                    Utils.CURRENT_SQL_DT,
                    TRANS_SPLIT0_ACCT_RECEIVABLE_DESC,//"Account Receivable”
                    TRANS_SPLIT_QUANTITY,
                    mRefundAmount.negate(),
                    mRefundAmount.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)).negate(),
                    mRefundAmount.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)).negate(),
                    TRANS_SPLIT_DELETED,
                    TRANS_MODIFY_USER);
            System.out.println("refundTransactionSplit0: " + refundTransactionSplit0);
            TransactionSplit refundTransactionSplit1 = new TransactionSplit(1,
                    refundTransactionCk,//TransactionCk
                    ACCOUNT_CK_PAYABLE,//4(Account Payable)
                    Utils.CURRENT_SQL_DT,
                    TRANS_SPLIT4_ACCT_PAYABLE_DESC,//"Account Payable”
                    TRANS_SPLIT_QUANTITY,
                    mRefundAmount,
                    mRefundAmount.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)),
                    mRefundAmount.multiply(new BigDecimal(TRANS_SPLIT_QUANTITY, MathContext.DECIMAL64)),
                    TRANS_SPLIT_DELETED,
                    TRANS_MODIFY_USER);
            System.out.println("refundTransactionSplit1: " + refundTransactionSplit1);
            refundTransactionSplitList.add(refundTransactionSplit0);
            refundTransactionSplitList.add(refundTransactionSplit1);
        }
        try {
            //Mien NOTE 3/28/2021: In case saving Trans Splits has error, we can't rollback the saved refund transaction, need a better engine
            //Current state: Once user selects to refund again, as there was the refund transaction inserted, the system will inform that the transaction was refunded before.
            //Mien Note 09/01/2022: Change to new SaveTransactionSplitAsync
            /*
            saveTransactionSplitsAsyncOLD = new SaveTransactionSplitsAsync_OLD(mContext, null, null);
            saveTransactionSplitsAsyncOLD.delegate = this;
            saveTransactionSplitsAsyncOLD.execute(refundTransactionSplitList);
            */
            saveTransactionSplitsAsync = new SaveTransactionSplitsAsync(mContext, mUser, mCustomer);
            saveTransactionSplitsAsync.delegate = this;
            saveTransactionSplitsAsync.execute(refundTransactionSplitList);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private String stripe_ReverseInvoiceTransactionSplit(int invoiceTransactionCk, String userId, int invoiceCustCk, int invoiceOrderCk, Boolean isInvoiceTransactionList, BigDecimal mRefundAmount,
                                                       BigDecimal artistFee, BigDecimal generalIncome, BigDecimal tax) throws JSONException {
        String result = null;
        //HashMap<String, Object> reserveTransferList = new HashMap();
        JSONObject reserveTransferList = new JSONObject();
        if(isInvoiceTransactionList){//If there is a relevant Invoice for the Refund transaction then the artistFee, generalIncome, tax are NOT NULL.
                                    //This condition is always satisfied because if there is NOT a relevant Invoice, the Cancel button isn't enable, subsequently, the Reverse worflow won't happen
            try{
                //HashMap<String, Object> transferReverse0    = new HashMap();
                JSONObject transferReverse0 = new JSONObject();
                int transactionSplitIndex0  = 0;
                //HashMap<String, Object> transferIdIndex0    = new HashMap<>();
                JSONObject transferIdIndex0 = new JSONObject();
                //transferIdIndex0.put("invoiceTransactionCk", invoiceTransactionCk);
                //transferIdIndex0.put("index", transactionSplitIndex0);
                transferIdIndex0.put("invoiceTransactionCk", invoiceTransactionCk);
                transferIdIndex0.put("index", transactionSplitIndex0);
                transferReverse0.put("amount", mRefundAmount);
                transferReverse0.put("transferId", transferIdIndex0);

                //HashMap<String, Object> transferReverse1    = new HashMap();
                JSONObject transferReverse1 = new JSONObject();
                int transactionSplitArtistFee               = 1;
                //HashMap<String, Object> transferIdArtistFee = new HashMap<>();
                JSONObject transferIdArtistFee = new JSONObject();
                transferIdArtistFee.put("invoiceTransactionCk", invoiceTransactionCk);
                transferIdArtistFee.put("index", transactionSplitArtistFee);
                transferReverse1.put("amount", artistFee);
                transferReverse1.put("transferId", transferIdArtistFee);

                //HashMap<String, Object> transferReverse2        = new HashMap();
                JSONObject transferReverse2 = new JSONObject();
                int transactionSplitGeneralIncome               = 2;
                //HashMap<String, Object> transferIdGeneralIncome = new HashMap<>();
                JSONObject transferIdGeneralIncome = new JSONObject();
                transferIdGeneralIncome.put("invoiceTransactionCk", invoiceTransactionCk);
                transferIdGeneralIncome.put("index", transactionSplitGeneralIncome);
                transferReverse2.put("amount", generalIncome);
                transferReverse2.put("transferId", transferIdGeneralIncome);

                //HashMap<String, Object> transferReverse3    = new HashMap();
                JSONObject transferReverse3 = new JSONObject();
                int transactionSplitTax                     = 3;
                //HashMap<String, Object> transferIdTax       = new HashMap<>();
                JSONObject transferIdTax = new JSONObject();
                transferIdTax.put("invoiceTransactionCk", invoiceTransactionCk);
                transferIdTax.put("index", transactionSplitTax);
                transferReverse3.put("amount", tax);
                transferReverse3.put("transferId", transferIdTax);

                reserveTransferList.put("userId", userId);
                reserveTransferList.put("custCk", invoiceCustCk);
                reserveTransferList.put("orderCk", invoiceOrderCk);
                reserveTransferList.put("transferGroup", transferReverse0);
                reserveTransferList.put("artist", transferReverse1);
                reserveTransferList.put("platform", transferReverse2);
                reserveTransferList.put("tax", transferReverse3);

                JSONObject reverseTranferAsyncParams = new JSONObject();

                reverseTranferAsyncParams.put("reverseTransfers", reserveTransferList);
                Stripe_ReverseTransferAsync stripe_reverseTransferAsync = new Stripe_ReverseTransferAsync(mContext);
                result = stripe_reverseTransferAsync.execute(reverseTranferAsyncParams.toString()).get();
            } catch(Exception e){
                e.printStackTrace();
            }
        }
        return result;
    }
    private void saveRefundTransactionRelation(int refundTransactionCk, int invoiceTransactionCk){
        int relationCk = 0;
        int insertedTransactionRelation = 0;
        LoadTransactionRelationAsync loadTransactionRelationAsync = new LoadTransactionRelationAsync(mContext);
        SaveRelationAsync saveRelationAsync = new SaveRelationAsync(mContext);
        SaveTransactionRelationAsync saveTransactionRelationAsync;
        try {
            if(invoiceTransactionCk>=0){//If there is a relevant Invoice for the Refund transaction
                relationCk = loadTransactionRelationAsync.execute(invoiceTransactionCk).get();
                if(relationCk<0){//There was NOT a relation established before
                    relationCk = saveRelationAsync.execute().get();
                }
            }
            ArrayList<Integer> param = new ArrayList<>();
            param.add(0,relationCk);
            param.add(1,refundTransactionCk);
            saveTransactionRelationAsync = new SaveTransactionRelationAsync(mContext);
            saveTransactionRelationAsync.execute(param);
        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    //@RequiresApi(api = Build.VERSION_CODES.N)
    private boolean isOrderRefunded(Order orderItem){
        boolean isOrderRefunded = false;
        ArrayList<Payment> paymentList = new ArrayList<>();
        ArrayList<Payment> refundedPaymentList = new ArrayList<>();
        LoadPaymentAsync_ByOrderCk loadPaymentAsyncByOrderCk = new LoadPaymentAsync_ByOrderCk(mContext, orderItem.getCustomerCk(), orderItem.getOrderCk(),"");
        try {
            paymentList = loadPaymentAsyncByOrderCk.execute().get();
        } catch (ExecutionException|InterruptedException e) {
            e.printStackTrace();
        }
        //Mien 08/31/2022: Lamda was added in API level 24 and runtimes below API level 24 don't have that method. The current minSdkVersion is 21
        //We can change minSdkVersion to 24 but this version does not work on some physical devices whose sdk is only 22
        //Change from Lamda to traditional browsing
        /*
        List<Payment> refundedPaymentList = paymentList.stream()
                                                        .filter(payment -> payment.getBrainTreeIsRefunded()==true)
                                                        .collect(Collectors.toList());

        */
        for(Payment payment:paymentList){
            if (payment.getBrainTreeIsRefunded()==true){
                refundedPaymentList.add(payment);
            }
        }
        if (!refundedPaymentList.isEmpty()){
            isOrderRefunded = true;
        }
        System.out.println("Inside ManageOrderPastOrser_ListAdapter, isOrderRefunded: " + isOrderRefunded);
        return isOrderRefunded;
    }
}


