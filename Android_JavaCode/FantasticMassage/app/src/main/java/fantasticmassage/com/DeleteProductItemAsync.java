package fantasticmassage.com;

import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import utility.Params;

/**
 * Created by mien.nguyen on 6/30/2017.
 */

public class DeleteProductItemAsync extends AsyncTask<Integer,Void,String> {
    private static final String URL_DELETE_PRODUCT_ITEM = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/product/deleteproduct";
    boolean isSuccess   = false;
    String resultString = "";
    @Override
    public String doInBackground(Integer... params){
        int productCk = params[0];
        String finalUrl = this.URL_DELETE_PRODUCT_ITEM;
        finalUrl += "?productck=" + productCk;
        System.out.println ("finalUrl: " + finalUrl);
        try {
            System.out.println ("Inside DeleteProductItemAsync, doInBackground, inside try, finalUrl: " + finalUrl);
            URL url = new URL(finalUrl);
            System.out.println ("Inside DeleteProductItemAsync, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json;
            try {
                json = new JSONObject(result);
                if (json.getBoolean("status")) {
                    isSuccess = true;
                    resultString = "You deleted product successfully!";
                } else {
                    isSuccess = false;
                    resultString = json.getString("error_msg");
                }
            } catch (JSONException e) {
                isSuccess = false;
                resultString = "Error Occured [Server's JSON response might be invalid]!";
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
        System.out.println("Inside DeleteProductItemAsync, onPostExecute, result: " + result);
    }
}
