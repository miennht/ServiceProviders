package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

import DAO.Payment;
import DAO.TransactionSplit;
import utility.Params;

public class LoadTransactionSplitsAsync_ArtistPayout extends AsyncTask<String,Void, ArrayList<TransactionSplit>> {
    public static final String URL_LOAD_TRAN_SPLITS = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/transaction/gettransactionsplits_artistpayout";
    android.content.Context mContext;
    String  mUserId;
    public LoadTransactionSplitsAsync_ArtistPayout(Context _mContext, String _mUserId) {
        mContext    = _mContext;
        mUserId     = _mUserId;
    }
    @Override
    public ArrayList<TransactionSplit> doInBackground(String... params) {
        ArrayList<TransactionSplit> transactionSplitList  = new ArrayList<TransactionSplit>();
        String dateRange    = params[0];
        System.out.println("Inside LoadTransactionSplitsAsync_ArtistPayout, doInBackground, dateRange: " + dateRange);
        String paymentStatus= params[1];
        System.out.println("Inside LoadTransactionSplitsAsync_ArtistPayout, doInBackground, paymentStatus: " + paymentStatus);
        String finalUrl     = this.URL_LOAD_TRAN_SPLITS;
        JSONObject postData = new JSONObject();
        String postDataStr  = null;
        try {
            JSONArray jsonArrayDateRange    = new JSONArray(dateRange);
            JSONArray jsonArrayPaymentStatus= new JSONArray(paymentStatus);
            postData.put("userId", mUserId);
            postData.put("dateRange", jsonArrayDateRange);
            postData.put("paymentStatus", jsonArrayPaymentStatus);
            postDataStr = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + postDataStr;
            URL url = new URL(finalUrl);
            System.out.println("Inside LoadTransactionSplitsAsync_ArtistPayout, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(postDataStr);
            System.out.println("Inside LoadTransactionSplitsAsync_ArtistPayout, RESPONSE CODE: " + httpURLConnection.getResponseCode());
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            System.out.println("LoadTransactionSplitsAsync_ArtistPayout, doInBackground, result: " + result);

            JSONArray jsonArr   = new JSONArray(result);
            String tranSplits     = jsonArr.toString();
            System.out.println("LoadTransactionSplitsAsync_ArtistPayout, doInBackground, tranSplits:" + tranSplits);
            transactionSplitList         = (ArrayList<TransactionSplit>) TransactionSplit.fromJsonToJava(tranSplits);

            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return transactionSplitList;
    }

    @Override
    public void onPostExecute(ArrayList<TransactionSplit> transactionSplitList){
        super.onPostExecute(transactionSplitList);
    }
}


