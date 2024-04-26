package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import utility.Params;

public class LoadTransactionRelationAsync extends AsyncTask<Integer,Void, Integer> {
    public static final String URL_LOAD_TRANSACTION_RELATION = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/transaction/gettransactionrelation";
    android.content.Context mContext;
    public LoadTransactionRelationAsync(Context _mContext) {
        mContext            = _mContext;
    }
    @Override
    public Integer doInBackground(Integer... params){
        int relationCk = -1;
        int transactionCk = params[0];
        String finalUrl = this.URL_LOAD_TRANSACTION_RELATION;
        finalUrl += "?transactionck=" + transactionCk;
        try {
            URL url                             = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result                       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json                     = new JSONObject(result);
            if (json.getBoolean("status")) {
                relationCk = json.getInt("value");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Inside LoadTransactionRelationAsync, relationCk: " + relationCk);
        return relationCk;
    }

    @Override
    public void onPostExecute(Integer relationCk){
        super.onPostExecute(relationCk);
    }
}


