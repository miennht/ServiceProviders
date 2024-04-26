package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import DAO.Payment;
import utility.Params;

public class LoadPaymentAsync_ByOrderCk extends AsyncTask<Void,Void, ArrayList<Payment>> {
    public static final String URL_LOAD_PAYMENT = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/payment/getpayments";
    android.content.Context mContext;
    int     mOrderCk;
    int     mCustomerCk;
    String  mPaymentStatus;
    public LoadPaymentAsync_ByOrderCk(Context _mContext, int _mCustomerCk, int _mOrderCk, String _mPaymentStatus) {
        mContext            = _mContext;
        mCustomerCk         = _mCustomerCk;
        mOrderCk            = _mOrderCk;
        mPaymentStatus      = _mPaymentStatus;
    }
    @Override
    public ArrayList<Payment> doInBackground(Void... params){
        ArrayList<Payment> paymentList  = new ArrayList<Payment>();
        String finalUrl                 = this.URL_LOAD_PAYMENT;
        finalUrl                        += "?customerck=" + mCustomerCk + "&orderck=" + mOrderCk + "&paymentBrainTreeTranStatus=" + mPaymentStatus;
        try {
            URL url                             = new URL(finalUrl);
            System.out.println("LoadPaymentAsync, doInBackground, inside try, url:" + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result                       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONArray jsonArr                   = new JSONArray(result);
            String payments                     = jsonArr.toString();
            System.out.println("LoadPaymentAsync, doInBackground, inside try payments:" + payments);
            paymentList                         = (ArrayList<Payment>) Payment.fromJsonToJava(payments);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Inside LoadTransactionAsync, paymentList: " + paymentList);
        return paymentList;
    }

    @Override
    public void onPostExecute(ArrayList<Payment> paymentList){
        super.onPostExecute(paymentList);
    }
}

