package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.TransactionSplit;
import utility.Params;

public class LoadTransactionSplitAsync extends AsyncTask<Void,Void, ArrayList<TransactionSplit>> {
    public static final String URL_LOAD_TRANSACTION_SPLIT = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/transaction/gettransactionsplits";
    android.content.Context mContext;
    int     mTransactionCk;
    public LoadTransactionSplitAsync(Context _mContext, int _mTransactionCk) {
        mContext            = _mContext;
        mTransactionCk      = _mTransactionCk;
    }
    @Override
    public ArrayList<TransactionSplit> doInBackground(Void... params){
        ArrayList<TransactionSplit> transactionList = new ArrayList<TransactionSplit>();
        String finalUrl = this.URL_LOAD_TRANSACTION_SPLIT;
        finalUrl += "?transactionck=" + mTransactionCk;
        try {
            URL url                             = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result                       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json                     = new JSONObject(result);
            if (json.getBoolean("status")) {
                String transactions = json.getString("error_msg");
                transactionList = (ArrayList<TransactionSplit>) TransactionSplit.fromJsonToJava(transactions);
            }
            else
            {
                transactionList = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Inside LoadTransactionAsyn, transactionList: " + transactionList);
        return transactionList;
    }

    @Override
    public void onPostExecute(ArrayList<TransactionSplit> transactionList){
        super.onPostExecute(transactionList);
    }
}


