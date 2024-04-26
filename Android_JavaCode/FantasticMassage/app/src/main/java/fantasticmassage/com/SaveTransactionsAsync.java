package fantasticmassage.com;

import android.app.ProgressDialog;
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
import java.util.ArrayList;

import DAO.Transaction;
import utility.Params;

public class SaveTransactionsAsync extends AsyncTask<ArrayList,Void,String> {
    private static final String URL_SAVE_TRANSACTION = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/transaction/createtransaction";
    private static final String TRANSACTION_PROGRESS_MESSAGE = "Your order is being processed, please wait!";
    private static android.content.Context mContext;
    private static String mUserId;
    ProgressDialog progressDialog;
    public SaveTransactionsAsyncResponseInterface delegate = null;
    public SaveTransactionsAsync(Context _mContext, String _mUserId) throws ParseException {
        mContext = _mContext;
        mUserId  = _mUserId;
    }
    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        progressDialog = new ProgressDialog(mContext, android.R.style.Theme_DeviceDefault_Dialog);
        progressDialog.setCancelable(false);
        progressDialog.setMessage(TRANSACTION_PROGRESS_MESSAGE);
        progressDialog.show();
    }
    @Override
    public String doInBackground(ArrayList... params){
        ArrayList<Transaction> param = params[0];
        Transaction transaction = param.get(0);
        String resultString = null;
        JSONObject postData = new JSONObject();
        String strPostData = null;
        String finalUrl = this.URL_SAVE_TRANSACTION;
        try {
            postData.put("userId", mUserId);
            postData.put("orderCk", transaction.getOrderCk());
            postData.put("userCk", transaction.getUserCk());
            postData.put("customerCk", transaction.getCustomerCk());
            postData.put("transactionTypeCk", transaction.getTransactionTypeCk());
            postData.put("accountCk", transaction.getAccountCk());
            postData.put("transactionDt", transaction.getTransactionDt());
            postData.put("transactionDes", transaction.getTransactionDes());
            postData.put("transactionData", transaction.getTransactionData());
            postData.put("transactionDeleted", transaction.getTransactionDeleted());
            postData.put("modifyTranUser", transaction.getModifyTranUser());
            strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + strPostData;

            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(strPostData);
            System.out.println("Inside SaveTransactionAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json;
            json = new JSONObject(result);
            if (json.getBoolean("status")) {
                resultString = (String.valueOf(json.getInt("value"))) ;
            } else {
                resultString = Params.MSG_NO_RESOURCE_FOUND + json.getString("error_msg");
            }
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (JSONException e) {
            resultString = Params.MSG_JSON_RESPONSE_ERROR;
            e.printStackTrace();
        } catch (Exception e) {
            resultString = Params.MSG_NO_RESOURCE_FOUND;
            e.printStackTrace();
        }
        return resultString;
    }

    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
        System.out.println("Inside SaveTransactionsAsync, onPostExecute, result: " + result);
        delegate.processSaveTransactionsFinish(result);
        progressDialog.dismiss();
    }
}
