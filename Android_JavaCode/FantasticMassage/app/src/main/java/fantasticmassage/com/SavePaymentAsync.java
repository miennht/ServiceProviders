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
import java.text.ParseException;

import utility.Params;

public class SavePaymentAsync extends AsyncTask<String,Void,String> {
    private static final String URL_SAVE_PAYMENT = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/payment/createpayment";
    private static final String PAYMENT_PARSE_EXCEPTION_MESSAGE = "Error Occured [Server's JSON response might be invalid]!";
    private static final String PAYMENT_FILENOTFOUND_EXCEPTION_MESSAGE = "Error occured when processing your payment, please contact Administrator!";
    android.content.Context mContext;
    String  mUserId;
    int     mOrderCk;
    int     mCustomerCk;
    String  mPaymentTransactionDetails;
    String  mOtherDetails;
    public SavePaymentAsync(Context _mContext,
                            String  _mUserId,
                            int     _mOrderCk,
                            int     _mCustomerCk,
                            String  _mPaymentTransactionDetails,
                            String  _mOtherDetails) throws ParseException {
        mContext    = _mContext;
        mUserId     = _mUserId;
        mOrderCk    = _mOrderCk;
        mCustomerCk = _mCustomerCk;
        mPaymentTransactionDetails = _mPaymentTransactionDetails;
        mOtherDetails              = _mOtherDetails;
    }

    @Override
    public String doInBackground(String... params){
        String resultString = null;
        String finalUrl = this.URL_SAVE_PAYMENT;
        JSONObject postData = new JSONObject();
        String strPostData = null;
        try {
            //Mien Note 3/20/2021: Sending the jsonObjPaymentTransactionDetails to server causes error as it couldn't handle the its length, therefore it needs to parse here
            JSONObject jsonObjPaymentTransactionDetails = new JSONObject(mPaymentTransactionDetails);
            System.out.println("Inside SavePaymentAsync, jsonObjPaymentTransactionDetails: " + jsonObjPaymentTransactionDetails);
            postData.put("userId", mUserId);
            postData.put("orderCk", mOrderCk);
            postData.put("customerCk", mCustomerCk);
            postData.put("transactionId", jsonObjPaymentTransactionDetails.getString("transaction_id"));
            postData.put("amount", jsonObjPaymentTransactionDetails.getString("amount"));
            postData.put("status", jsonObjPaymentTransactionDetails.getString("status"));
            postData.put("paymentInstrumentType", jsonObjPaymentTransactionDetails.getString("payment_instrument_type"));
            postData.put("otherDetails", mOtherDetails);
            postData.put("cardInfo", jsonObjPaymentTransactionDetails.getJSONObject("credit_card"));
            strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + strPostData;

            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(strPostData);
            System.out.println("Inside SavePaymentAsync, doInBackground, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json = new JSONObject(result);
            if (json.getBoolean("status")) {
                resultString = (String.valueOf(json.getInt("value"))) ;
            } else {
                resultString = PAYMENT_FILENOTFOUND_EXCEPTION_MESSAGE + json.getString("error_msg");
            }
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (JSONException e) {
            resultString = PAYMENT_PARSE_EXCEPTION_MESSAGE;
            e.printStackTrace();
        } catch (Exception e){
            resultString = PAYMENT_FILENOTFOUND_EXCEPTION_MESSAGE;
            e.printStackTrace();
        }
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
    }
}

