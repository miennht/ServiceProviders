package fantasticmassage.com;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import DAO.Transaction;
import DAO.TransactionSplit;
import Implementation.VoidPaymentImp;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import DAO.Artist;
import DAO.Customer;
import DAO.FileItem;
import DAO.Order;
import DAO.OrderDetails;
import DAO.ProductItem;
import DAO.User;
import utility.AndroidFileUtils;
import utility.Params;
import utility.RuntimePermissionUtils;
import utility.Utils;

import static utility.Utils.JAVA_SDF_WITH_TIME;
/**
 * Created by mien.nguyen on 4/4/2017.
 * Updated by mien.nguyen on 8/23/2022
 * Modified by Mien Nguyen on 6/2/2023: Changed from storing/retrieving from a local drive to S3
 */
public class ManageOrderUpcomingOrder_FirstFragment_ListAdapter extends BaseAdapter
                                                    implements BrainTree_SettlePaymentAsyncResponseInterface,
                                                                UpdateOrderAsync_ReturnUpdatedRecResponseInterface,
                                                                SendEmailAsyncResponseInterface{
    private static final String FINISH_ORDER_CONFIRMATION       = "The order will be submitted for payment. Are you sure you want to proceed?";
    private static final String FINISH_ORDER_PAYMENT_SUBMITTED  = "Your order was submitted for payment successfully.";
    private static final String SUBMIT_ORDER_COMMENTS           = "Therapist submitted for settlement.";
    private static final String STRIPE_TRANSFER_INCOMPLETE_MESSAGE = "The fund transfer to one of the accounts is not successful. Please contact Administrator.";
    private static final int TRANS_TYPE_ID_INVOICE = 1;

    private static String EMAIL_RECIPIENTS_ADDRESS              = "";
    private static String EMAIL_SUBJECT                         = "Thank you for your purchase!";
    private static String EMAIL_BODY                            = "Thank you for your order, an email will be sent to you shortly!";

    private static ArrayList<HashMap<String, Bitmap>> EMAIL_ATTACHMENTS = new ArrayList<HashMap<String, Bitmap>>();
    private static Context          mContext;
    private static User             mUser;
    private static FileItem         mArtistFileItem;
    private static ArrayList<Order> mOrderList  = new ArrayList<Order>();
    private static Boolean          mIsArtistRegisteredInStripe;
    private final LayoutInflater    mInflater;
    private static WebView          mWebView;
    private static Order            mOrder;
    private static Artist           mArtist;
    private static Customer         mCustomer;
    //Variables to serve javascript for the selected order
    private static ArrayList<OrderDetails>  mOrderDetailList;
    private static BigDecimal mOrderSubTotalAmt;
    private static BigDecimal mOrderTaxAmt;
    private static BigDecimal mOrderPromotionAmt;
    public ManageOrderUpcomingOrder_FirstFragment_ListAdapter(Context context, User user, FileItem artistFileItem,
                                                              ArrayList<Order> orderList, Boolean isArtistRegisteredInStrip){
        this.mContext           = context;
        this.mInflater          = LayoutInflater.from(context);
        this.mUser              = user;
        this.mArtistFileItem    = artistFileItem;
        this.mOrderList         = orderList;
        this.mIsArtistRegisteredInStripe = isArtistRegisteredInStrip;
    }
    @Override
    public int getCount(){
        if (mOrderList != null)
            return mOrderList.size();
        else
            return 0;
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
    // getView wasn't called because the fragment_menu_order_iteminlist_upcoming wasn't visible in the parent view
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public View getView(final int position, View convertView, ViewGroup parent){
        mOrder = getItem(position);
        Boolean isArtistRegisteredInStrip = mIsArtistRegisteredInStripe;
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
        //Inflate the View for this Order item
        if (convertView == null){
            convertView = mInflater.inflate(R.layout.fragment_manage_order_iteminlist_upcoming, null);
        }
        TextView orderNumber = (TextView) convertView.findViewById(R.id.manage_order_item_txtOrderNumber);
        orderNumber.setText(String.valueOf(mOrder.getOrderCk()));

        final TextView deliveredDate = (TextView) convertView.findViewById(R.id.manage_order_item_txtDeliveredDate);
        Date deliveredDt = mOrder.getOrderDeliveredDt();
        deliveredDate.setText(String.valueOf (Utils.JAVA_SDF_WITH_TIME1.format(deliveredDt)));

        final TextView orderStatus = (TextView) convertView.findViewById(R.id.manage_order_item_txtOrderStatus);
        String orderSts = mOrder.getOrderStatus();
        orderStatus.setText(orderSts);
        //Note Mien 12/25/2020: Need to get customer name which can be derived from customerCk - research Lamda
        final TextView orderCustomer = (TextView) convertView.findViewById(R.id.manage_order_item_txtOrderCustomer);
        //orderCustomer.setText(String.valueOf(mOrder.getCustomerCk()));
        orderCustomer.setText(mCustomer!=null?(String.valueOf(mCustomer.getCustomerCk()) + "-" + mCustomer.getFirstName().replace("+"," ")
                                                +" " + mCustomer.getLastName().replace("+"," ")) :"");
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
        //mWebView is invisible in GUI
        //MIEN NOTE 2/28/2021: webview needs to be invisible, otherwise it causes the Fatal signal 11 (SIGSEGV), code 1, fault addr ERROR
        //Read this: https://stackoverflow.com/questions/17840521/android-fatal-signal-11-sigsegv-at-0x636f7d89-code-1-how-can-it-be-tracked
        mWebView = (WebView) convertView.findViewById(R.id.webView1);
        //EMAIL_ORDER_BANNER = mContext.getString(R.string.fms_email_banner_image_name);
        //Enable the Finish button if the Order Status is AUTHORIZED, AUTHORIZED_EXPIRED
        //Enable the Void button if the Order Status is "AUTHORIZING", "SETTLEMENT_PENDING", "PROCESSOR_DECLINED"
        //"SUBMITTED_FOR_SETTLEMENT", "SETTLEMENT_DECLINED", "FAILED", "GATEWAY_REJECTED",
        //MIEN NOTE 03/05/2022: Need an alert or email to remind Therapist to finish his service so that payment is settled. UNDER CONSTRUCTION
        //MIEN NOTE 10/16/2022: Prevent Therapist to finish an order if he has NOT had a Stripe account
        final Button btnOrderFinish = (Button) convertView.findViewById(R.id.manage_order_item_btnOrderFinish);
        if ((orderSts.equals("AUTHORIZED") || orderSts.equals("AUTHORIZED_EXPIRED"))
            && (Utils.isTimeToFinishOrder(String.valueOf (JAVA_SDF_WITH_TIME.format(deliveredDt)), JAVA_SDF_WITH_TIME.format(new Date())))
            && isArtistRegisteredInStrip==true) {
            btnOrderFinish.setBackgroundTintList(null);
            btnOrderFinish.setVisibility(View.VISIBLE);
            btnOrderFinish.setEnabled(true);
            btnOrderFinish.setClickable(true);
            btnOrderFinish.setTag(position);
            btnOrderFinish.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = (Integer) v.getTag();
                    finishOrder(position);//Mien Note 3/30/2021: PASSED. Mien Note 8/30/2022: PASSED on physical device.
                }
            });
        } else {
            btnOrderFinish.setBackgroundTintList(mContext.getResources().getColorStateList(R.color.FMSBackgroundColor));
            btnOrderFinish.setVisibility(View.VISIBLE);
            btnOrderFinish.setEnabled(false);
            btnOrderFinish.setClickable(false);
        }
        //Mien Note 3/17/2021: Since order has NOT been Submitted for Settlement, it does not need to update payment or transaction, just need to update order status
        //Mien Note 4/7/2021: BrainTree doesn't have a status of CANCELED so we treat this flow as VOID. Cancel Order = Void Order
        final Button btnOrderCancel = (Button) convertView.findViewById(R.id.manage_order_item_btnOrderCancel);
        Date orderedDt = mOrder.getOrderPlacedDt();
        if (orderSts.equals("AUTHORIZED") &&
                !Utils.isTimeout(String.valueOf (JAVA_SDF_WITH_TIME.format(orderedDt)), JAVA_SDF_WITH_TIME.format(new Date()))) {
            btnOrderCancel.setBackgroundTintList(null);
            btnOrderCancel.setVisibility(View.VISIBLE);
            btnOrderCancel.setEnabled(true);
            btnOrderCancel.setClickable(true);
            btnOrderCancel.setTag(position);
            btnOrderCancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = (Integer) v.getTag();
                    cancelOrder(position);//Mien Note 3/30/2021: PASSED
                }
            });
        } else {
            btnOrderCancel.setBackgroundTintList(mContext.getResources().getColorStateList(R.color.FMSBackgroundColor));
            btnOrderCancel.setVisibility(View.VISIBLE);
            btnOrderCancel.setEnabled(false);
            btnOrderCancel.setClickable(false);
        }
        return convertView;
    }

    private void gotoOrderDetails(int position){
        Order order = getItem(position);
        FragmentTransaction trans;
        trans = ((AppCompatActivity)mContext).getSupportFragmentManager().beginTransaction();
        trans.replace(R.id.activity_manage_orders_upcoming_root, ManageOrderUpcomingOrder_SecondFragment.newInstance(mContext, order));
        trans.setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN);
        trans.addToBackStack(null);
        trans.commit();
    }
    //MIEN NOTE 03/05/2022: In case Therapist didn't finish the order on time, there is an error, needs investigation.
    private void finishOrder(int position){
        mOrder = getItem(position);
        //Invoke the BrainTree to finish the payment transaction
        //Check if the transaction is still AUTHORIZED.
        BrainTree_SettlePaymentAsync brainTreeSettlePaymentAsync = new BrainTree_SettlePaymentAsync(mContext,
                mUser.getUserId(),
                String.valueOf(mOrder.getCustomerCk()),
                String.valueOf(mOrder.getOrderCk()),
                String.valueOf(mOrder.getOrderTotalAmt()));
        brainTreeSettlePaymentAsync.delegate = this;
        AlertDialogFragment mAlertDialog = new AlertDialogFragment();
        mAlertDialog.getConfirmDialog(mContext, "Finish Order",
                FINISH_ORDER_CONFIRMATION,
                "YES", "NO", false, new AlertInterface() {
                    public void positiveMethod(DialogInterface dialog, int id) {
                        brainTreeSettlePaymentAsync.execute();
                    }
                    public void negativeMethod(DialogInterface dialog, int id) {
                        dialog.dismiss();
                    }
            });
    }
    @Override
    public void processSettlePaymentFinish(String result){
        //result holds transaction details if successful, otherwise error message
        //Transaction should be SUBMITTED_FOR_SETTLEMENT, Settlement declined,
        //1. Waiting for the transaction to be Settled
        //2. User can VOID the transaction
        JSONObject json = null;
        try {
            json = new JSONObject(result);
            if (json.getBoolean("status")) {
                String paymentTransactionDetails = json.get("object").toString();
                informUser(FINISH_ORDER_PAYMENT_SUBMITTED);//When the submitForSettlement is successful, the result carries the entire transaction object from BrainTree
                //3. Update Order to populate the
                // ACTUAL Delivered Date = TODAY,
                // Order Status = Braintree transaction status (SUBMITTED_FOR_SETTLEMENT)
                //Total Amount, Payment Amount = amount
                //Where BrainTree Transaction Id = transaction_id
                //4. Send email to Artist after updating the Order
                //5. Send email to Customer after updating the Order
                updateOrder_ReturnUpdatedRec(mUser.getUserId(), paymentTransactionDetails);
            }
            else {
                informUser(json.get("error_msg").toString());//When the submitForSettlement has false status, the result carries the actual message returned from backend,
                // inform user that the transaction submission is: errMsg or noCustomer
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
    private void cancelOrder(int position){
        Order order = getItem(position);
        VoidPaymentImp voidPaymentImp = new VoidPaymentImp(mContext, mUser.getUserId());
        voidPaymentImp.voidPayment(order);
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
    private void updateOrder_ReturnUpdatedRec(String userId, String paymentTransactionDetails){
        String brainTreeTransId = null;
        String brainTreeTransStatus = null;
        String brainTreeTransAmount = null;
        String orderComments = null;
        try {
            JSONObject json = new JSONObject(paymentTransactionDetails);
            brainTreeTransId = json.getString("transaction_id");
            brainTreeTransStatus = json.getString("status");
            brainTreeTransAmount = json.getString("amount");
            orderComments = SUBMIT_ORDER_COMMENTS;
        } catch (JSONException e) {
            e.printStackTrace();
        }
        UpdateOrderAsync_ReturnUpdatedRec updateOrderAsync_ReturnUpdatedRec = null;
        updateOrderAsync_ReturnUpdatedRec = new UpdateOrderAsync_ReturnUpdatedRec(mContext,
                                                                        userId,
                                                                        brainTreeTransId,
                                                                        brainTreeTransAmount,
                                                                        brainTreeTransStatus,
                                                                        orderComments);
        updateOrderAsync_ReturnUpdatedRec.delegate = this;
        updateOrderAsync_ReturnUpdatedRec.execute();
    }
    @Override
    public void processUpdateOrderFinish(String result){
        //1. Update Actual delivered date to the mOrder object
        JSONObject json = null;
        try {
            json = new JSONObject(result);
            if (json.getBoolean("status")) {
                JSONArray updatedOrderList = new JSONArray(json.get("error_msg").toString());
                JSONObject updatedOrder = updatedOrderList.getJSONObject(0);
                String actualDeliveredDt = updatedOrder.getString("orderActualDeliveredDt");
                Date javaDt = Utils.JAVA_SDF_WITH_TIME2.parse(actualDeliveredDt);
                mOrder.setOrderActualDeliveredDt(javaDt);
            }
            else {
                informUser(json.get("error_msg").toString());
                return;
            }
            //Mien, Note 2/19/2021: the getArtist returns a list of artists, each of which is an association of the userId and productCk.
            //This is the Manage Order feature for a user who is the Therapist/Artist
            //The .get(0) will return the first record in the list, which carries ONE Artist(Customer) object relevant for the UserId
            mArtist = getArtist(mUser.getUserId()).get(0);
            mCustomer = Customer.getCustomer(mContext, mOrder.getCustomerCk());
        } catch (ExecutionException | InterruptedException | JSONException | ParseException e) {
            e.printStackTrace();
        }

        mOrderDetailList    = Order.getOrderDetailsList(mContext, mOrder.getOrderCk());
        mOrderSubTotalAmt   = Order.getOrderSubTotalAmount(mOrderDetailList);
        mOrderTaxAmt        = mOrderSubTotalAmt.multiply(Params.FLAT_PERCENTAGE_TAX).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros();
        mOrderPromotionAmt  = Order.getOrderPromotionAmount(mContext, mOrderDetailList);

        mWebView.getSettings().setJavaScriptEnabled(true);
        mWebView.getSettings().setBuiltInZoomControls(true);
        mWebView.requestFocusFromTouch();
        mWebView.setWebChromeClient(new WebChromeClient());
        mWebView.addJavascriptInterface(this, "AndroidLoader");
        mWebView.addJavascriptInterface(this, "HtmlViewer");
        mWebView.loadUrl(Params.EMAIL_TEMPLATE_ORDER_FINISH);//This method invoke the html file, where the two interface (webConnector and toaster) are invoked.
        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                mWebView.setWebViewClient(null);
                mWebView.loadUrl("javascript:window.HtmlViewer.showHtml('<html>'+document.getElementsByTagName('html')[0].innerHTML+'</html>');");//WORKING
            }
        });
        //2. Integrate with Stripe to Payout, using the "Separate charges and transfers",
        //Use the SOURCE_TRANSACTION parameter to tie a transfer to an existing charge
        //From Stripe:  By using source_transaction, the transfer request succeeds regardless of your available balance and the transfer itself only occurs once the charge’s funds become available.
        //Mien Note 09/09/2022: Consider to move this method to when the therapist click Finish the order.
        ArrayList<Transaction>  invoiceTransactionList  = new ArrayList<Transaction>();
        Transaction             invoiceTransaction      = new Transaction();
        int                     invoiceTransactionCk    = -1;
        Boolean                 isInvoiceTransactionList;
        BigDecimal              generalIncome           = null;
        BigDecimal              artistFee               = null;
        BigDecimal              tax                     = null;
        BigDecimal              accountReceivable       = null;
        //Transaction Split is considered JOURNAL (Another system calls this POSTING)
        invoiceTransactionList = getInvoiceTransaction(mOrder.getOrderCk(), mOrder.getCustomerCk(), mUser.getUserCk(), TRANS_TYPE_ID_INVOICE);
        if (!invoiceTransactionList.isEmpty()) {//MIEN 3/30/2021: PASSED
            isInvoiceTransactionList = true;//There is a relevant Invoice for the Refund transactionCk
            invoiceTransaction = invoiceTransactionList.get(0);
            invoiceTransactionCk = invoiceTransaction.getTransactionCk();

            ArrayList<TransactionSplit> invoiceTransactionSplitList = getInvoiceTransactionSplits(invoiceTransactionCk);
            //Mien NOTE 3/28/2021: invoiceTransactionSplitList is supposed to return 4 records
            TransactionSplit invoiceAccountReceivableRec = invoiceTransactionSplitList.get(0);
            TransactionSplit invoiceArtistFeeRec = invoiceTransactionSplitList.get(1);
            TransactionSplit invoiceGeneralIncomeRec = invoiceTransactionSplitList.get(2);
            TransactionSplit invoiceTaxRec = invoiceTransactionSplitList.get(3);
            generalIncome = invoiceGeneralIncomeRec.getTransactionSplitAmt().negate();
            artistFee = invoiceArtistFeeRec.getTransactionSplitAmt().negate();
            tax = invoiceTaxRec.getTransactionSplitAmt().negate();
            accountReceivable = invoiceAccountReceivableRec.getTransactionSplitAmt();
            String transferResult = stripe_TransferToTransactionSplit(mOrder.getOrderCk(), invoiceTransactionCk, accountReceivable, artistFee, generalIncome, tax);
            try {
                JSONObject jsonTransferResult = new JSONObject(transferResult);
                if(!jsonTransferResult.getBoolean("status")){
                    System.out.println("Inside ManageOrderUpcomingOrder, jsonTransferResult.getBoolean(status): " + jsonTransferResult.getBoolean("status"));
                    Toast.makeText(mContext,jsonTransferResult.getString("error_msg")/*STRIPE_TRANSFER_INCOMPLETE_MESSAGE*/, Toast.LENGTH_LONG).show();//Mien 10/06/2022: PASSEDD
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else {//MIEN 3/27/2021: PASSED
            isInvoiceTransactionList = false;//There is NOT any relevant Invoice for the Refund transactionCk
        }
    }
    @SuppressLint("JavascriptInterface")
    @JavascriptInterface
    public void showHtml(final String message){//NEED the final tag here
        //Mien Note 12/31/2019: NEED to add the "<![CDATA"
        EMAIL_BODY = "<![CDATA" + message;
        //loadBannerArtistPhotoAndSendEmail(mArtist, mArtistFileItem);
        //Check permission to populate banner and artist image
        Map<String, String> mapImages = new HashMap<String, String>();
        if (mContext.checkCallingOrSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE")== PackageManager.PERMISSION_GRANTED){
            if (!AndroidFileUtils.isExternalStorageReadOnly() && AndroidFileUtils.isExternalStorageWritable()) {
                mapImages = populateBannerAndArtistImage(mArtistFileItem);
                sendEmail(mapImages, mArtist, mCustomer);
            }
        }else {
            //MIEN NOTE 4/27/2021 ISSUE: The call back method in the FirstFragment doesn't work well, causing the email isn't sent out right on user permission grant
            RuntimePermissionUtils.requestWriteExternalStoragePermission(mContext);
        }
    }

    @JavascriptInterface
    public String loadProductsListJson() {
        String orderDetailsJsonArray;
        orderDetailsJsonArray = loadProductsListJson(mOrder.getOrderCk());
        return orderDetailsJsonArray;
    }
    @JavascriptInterface
    public int loadOrderNo() {
        return mOrder.getOrderCk();
    }
    @JavascriptInterface
    public String loadOrderWhereTo() {
        String whereTo = mOrder.getOrderDeliveredAddress();
        whereTo.replace("+", " ");
        return whereTo;
    }
    @JavascriptInterface
    public String loadOrderWhenTo() {
        Date actualDeliveredDt = mOrder.getOrderActualDeliveredDt();
        return String.valueOf (Utils.JAVA_SDF_WITH_TIME1.format(actualDeliveredDt));
    }

    @JavascriptInterface
    public String loadOrderTotal() {
        //Get the order final price amount
        return mOrder.getOrderTotalAmt().toString();
    }

    @JavascriptInterface
    public String loadOrderSubTotal() {
        return mOrderSubTotalAmt.toString();
    }
    @JavascriptInterface
    public String loadOrderPromotion() {
        return mOrderPromotionAmt.toString();
    }
    @JavascriptInterface
    public String loadOrderServiceCharge() {
        return mOrderTaxAmt.toString();
    }
    @JavascriptInterface
    public String loadOrderArtistName() throws ExecutionException, InterruptedException {
        Customer customer = mArtist.getCustomer();
        return customer.getFirstName() + " " + customer.getLastName();
    }

    //Mien Note 3/4/2021: There are many ways to embed an image into the html, either by attachments, or sending imageBase64 directly in the html
    //One of the most efficient ways is to link the image to a location, best to be a server.
    //However, the images here are linked to a local Android device storage, which needs to relocate to a server in the future
    protected Map<String, String> populateBannerAndArtistImage(FileItem artistFileItem){
        Map<String, String> mapImages = new HashMap<String, String>();
        String imageId = "";
        String imagePath = "";
        File fileDir;
        //Populate banner image
        String fileName = Params.EMAIL_BANNER_IMAGE_NAME;//mContext.getString(R.string.fms_email_banner_image_name);
        Bitmap bitmap = BitmapFactory.decodeResource(mContext.getResources(), R.drawable.fms_banner);
        //To access the directory: Download/AndroidSDK built for x86/Picture/FMSImages/
        fileDir = AndroidFileUtils.getAlbumStorageDir(Params.PARAM_FMS_IMAGES_DIR);
        System.out.println("fileDir:" + fileDir);
        imagePath = AndroidFileUtils.writeImage(bitmap, fileDir, fileName);
        System.out.println("imagePath:" + imagePath);
        imageId = Params.EMAIL_BANNER_CID;
        mapImages.put(imageId, imagePath);//This is the banner image

        //Populate Artist photo
        if (artistFileItem != null) {
            fileName = (artistFileItem.getFileCk()) + "." + artistFileItem.getFileExtension();
            byte[] customerPhoto = null;
            //customerPhoto = AndroidFileUtils.getByteArray(artistFileItem, mContext);
            ArrayList<String> params = new ArrayList();
            params.add(0, String.valueOf(artistFileItem.getFileCk()));
            params.add(1, artistFileItem.getFileExtension());
            params.add(2, Params.IMAGE_DIR);
            params.add(3,Params.AWS_S3_BUCKET);
            AWS_LoadFileFromS3BucketAsync aws_loadFileFromS3BucketAsync = new AWS_LoadFileFromS3BucketAsync(mContext);
            //LoadPhotoFileFromServerAsync loadPhotoFileFromServerAsync = new LoadPhotoFileFromServerAsync(mContext);
            try {
                customerPhoto = aws_loadFileFromS3BucketAsync.execute(params).get();
                //customerPhoto = loadPhotoFileFromServerAsync.execute(params).get();
            } catch (ExecutionException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            //Mien NOTE 4/18/2021: Getting the imagePath from backend doesn't work in this case as we are going to attach the image to the email from front-end
            //It needs the imagePath from front-end, this writes artist image to Android storage, which wastes resource but it works, NEED IMPROVEMENT
            fileDir     = AndroidFileUtils.getAlbumStorageDir(Params.PARAM_FMS_IMAGES_DIR);
            imagePath   = AndroidFileUtils.writeImage1(customerPhoto, fileDir, fileName);
        }
        imageId = Params.EMAIL_ARTIST_CID;
        mapImages.put(imageId, imagePath);
        return mapImages;
    }
    protected void sendEmail(Map<String, String> mapImages, Artist artist, Customer customer){
        ArrayList parameter = new ArrayList();
        EMAIL_RECIPIENTS_ADDRESS = artist.getCustomer().getEmail() + "," + customer.getEmail();//Send the same email to both artist and customer
        parameter.add(0, EMAIL_SUBJECT);
        parameter.add(1, EMAIL_BODY);
        parameter.add(2, Params.EMAIL_SENDER_ADDRESS);
        parameter.add(3, EMAIL_RECIPIENTS_ADDRESS);
        parameter.add(4, mapImages);
        //It is better to use matcher to validate the sender address and password before sending emails
        if ((Utility.isNotNull(Params.EMAIL_SENDER_USERNAME) && Utility.isNotNull(Params.EMAIL_SENDER_PASSWORD))) {
            try {
                SendEmailsAsync_WithEmbeddedImages sendEmailsAsyncWithEmbeddedImages = new SendEmailsAsync_WithEmbeddedImages(mContext, Params.EMAIL_SENDER_USERNAME, Params.EMAIL_SENDER_PASSWORD);
                sendEmailsAsyncWithEmbeddedImages.delegate = this;
                sendEmailsAsyncWithEmbeddedImages.execute(parameter);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }
    @Override
    public void processSendEmailFinish(String result){
        System.out.println(result);
    }
    protected List<Artist> getArtist(String userId) throws ExecutionException, InterruptedException {
        List<Artist> artistList = new ArrayList<Artist>();
        LoadArtistsAsync_ByUserId loadArtistsAsyncByUserId = new LoadArtistsAsync_ByUserId(mContext);
        artistList = loadArtistsAsyncByUserId.execute(userId).get();
        return artistList;
    }
    private ProductItem getProduct(int productCk) throws ExecutionException, InterruptedException {
        ProductItem product;
        LoadProductAsync_ByProductCk loadProductAsyncById = new LoadProductAsync_ByProductCk(mContext);
        product = loadProductAsyncById.execute(productCk).get();
        return product;
    }

    private BigDecimal getOrderPromotionAmount(String selectedItems){
        JSONArray jsonArray;
        List<ProductItem> list = null;
        BigDecimal promotionAmt = new BigDecimal(0.0, MathContext.DECIMAL64);
        try {
            jsonArray = new JSONArray(selectedItems);
            list = ProductItem.fromJsonToJava(jsonArray.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        promotionAmt = Order.getOrderPromotionAmount(mContext, list);
        return promotionAmt;
    }

    private String loadProductsListJson(int orderCk) {
        JsonArray orderDetailsJsonArray = new JsonArray();
        ArrayList<OrderDetails> orderDetailsList = null;
        LoadOrderDetailsAsync loadOrderDetailsAsync;
        loadOrderDetailsAsync = new LoadOrderDetailsAsync(mContext);
        try {
            orderDetailsList=loadOrderDetailsAsync.execute(orderCk).get();
            for (OrderDetails orderDetails:orderDetailsList){
                //Get product
                int productCk = orderDetails.getProductCk();
                ProductItem product = getProduct(productCk);
                //Convert orderDetails to JsonObject and add new property
                String orderDetailsString = new Gson().toJson(orderDetails);
                Gson gson = new Gson();
                JsonObject orderDetailsJson  = gson.fromJson(orderDetailsString, JsonObject.class);
                orderDetailsJson.addProperty("productDesc", product.getProductCat()+"/"+product.getProductType()+"/"+
                        product.getProductTypeSup()+"/"+product.getProductDesc());
                //Add new orderDetailsJson back to JsonArray
                orderDetailsJsonArray.add(orderDetailsJson);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }
        return orderDetailsJsonArray.toString();
    }
    private String stripe_TransferToTransactionSplit(int orderCk, int transactionCk, BigDecimal paymentAmt,
                                                     BigDecimal artistIncome, BigDecimal generalIncome, BigDecimal taxAmt) {
        String retVal = null;
        //HashMap<String, Object> chargesTransfers = new HashMap();
        JSONArray chargesTransfers = new JSONArray();
        try{
            //HashMap<String, Object> charge = new HashMap();
            JSONObject charge = new JSONObject();
            charge.put("amount", paymentAmt);
            charge.put("destination", "CHARGE");
            charge.put("index", 0);
            //chargesTransfers.put("charge", charge);
            chargesTransfers.put(charge);

            //HashMap<String, Object> transfer1 = new HashMap();
            JSONObject transfer1 = new JSONObject();
            transfer1.put("amount", artistIncome);
            transfer1.put("destination", mArtist.getCustomer().getCustomerCk());
            transfer1.put("index", 1);
            //chargesTransfers.put("artist", transfer1);
            chargesTransfers.put(transfer1);

            //HashMap<String, Object> transfer2 = new HashMap();
            JSONObject transfer2 = new JSONObject();
            transfer2.put("amount", generalIncome);
            transfer2.put("destination", Params.STRIPE_INCOME_CONNECT_ACCOUNT_CUSTCK);//"PLATFORM");
            transfer2.put("index", 2);
            //chargesTransfers.put("platform", transfer2);
            chargesTransfers.put(transfer2);

            //HashMap<String, Object> transfer3 = new HashMap();
            JSONObject	transfer3 = new JSONObject();
            transfer3.put("amount", taxAmt);
            transfer3.put("destination", Params.STRIPE_TAX_CONNECT_ACCOUNT_CUSTCK);
            transfer3.put("index", 3);
            //chargesTransfers.put("tax", transfer3);
            chargesTransfers.put(transfer3);

            //Integrate with Stripe to Payout, using the "Separate charges and transfers",
            //using the source_transaction parameter to tie a transfer to an existing charge
            JSONObject chargesTranfersAsyncParams = new JSONObject();

            //jsonArrayChargesTransfer = new JSONArray(chargesTransfers.toString());
            chargesTranfersAsyncParams.put("chargesTransfers", chargesTransfers);
            //chargesTranfersAsyncParams.put("chargesTransfers", jsonArrayChargesTransfer);
            chargesTranfersAsyncParams.put("userId", mUser.getUserId());
            chargesTranfersAsyncParams.put("custCk", mCustomer.getCustomerCk());
            chargesTranfersAsyncParams.put("orderCk", orderCk);
            chargesTranfersAsyncParams.put("paymentMethodType", Params.STRIPE_PAYMENT_METHOD_TYPE);
            chargesTranfersAsyncParams.put("currency", Params.STRIPE_CURRENCY);
            chargesTranfersAsyncParams.put("transactionCk", transactionCk);

            Stripe_SeparateChargesTransfersAsync stripe_separateChargesTransfersAsync = new Stripe_SeparateChargesTransfersAsync(mContext);
            retVal = stripe_separateChargesTransfersAsync.execute(chargesTranfersAsyncParams.toString()).get();
        } catch (JSONException | ExecutionException | InterruptedException e){
            e.printStackTrace();
        }
        return retVal;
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
}
