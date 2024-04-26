package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.Transaction;
import utility.Params;

public class LoadTransactionAsync extends AsyncTask<Void,Void, ArrayList<Transaction>> {
    public static final String URL_LOAD_TRANSACTION = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/transaction/gettransactions";
    android.content.Context mContext;
    int     mOrderCk;
    int     mCustomerCk;
    int     mUserCk;
    int     mTransactionType;
    public LoadTransactionAsync(Context _mContext, int _mOrderCk, int _mCustomerCk, int _mUserCk, int _mTransactionType) {
        mContext            = _mContext;
        mOrderCk            = _mOrderCk;
        mCustomerCk         = _mCustomerCk;
        mUserCk             = _mUserCk;
        mTransactionType    = _mTransactionType;
    }
    @Override
    public ArrayList<Transaction> doInBackground(Void... params){
        ArrayList<Transaction> transactionList = new ArrayList<Transaction>();
        String finalUrl = this.URL_LOAD_TRANSACTION;
        finalUrl += "?orderck=" + mOrderCk + "&customerck=" + mCustomerCk + "&userck=" + mUserCk + "&transactiontype=" + mTransactionType;
        try {
            URL url                             = new URL(finalUrl);
            System.out.println("LoadTransactionAsync, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            System.out.println("LoadTransactionAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());
            String result                       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json                     = new JSONObject(result);
            if (json.getBoolean("status")) {
                String transactions = json.getString("error_msg");
                transactionList = (ArrayList<Transaction>) Transaction.fromJsonToJava(transactions);
            }
            else
            {
                transactionList = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Inside LoadTransactionAsync, transactionList: " + transactionList);
        return transactionList;
    }

    @Override
    public void onPostExecute(ArrayList<Transaction> transactionList){
        super.onPostExecute(transactionList);
    }
}

