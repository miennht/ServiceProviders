package fantasticmassage.com;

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
import java.util.ArrayList;

import DAO.Payment;
import utility.Params;

/**
 * Created by mien.nguyen on 10/22/2022.
 */
public class LoadPaymentsAsync_ByUserId extends AsyncTask<String,Void, ArrayList<Payment>> {
    public static final String URL_LOAD_PAYMENTS = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/payment/getpaymentsbydatetranstatususerid";
    android.content.Context mContext;
    String  mUserId;
    public LoadPaymentsAsync_ByUserId(Context _mContext, String _mUserId) {
        mContext    = _mContext;
        mUserId     = _mUserId;
    }
    @Override
    public ArrayList<Payment> doInBackground(String... params) {
        ArrayList<Payment> paymentList  = new ArrayList<Payment>();
        String dateRange    = params[0];
        System.out.println("Inside LoadPaymentsAsync_ByUserId, doInBackground, dateRange: " + dateRange);
        String paymentStatus= params[1];
        System.out.println("Inside LoadPaymentsAsync_ByUserId, doInBackground, paymentStatus: " + paymentStatus);
        String finalUrl     = this.URL_LOAD_PAYMENTS;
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
            System.out.println("Inside LoadPaymentsAsync_ByUserId, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(postDataStr);
            System.out.println("Inside LoadPaymentsAsync_ByUserId, RESPONSE CODE: " + httpURLConnection.getResponseCode());
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            System.out.println("LoadPaymentsAsync_ByUserId, doInBackground, result: " + result);

            JSONArray jsonArr   = new JSONArray(result);
            String payments     = jsonArr.toString();
            System.out.println("LoadPaymentsAsync_ByUserId, doInBackground, inside try orders:" + payments);
            paymentList         = (ArrayList<Payment>) Payment.fromJsonToJava(payments);

            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return paymentList;
    }

    @Override
    public void onPostExecute(ArrayList<Payment> paymentList){
        super.onPostExecute(paymentList);
    }
}

