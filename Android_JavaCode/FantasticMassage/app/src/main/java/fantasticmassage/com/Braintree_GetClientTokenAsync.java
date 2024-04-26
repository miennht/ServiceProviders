package fantasticmassage.com;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import utility.Params;

public class Braintree_GetClientTokenAsync extends AsyncTask<String, Void, String>{
    private static final String URL_BRAINTREE_CLIENTTOKEN = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/braintree/client_token";
    android.content.Context mContext;
    ProgressDialog progressDialog;
    public Braintree_GetClientTokenAsync(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        progressDialog = new ProgressDialog(mContext, android.R.style.Theme_DeviceDefault_Dialog);
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Please wait");
        progressDialog.show();
    }

    @Override
    protected String doInBackground(String[] customerIds) {
        String customerId = customerIds[0];
        String token = null;
        String finalUrl="";
        finalUrl = this.URL_BRAINTREE_CLIENTTOKEN;
        finalUrl += "?customerId=" + customerId;
        System.out.println("Inside Braintree_GetClientTokenAsync, finalUrl: " + finalUrl);
        try {
            URL url = new URL(finalUrl);
            System.out.println("Inside Braintree_GetClientTokenAsync, inside try url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            try {
                JSONObject json = new JSONObject(result);
                if (json.getBoolean("status")) {
                    System.out.println("Inside Braintree_GetClientTokenAsync, inside try status is true");
                    //When the status = true, server returns the token which is stored in "error_msg"
                    // since "error_msg" is a string, this can be improved in Utility class in server side ^^
                    token = json.getString("error_msg");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return token;
    }
    @Override
    public void onPostExecute(String token){
        super.onPostExecute(token);
        progressDialog.dismiss();
    }
}
