package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

import utility.Params;

public class BrainTree_SavePaymentAsync extends AsyncTask<ArrayList,Void,String> {
    public BrainTree_SavePaymentAsyncResponseInterface delegate = null;
    private static final String URL_BRAINTREE_CHECKOUT = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/braintree/checkout";
    android.content.Context mContext;
    public BrainTree_SavePaymentAsync(Context _mContext){
        mContext = _mContext;
    }
    @Override
    public String doInBackground(ArrayList... parameters){
        ArrayList   paymentData     = parameters[0];
        String      resultString    = null;
        String      finalUrl        = this.URL_BRAINTREE_CHECKOUT;
        JSONObject  postData        = new JSONObject();
        String      strPostData     = null;
        try{
            postData.put("payment_amount",paymentData.get(0));
            postData.put("payment_method_nonce",paymentData.get(1));
            postData.put("payment_customer_id", paymentData.get(2));
            postData.put("payment_user_id", paymentData.get(3));
            strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + strPostData;

            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(strPostData);
            System.out.println("Inside Braintree_SavePaymentAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            int responseCode = httpURLConnection.getResponseCode();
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
            resultString = Params.MSG_JSON_RESPONSE_ERROR;
            e.printStackTrace();
        }
        return resultString;
    }

    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
        delegate.processSavePaymentFinish(result);
    }
}
