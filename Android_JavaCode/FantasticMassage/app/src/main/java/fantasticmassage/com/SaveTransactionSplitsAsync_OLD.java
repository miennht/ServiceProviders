package fantasticmassage.com;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.ParseException;
import java.util.ArrayList;

import DAO.Customer;
import DAO.TransactionSplit;
import DAO.User;
import utility.Params;
/*
    Updated by mien.nguyen on 08/23/2022: Encode TransactionSplitName since it has a space, caused "parsing HTTP request header error"
*/
public class SaveTransactionSplitsAsync_OLD extends AsyncTask<ArrayList,Void,String> {
    private static final String URL_SAVE_TRANSACTION_SPLIT = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/transaction/createtransactionsplit_OLD";
    private static final String TRANSACTION_SPLIT_COMPLETE_MESSAGE = "Transaction details was saved successfully!";
    private static final String TRANSACTION_SPLIT_PROGRESS_MESSAGE = "Your order is being processed, please wait!";
    private static final String TRANSACTION_SPLIT_PARSE_EXCEPTION_MESSAGE = "Error Occured [Server's JSON response might be invalid]!";
    private static final String TRANSACTION_SPLIT_FILENOTFOUND_EXCEPTION_MESSAGE = "Error occured when processing your order, please contact Administrator!";
    android.content.Context mContext;
    ProgressDialog  progressDialog;
    User            mUser;
    Customer        mCustomer;
    public SaveTransactionSplitsAsyncResponseInterface delegate = null;
    public SaveTransactionSplitsAsync_OLD(Context _mContext,
                                          User _mUser,
                                          Customer _mCustomer) throws ParseException {
        mContext    = _mContext;
        mUser       = _mUser;
        mCustomer   = _mCustomer;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        progressDialog = new ProgressDialog(mContext, android.R.style.Theme_DeviceDefault_Dialog);
        progressDialog.setCancelable(false);
        progressDialog.setMessage(TRANSACTION_SPLIT_PROGRESS_MESSAGE);
        progressDialog.show();
    }
    //Note: Mien 07/29/2019, input of doInBackground is a list of 3 TransactionSplit,
    //meaning Android strikes the server 3 times to save the 3 Transaction Splits, since the server only save ONE split at a time
    //Instead of doing this, we could do the same way we save Order and OrderDetails
    //meaning Android wraps (1 Transaction and 3 TransactionSlips) and sends to server 1 time.
    @Override
    protected String doInBackground(ArrayList... params){
        String resultString = null;
        String finalUrl = this.URL_SAVE_TRANSACTION_SPLIT;
        ArrayList<TransactionSplit> transactionSplitList = params[0];
        for (TransactionSplit transactionSplit:transactionSplitList) {
            System.out.println("Inside SaveTransactionSplitsAsync, doInBackground, transactionSplitName: " + transactionSplit.getTransactionSplitName());
            System.out.println("Inside SaveTransactionSplitsAsync, doInBackground, transactionSplit: " + transactionSplit);
            try{
                finalUrl += "?transactionSplitIndex=" + transactionSplit.getTransactionSplitIndex();
                finalUrl += "&transactionCk=" + transactionSplit.getTransactionCk();
                finalUrl += "&accountCk=" + transactionSplit.getAccountCk();
                finalUrl += "&transactionSplitDt=" + transactionSplit.getTransactionSplitDt();
                finalUrl += "&transactionSplitName=" + URLEncoder.encode(transactionSplit.getTransactionSplitName(),"UTF-8");
                finalUrl += "&transactionSplitQty=" + transactionSplit.getTransactionSplitQty();
                finalUrl += "&transactionSplitPrice=" + transactionSplit.getTransactionSplitPrice();
                finalUrl += "&transactionSplitNativeAmt=" + transactionSplit.getTransactionSplitNativeAmt();
                finalUrl += "&transactionSplitDeleted=" + transactionSplit.getTransactionSplitDeleted();
                finalUrl += "&modifyUser=" + transactionSplit.getModifyUser();

                URL url = new URL(finalUrl);
                System.out.println("Inside SaveTransactionSplitsAsync, doInBackground, inside try, url: " + url);
                HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                httpURLConnection.connect();
                String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
                System.out.println("Inside SaveTransactionSplitsAsync, doInBackground, inside try, result: " + result);
                JSONObject json;
                json = new JSONObject(result);
                if (json.getBoolean("status")) {
                    resultString = TRANSACTION_SPLIT_COMPLETE_MESSAGE;
                } else {
                    resultString = TRANSACTION_SPLIT_FILENOTFOUND_EXCEPTION_MESSAGE + json.getString("error_msg");
                }
            } catch (Exception e) {
                resultString = TRANSACTION_SPLIT_FILENOTFOUND_EXCEPTION_MESSAGE;
                e.printStackTrace();
            }
            System.out.println("Inside SaveTransactionSplitsAsync, doInBackground, resultString: " + resultString);
        }
        return resultString;
    }
    @Override
    protected void onPostExecute(String result){
        super.onPostExecute(result);
        delegate.processSaveTransactionSplitsFinish(result);
        progressDialog.dismiss();
    }
}
