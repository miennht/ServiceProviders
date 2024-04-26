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
import java.text.ParseException;

import utility.Params;

public class SaveArtistPaymentMethodAsync extends AsyncTask<String,Void,String> {
    private static final String URL_SAVE_PAYMENT_METHOD = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/paymentmethod/createpaymentmethod";
    private static android.content.Context mContext;
    public SaveArtistPaymentMethodAsync(Context _mContext) throws ParseException {
        mContext    = _mContext;
    }
    @Override
    public String doInBackground(String... params){
        String resultString = null;
        String finalUrl = this.URL_SAVE_PAYMENT_METHOD;
        String param = params[0];
        JSONObject postData = null;
        String strPostData;
        try {
            postData = new JSONObject(param);
            strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + strPostData;
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(strPostData);
            System.out.println("Inside SaveArtistPaymentMethod, RESPONSE CODE: " + httpURLConnection.getResponseCode());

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
