package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import utility.Params;

public class BrainTree_RefundPaymentAsync extends AsyncTask<String, Void, String> {
    public BrainTree_RefundPaymentAsyncResponseInterface delegate = null;
    private static final String URL_BRAINTREE_REFUND = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/braintree/refund";
    private android.content.Context mContext;
    private String mUserId;
    private String mCustomerCk;
    private String mOrderCk;
    public BrainTree_RefundPaymentAsync(Context _mContext, String _mUserId, String _mCustomerCk, String _mOrderCk){
        mContext    = _mContext;
        mUserId     = _mUserId;
        mCustomerCk = _mCustomerCk;
        mOrderCk    = _mOrderCk;
    }
    @Override
    public String doInBackground(String... parameters){
        String resultString = null;
        String finalUrl = this.URL_BRAINTREE_REFUND;
        JSONObject postData = new JSONObject();
        String strPostData = null;
        try{
            postData.put("user_id", mUserId);
            postData.put("customer_id", mCustomerCk);
            postData.put("order_id", mOrderCk);
            strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + strPostData;
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(strPostData);
            int responseCode = httpURLConnection.getResponseCode();
            System.out.println("BrainTree_RefundPaymentAsync, RESPONSE CODE: " + responseCode);
            InputStream inputStream;
            if(responseCode >= 200 && responseCode < 400){
                inputStream = httpURLConnection.getInputStream();
            }
            else{
                inputStream = httpURLConnection.getErrorStream();
            }
            String result = IOUtils.toString(inputStream, "UTF-8");
            resultString = result;
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Inside BrainTree_RefundPaymentAsync, resultString: " + resultString);
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
        delegate.processBraintreeRefundPaymentFinish(result);
    }
}


