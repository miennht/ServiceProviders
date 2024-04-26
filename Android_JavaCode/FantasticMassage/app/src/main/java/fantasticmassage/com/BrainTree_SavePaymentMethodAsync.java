package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import utility.Params;

public class BrainTree_SavePaymentMethodAsync extends AsyncTask<String,Void,String> {
    private static final String URL_BRAINTREE_SAVE_PAYMENT_METHOD = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/paymentmethod/createpaymentmethod";
    private static android.content.Context mContext;
    public BrainTree_SavePaymentMethodAsync(Context _mContext) {
        mContext    = _mContext;
    }
    @Override
    public String doInBackground(String... params){
        String resultString = null;
        String param = params[0];
        JSONObject postData = null;
        try {
            postData = new JSONObject(param);
            String finalUrl = this.URL_BRAINTREE_SAVE_PAYMENT_METHOD;
            finalUrl += "/" + postData;
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            System.out.println("RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            resultString = result;
        } catch (JSONException e) {
            resultString = Params.MSG_JSON_RESPONSE_ERROR;
            e.printStackTrace();
        } catch (Exception e){
            resultString = Params.MSG_NO_RESOURCE_FOUND;
            e.printStackTrace();
        }
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
        //Toast.makeText(mContext, result, Toast.LENGTH_LONG).show();
    }
}
