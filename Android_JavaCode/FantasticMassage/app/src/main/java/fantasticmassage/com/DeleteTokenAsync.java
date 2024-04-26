package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import utility.Params;

public class DeleteTokenAsync extends AsyncTask<String,Void, String> {
    public static final String URL_DELETE_TOKEN = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/login/deletetoken";
    private static final String DELETE_EXCEPTION_MESSAGE = "Delete tokens EXCEPTION! Please contact administrator!";
    Context mContext;
    public DeleteTokenAsyncResponseInterface delegate = null;
    public DeleteTokenAsync(Context context){
        mContext = context;
    }
    @Override
    public String doInBackground(String... params){
        String resultString = null;
        String username = params[0];
        String finalUrl = this.URL_DELETE_TOKEN;
        finalUrl += "?userid=" + username;
        try {
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json;
            try {
                json = new JSONObject(result);
                if (json.getBoolean("status")) {
                    resultString = json.getString("error_msg");//error_message in this case contains numbers of tokens deleted
                } else {
                    resultString = DELETE_EXCEPTION_MESSAGE + json.getString("error_msg");
                }
            } catch (JSONException e) {
                resultString = DELETE_EXCEPTION_MESSAGE;
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return resultString;
    }
    @Override
    public void onPostExecute(String result) {
        super.onPostExecute(result);
        delegate.processDeleteTokenFinish(result);
    }
}

