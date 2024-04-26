package fantasticmassage.com;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;

import com.google.gson.Gson;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.ParseException;
import java.util.ArrayList;

import DAO.Customer;
import DAO.TransactionSplit;
import DAO.User;
import utility.Params;

/***
 * Created by mien.nguyen on 08/24/2022.
 ***/

public class SaveTransactionSplitsAsync extends AsyncTask<ArrayList,Void,String> {
    private static final String URL_SAVE_TRANSACTION_SPLIT = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/transaction/createtransactionsplit";
    private static final String TRANSACTION_SPLIT_COMPLETE_MESSAGE = "Transaction details was saved successfully!";
    private static final String TRANSACTION_SPLIT_PROGRESS_MESSAGE = "Your order is being processed, please wait!";
    private static final String TRANSACTION_SPLIT_EXCEPTION_MESSAGE = "Error occured when processing your order, please contact Administrator!";
    android.content.Context mContext;
    ProgressDialog progressDialog;
    User mUser;
    Customer mCustomer;
    public SaveTransactionSplitsAsyncResponseInterface delegate = null;
    public SaveTransactionSplitsAsync(Context _mContext,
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
    @Override
    protected String doInBackground(ArrayList... params){
        String resultString = null;
        String finalUrl = this.URL_SAVE_TRANSACTION_SPLIT;
        ArrayList<TransactionSplit> transactionSplitList = params[0];
        JSONArray jsonArrayTransactionSplitList = new JSONArray();
        JSONObject postData = new JSONObject();
        String postDataStr = null;
        try {
            for (TransactionSplit transactionSplit:transactionSplitList){
                String strTransactionSplit = new Gson().toJson(transactionSplit);
                JSONObject jsonObject = new JSONObject(strTransactionSplit);
                jsonArrayTransactionSplitList.put(jsonObject);
            }
            postData.put("transactionSplitList", jsonArrayTransactionSplitList);
            postData.put("userId", mUser.getUserId());
            postData.put("customerCk", mCustomer.getCustomerCk());
            postDataStr = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + postDataStr;

            URL url = new URL(finalUrl);
            System.out.println("Inside SaveTransactionSplitsAsync, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(postDataStr);
            System.out.println("Inside SaveTransactionSplitsAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json;
            json = new JSONObject(result);
            if (json.getBoolean("status")) {
                resultString = TRANSACTION_SPLIT_COMPLETE_MESSAGE;
            } else {
                resultString = TRANSACTION_SPLIT_EXCEPTION_MESSAGE + json.getString("error_msg");
            }
            dataOutputStream.flush();
            dataOutputStream.close();
        }catch (Exception e) {
            resultString = TRANSACTION_SPLIT_EXCEPTION_MESSAGE;
            e.printStackTrace();
        }
        System.out.println("Inside SaveTransactionSplitsAsync, doInBackground, resultString: " + resultString);
        return resultString;
    }

    @Override
    protected void onPostExecute(String result){
        super.onPostExecute(result);
        delegate.processSaveTransactionSplitsFinish(result);
        progressDialog.dismiss();
    }
}
