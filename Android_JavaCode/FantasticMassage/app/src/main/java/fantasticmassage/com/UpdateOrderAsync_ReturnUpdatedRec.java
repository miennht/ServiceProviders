package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import utility.Params;

public class UpdateOrderAsync_ReturnUpdatedRec extends AsyncTask<String,Void,String> {
    private static final String URL_UPDATE_ORDER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/order/updateorderwithtransactionid_returnupdatedrec";
    public static UpdateOrderAsync_ReturnUpdatedRecResponseInterface delegate = null;
    android.content.Context mContext;
    String      mUserId;
    String      mBrainTreeTransactionId;
    String      mPaymentAmount;
    String      mPaymentStatus;
    String      mOrderComments;

    public UpdateOrderAsync_ReturnUpdatedRec(Context _mContext,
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
        String finalUrl = this.URL_UPDATE_ORDER;
        JSONObject postData = new JSONObject();
        String postDataStr = null;
        try {
            postData.put("userId", mUserId);
            postData.put("brainTreeTransactionId", mBrainTreeTransactionId);
            postData.put("paymentAmount", mPaymentAmount);
            postData.put("orderStatus",mPaymentStatus);
            postData.put("orderComments",mOrderComments);
            postDataStr = URLEncoder.encode(postData.toString(), "UTF-8");

            finalUrl += "/" + postDataStr;
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(postDataStr);
            System.out.println("Inside UpdateOrderAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            resultString = result;
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("UpdateOrderAsync_ReturnUpdatedRec, resultString: " + resultString);
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
        delegate.processUpdateOrderFinish(result);
    }
}
