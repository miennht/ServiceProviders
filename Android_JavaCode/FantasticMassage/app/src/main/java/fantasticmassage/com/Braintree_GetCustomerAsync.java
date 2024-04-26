package fantasticmassage.com;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import utility.Params;

public class Braintree_GetCustomerAsync extends AsyncTask<String, Void, String> {
    private static final String URL_BRAINTREE_GETCUSTOMER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/braintree/getcustomer";
    android.content.Context mContext;
    ProgressDialog progressDialog;
    public Braintree_GetCustomerAsync(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }
    @Override
    protected String doInBackground(String[] customerIds) {
        String customerId = customerIds[0];
        String customer = null;
        String finalUrl = this.URL_BRAINTREE_GETCUSTOMER;
        finalUrl += "?customerId=" + customerId;
        try {
            //finalUrl = URLEncoder.encode(finalUrl, "UTF-8");
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            try {
                JSONObject json = new JSONObject(result);
                if (json.getBoolean("status")) {
                    customer = json.getString("error_msg");
                    System.out.println("Inside Braintree_GetCustomerAsync, doInBackground, customer: " + customer);
                } else customer = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return customer;
    }
    @Override
    public void onPostExecute(String customer){
        super.onPostExecute(customer);
    }
}

