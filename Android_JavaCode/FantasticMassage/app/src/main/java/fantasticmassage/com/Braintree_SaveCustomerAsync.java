package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import utility.Params;

public class Braintree_SaveCustomerAsync extends AsyncTask<String,Void,String> {
    private static final String URL_BRAINTREE_SAVE_CUSTOMER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/braintree/savecustomer";
    android.content.Context mContext;
    public Braintree_SaveCustomerAsync(Context _mContext){
        mContext = _mContext;
    }
    @Override
    public String doInBackground(String... params){
        String result       = null;
        String resultString = null;
        String param        = params[0];
        JSONObject postData = null;
        try {
            postData        = new JSONObject(param);
            String finalUrl = this.URL_BRAINTREE_SAVE_CUSTOMER;
            finalUrl        += "/" + postData;
            URL url         = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            System.out.println("RESPONSE CODE: " + httpURLConnection.getResponseCode());
            result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            System.out.println("Inside Braintree_SaveCustomerAsync, result: " + result);
            resultString = result;
        } catch (JSONException e) {
            resultString = Params.MSG_JSON_RESPONSE_ERROR;
            e.printStackTrace();
        } catch (Exception e){
            resultString = Params.MSG_NO_RESOURCE_FOUND;
            e.printStackTrace();
        }
        System.out.println("Inside Braintree_SaveCustomerAsync, resultString: " + resultString);
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
    }
}

