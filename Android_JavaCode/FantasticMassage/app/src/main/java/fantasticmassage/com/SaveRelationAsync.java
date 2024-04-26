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

public class SaveRelationAsync extends AsyncTask<Void,Void,Integer> {
    private static final String URL_SAVE_TRANSACTION_RELATION = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/transaction/createrelation";
    android.content.Context mContext;
    public SaveRelationAsync(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public Integer doInBackground(Void... params){
        int insertedRec = -1;
        String finalUrl = this.URL_SAVE_TRANSACTION_RELATION;
        try {
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            System.out.println("Inside saveRelationAsync, url: " + url);
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json;
            json = new JSONObject(result);
            if (json.getBoolean("status")) {
                insertedRec = json.getInt("value") ;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Inside saveRelationAsync, insertedRec: " + insertedRec);
        return insertedRec;
    }
    @Override
    public void onPostExecute(Integer result){
        super.onPostExecute(result);
    }
}

