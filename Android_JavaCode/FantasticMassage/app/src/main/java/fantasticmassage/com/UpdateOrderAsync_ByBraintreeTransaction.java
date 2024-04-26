package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import utility.Params;

/**
 * Created by mien.nguyen on 02/07/2021.
 * Update order status, amount, and actual delivered date when actor chooses to finish the order
 */
public class UpdateOrderAsync_ByBraintreeTransaction extends AsyncTask<String,Void,String> {
    private static final String URL_UPDATE_ORDER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/order/updateorderwithtransactionid";
    private static final String UPDATE_ORDER_COMPLETE_MESSAGE = "The order and payment were updated successfully!";
    private static final String UPDATE_ORDER_INCOMPLETE_MESSAGE = "The order was not updated. ";
    private static final String UPDATE_ORDER_PARSE_EXCEPTION_MESSAGE = "Error Occured [Server's JSON response might be invalid]!";
    private static final String UPDATE_ORDER_FILENOTFOUND_EXCEPTION_MESSAGE = "Error occured when updating your order, please contact Administrator!";
    android.content.Context mContext;
    String      mUserId;
    String      mBrainTreeTransactionId;
    String      mPaymentAmount;
    String      mPaymentStatus;
    String      mOrderComments;

    public UpdateOrderAsync_ByBraintreeTransaction(Context _mContext,
                                                   String _mUserId,
                                                   String _mBrainTreeTransactionId,
                                                   String _mPaymentAmount,
                                                   String _mPaymentStatus,
                                                   String _mOrderComment){
        mContext                = _mContext;
        mUserId                 = _mUserId;
        mBrainTreeTransactionId = _mBrainTreeTransactionId;
        mPaymentAmount          = _mPaymentAmount;
        mPaymentStatus          = _mPaymentStatus;
        mOrderComments          = _mOrderComment;
    }
    @Override
    public String doInBackground(String... strings){
        String resultString = null;
        JSONObject postData = new JSONObject();
        String postDataStr = null;
        try {
            postData.put("userId", mUserId);
            postData.put("brainTreeTransactionId", mBrainTreeTransactionId);
            postData.put("paymentAmount", mPaymentAmount);
            postData.put("orderStatus",mPaymentStatus);
            postData.put("orderComments",mOrderComments);

            postDataStr = URLEncoder.encode(postData.toString(), "UTF-8");

            String finalUrl = this.URL_UPDATE_ORDER;
            finalUrl += "/" + postDataStr;

            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setRequestProperty("Accept", "application/json");
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(postDataStr);
            System.out.println("RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json = new JSONObject(result);
            try {
                if (json.getBoolean("status")) {
                    resultString = UPDATE_ORDER_COMPLETE_MESSAGE;
                } else {
                    resultString = UPDATE_ORDER_INCOMPLETE_MESSAGE + json.getString("error_msg");
                }
            } catch (JSONException e) {
                resultString = UPDATE_ORDER_PARSE_EXCEPTION_MESSAGE;
                e.printStackTrace();
            }
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (Exception e) {
            resultString = UPDATE_ORDER_FILENOTFOUND_EXCEPTION_MESSAGE;
            e.printStackTrace();
        }
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
    }
}
