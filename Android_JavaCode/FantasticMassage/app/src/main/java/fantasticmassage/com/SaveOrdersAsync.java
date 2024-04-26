package fantasticmassage.com;
import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import DAO.Artist;
import DAO.Customer;
import DAO.User;
import utility.Params;
import utility.Utils;

import static utility.Utils.JAVA_SDF_WITH_TIME;

/**
 * Created by mien.nguyen on 10/9/2017.
 */
public class SaveOrdersAsync extends AsyncTask<String,Void,String> {
    public SaveOrdersAsyncResponseInterface delegate = null;
    private static final String URL_SAVE_ORDERWITHDETAILS = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/order/createorderwithdetails";

    SimpleDateFormat df = new SimpleDateFormat("MM-dd-yyyy");
    private static final String ORDER_PAID_DT = "";//"12-31-2099";
    private static final String ORDER_COMMENT = "Customer placed an order.";
    private static final String ORDER_MODIFY_USER = "SYSTEM";
    private static final String ORDER_OTHER_DETAILS = "Customer placed an order.";
    private static final String ORDER_INCOMPLETE_MESSAGE = "Order was not saved. ";
    private static final String ORDER_PARSE_EXCEPTION_MESSAGE = "Error Occured [Server's JSON response might be invalid]!";
    private static final String ORDER_FILENOTFOUND_EXCEPTION_MESSAGE = "Error occured when processing your order, please contact Administrator!";
    android.content.Context mContext;
    User        mUser;
    Customer    mCustomer;
    Artist      mArtist;
    BigDecimal  mPaymentAmount;
    String      mWhereTo;
    String      mWhenTo;
    String      mPaymentInstrumentType;
    String      mPaymentStatus;
    String      mPaymentCreditCard;
    String      mBrainTreeTransactionId;
    String      mBrainTreeTransactionCreatedDt;
    Boolean     mBrainTreeIsRefunded;
    public SaveOrdersAsync(Context _mContext,
                            User    _mUser,
                            Customer _mCustomer,
                            Artist _mArtist,
                            BigDecimal _mPaymentAmount,
                            String _mWhereTo,
                            String _mWhenTo,
                            String _mPaymentInstrumentType,
                            String _mPaymentStatus,
                            String _mPaymentCreditCard,
                            String _mBrainTreeTransactionId,
                            String _mBrainTreeTransactionCreatedDt,
                            Boolean _mBrainTreeIsRefunded) throws ParseException{

        mContext    = _mContext;
        mUser       = _mUser;
        mCustomer   = _mCustomer;
        mArtist     = _mArtist;
        mPaymentAmount = _mPaymentAmount;
        mWhereTo    = _mWhereTo;
        mWhenTo     = _mWhenTo;
        mPaymentInstrumentType  = _mPaymentInstrumentType;
        mPaymentStatus          = _mPaymentStatus;
        mPaymentCreditCard      = _mPaymentCreditCard;
        mBrainTreeTransactionId = _mBrainTreeTransactionId;
        mBrainTreeTransactionCreatedDt = _mBrainTreeTransactionCreatedDt;
        mBrainTreeIsRefunded    = _mBrainTreeIsRefunded;
    }
    @Override
    public String doInBackground(String... productLists){
        String productList = productLists[0];
        String resultString = null;
        String finalUrl = this.URL_SAVE_ORDERWITHDETAILS;
        int orderNo = -100;

        System.out.println("Inside SaveOrdersAsync, doInBackground, productList: " + productList);
        JSONObject postData = new JSONObject();
        String postDataStr = null;
        try {
            JSONArray jsonArrayProductList = new JSONArray(productList);
            JSONObject jsonObjCreditCard = new JSONObject(mPaymentCreditCard);
            postData.put("selectedList", jsonArrayProductList);
            postData.put("cardInfo", jsonObjCreditCard);//a credit card object from Braintree
            postData.put("userId", mUser.getUserId());
            postData.put("customerCk", mCustomer.getCustomerCk());
            postData.put("orderPlacedDt", JAVA_SDF_WITH_TIME.format(new Date()));
            postData.put("orderPlacedAddress", mWhereTo);//customer's selected address. Customer needs to confirm the address when she places
                                                                    //an order. It can be either customer registered address or the new selected address
            postData.put("orderTotalAmt", mPaymentAmount);//paymentAmount, from the OrderPaymentActivity
            postData.put("orderStatus", mPaymentStatus);//AUTHORIZED, this is updated from Braintree after the transaction is authorized, need to design the ORDER_STATUS workflow
            postData.put("orderPaidDt", ORDER_PAID_DT);//null, this will be updated from Braintree when a payment is made
            postData.put("orderDeliveredDt", mWhenTo);//customer's selected schedule, need to allow customer to select the date/time
            postData.put("orderComments", ORDER_COMMENT);//null
            postData.put("modifyOrderUser", mUser.getUserId());//ORDER_MODIFY_USER);
            postData.put("paymentMethod", mPaymentInstrumentType);//CREDIT_CARD, this will be updated from Braintree when a payment is made.

            postData.put("paymentAmount", mPaymentAmount);//paymentAmount, from the OrderPaymentActivity. For now, orderTotalAmt = paymentAmount
            postData.put("otherDetails", ORDER_OTHER_DETAILS);//null
            postData.put("brainTreeTransactionId", mBrainTreeTransactionId);
            postData.put("brainTreeTransactionCreatedDt", mBrainTreeTransactionCreatedDt);
            postData.put("brainTreeIsRefunded", mBrainTreeIsRefunded);

            System.out.println("Inside SaveOrdersAsync, doInBackground, inside try, postData: " + postData);

            postDataStr = URLEncoder.encode(postData.toString().replace("+"," "), "UTF-8");
            System.out.println("Inside SaveOrdersAsync, doInBackground, inside try, postDataStr: " + postDataStr);

            finalUrl += "/" + postDataStr;
            URL url = new URL(finalUrl);
            System.out.println("Inside SaveOrdersAsync, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);

            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(postDataStr);
            System.out.println("Inside SaveOrdersAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json = new JSONObject(result);
            try {
                if (json.getBoolean("status")) {
                    orderNo = json.getInt("value");
                    resultString = Utils.constructJSON("SaveOrderAsync", true, orderNo);
                } else {
                    String errorMsg = json.getString("error_msg");
                    resultString = Utils.constructJSON("SaveOrderAsync", false, ORDER_INCOMPLETE_MESSAGE + errorMsg);
                }
            } catch (JSONException e) {
                resultString = Utils.constructJSON("SaveOrderAsync", false, ORDER_PARSE_EXCEPTION_MESSAGE);
                e.printStackTrace();
            }
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (Exception e) {
            resultString = Utils.constructJSON("SaveOrderAsync", false, ORDER_FILENOTFOUND_EXCEPTION_MESSAGE);
            e.printStackTrace();
        }
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
        delegate.processSaveOrdersFinish(result);
    }
}
