package Implementation;

import android.content.Context;
import android.content.DialogInterface;

import org.json.JSONException;
import org.json.JSONObject;

import DAO.Order;
import androidx.appcompat.app.AlertDialog;
import fantasticmassage.com.AlertDialogFragment;
import fantasticmassage.com.AlertInterface;
import fantasticmassage.com.BrainTree_VoidPaymentAsync;
import fantasticmassage.com.BrainTree_VoidPaymentAsyncResponseInterface;
import fantasticmassage.com.UpdateOrderAsync_ByBraintreeTransaction;

public class VoidPaymentImp implements BrainTree_VoidPaymentAsyncResponseInterface {
    private static final String VOID_ORDER_CONFIRMATION = "The order will be submitted for void. Are you sure you want to proceed?";
    private static final String VOID_ORDER_PAYMENT_SUBMITTED = "Your order was voided.";
    private static final String VOID_ORDER_COMMENTS = "Customer voided the order";
    private static final String REFUND_ORDER_COMMENTS = "Customer refunded the order";
    private static Context mContext;
    private static String  mUserId;
    public VoidPaymentImp(Context _mContext, String _mUserId){
        mContext = _mContext;
        mUserId  = _mUserId;
    }
    public void voidPayment(Order order){
        BrainTree_VoidPaymentAsync brainTreeVoidPaymentAsync = new BrainTree_VoidPaymentAsync(mContext,
                mUserId,
                String.valueOf(order.getCustomerCk()),
                String.valueOf(order.getOrderCk()),
                String.valueOf(order.getOrderTotalAmt()));
        brainTreeVoidPaymentAsync.delegate = this;
        AlertDialogFragment mAlertDialog = new AlertDialogFragment();
        mAlertDialog.getConfirmDialog(mContext, "Finish Order",
                VOID_ORDER_CONFIRMATION,
                "YES", "NO", false, new AlertInterface() {
                    public void positiveMethod(DialogInterface dialog, int id) {
                        brainTreeVoidPaymentAsync.execute();
                    }
                    public void negativeMethod(DialogInterface dialog, int id) {
                        dialog.dismiss();
                    }
                });
    }
    @Override
    public void processVoidPaymentFinish(String result){
        //result holds transaction details if successful, otherwise error message
        //Transaction status should be VOID
        System.out.println("Inside processVoidPaymentFinish, result: " + result);
        JSONObject json = null;
        try {
            json = new JSONObject(result);
            if (json.getBoolean("status")) {
                String paymentTransactionDetails = json.get("object").toString();
                System.out.println ("Inside processVoidPaymentFinish, paymentTransactionDetails: " + paymentTransactionDetails);
                informUser(VOID_ORDER_PAYMENT_SUBMITTED);//When the void is successful, the result carries the entire transaction object from BrainTree
                //3. Update Order to populate
                //ACTUAL Delivered Date = NO UPDATE
                //Order Status = status from Braintree (VOIDED)
                //Total Amount, Payment Amount = amount from Braintree
                //Where BrainTree Transaction Id = transaction_id from Braintree
                updateOrderWithTransactionDetails(mUserId, paymentTransactionDetails,"VOID");
            }
            else {
                informUser(json.get("error_msg").toString());//When the void has false status, the result carries the actual message returned from backend,
                // inform user that the transaction submission is: errMsg or noCustomer
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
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
    private void updateOrderWithTransactionDetails(String userId, String paymentTransactionDetails, String voidOrRefundFlag){
        System.out.println("Inside updateOrder, paymentTransactionDetails: " + paymentTransactionDetails);
        String brainTreeTransId = null;
        String brainTreeTransStatus = null;
        String brainTreeTransAmount = null;
        String orderComments = null;
        try {
            JSONObject json = new JSONObject(paymentTransactionDetails);
            brainTreeTransId = json.getString("transaction_id");
            brainTreeTransStatus = json.getString("status");
            brainTreeTransAmount = json.getString("amount");
            if (voidOrRefundFlag=="VOID")
                orderComments = VOID_ORDER_COMMENTS;
            else if (voidOrRefundFlag=="REFUND")
                orderComments = REFUND_ORDER_COMMENTS;
        } catch (JSONException e) {
            e.printStackTrace();
        }
        System.out.println ("Inside updateOrder, brainTreeTransId: " + brainTreeTransId);
        UpdateOrderAsync_ByBraintreeTransaction updateOrderAsyncWithBraintreeTransaction = null;
        updateOrderAsyncWithBraintreeTransaction = new UpdateOrderAsync_ByBraintreeTransaction(mContext, userId, brainTreeTransId, brainTreeTransAmount, brainTreeTransStatus, orderComments);
        updateOrderAsyncWithBraintreeTransaction.execute();
    }
}
