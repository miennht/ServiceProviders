package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import utility.Params;

public class Stripe_SeparateChargesTransfersAsync extends AsyncTask<String, Void, String> {
    private static final String URL_STRIPE_SEPARATE_CHARGES_TRANSFERS = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/stripe/v1/transfers/createtransfer";
    private android.content.Context mContext;
    public Stripe_SeparateChargesTransfersAsync(Context _mContext){
        mContext = _mContext;
    }
    @Override
    public String doInBackground(String... parameters){
        String resultString = null;
        String finalUrl = this.URL_STRIPE_SEPARATE_CHARGES_TRANSFERS;
        String param = parameters[0];
        JSONObject postData;
        String postDataStr = null;
        try {
            postData = new JSONObject(param);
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
            System.out.println("Inside Stripe_SeparateChargesTransfersAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            resultString = result;
            dataOutputStream.flush();
            dataOutputStream.close();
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
    }
}

