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
import java.util.ArrayList;

import utility.Params;

public class SaveTransactionRelationAsync extends AsyncTask<ArrayList,Void,String> {
    private static final String URL_SAVE_TRANSACTION_RELATION = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/transaction/createtransactionrelation";
    private static final String TRANSACTION_PROGRESS_MESSAGE = "Your order is being processed, please wait!";
    private static final String TRANSACTION_COMPLETE_MESSAGE = "Thank you for your order, an email will be sent to you shortly!";
    private static final String TRANSACTION_PARSE_EXCEPTION_MESSAGE = "Error Occured [Server's JSON response might be invalid]!";
    private static final String TRANSACTION_FILENOTFOUND_EXCEPTION_MESSAGE = "Error occured when processing your order, please contact Administrator!";
    android.content.Context mContext;
    public SaveTransactionRelationAsync(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public String doInBackground(ArrayList... params){
        ArrayList<Integer> param = params[0];
        int relationCk = param.get(0);
        int transactionCk = param.get(1);
        String resultString = null;
        String finalUrl = this.URL_SAVE_TRANSACTION_RELATION;
        JSONObject postData = new JSONObject();
        String strPostData = null;
        try{
            postData.put("relationCk", relationCk);
            postData.put("transactionCk", transactionCk);
            strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + strPostData;

            URL url = new URL(finalUrl);
            System.out.println("Inside SaveTransactionRelationAsync, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(strPostData);

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json;
            json = new JSONObject(result);
            if (json.getBoolean("status")) {
                //resultString = TRANSACTION_COMPLETE_MESSAGE;
                //"value" is holding the TransactionCK, carry TransactionCK for saving TransactionSplits process
                resultString = (String.valueOf(json.getInt("value"))) ;
            } else {
                resultString = TRANSACTION_FILENOTFOUND_EXCEPTION_MESSAGE + json.getString("error_msg");
            }
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (Exception e) {
            resultString = TRANSACTION_FILENOTFOUND_EXCEPTION_MESSAGE;
            e.printStackTrace();
        }
        System.out.println("Inside SaveTransactionRelationAsync, doInBackground, resultString: " + resultString);
        return resultString;
    }

    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
    }
}
