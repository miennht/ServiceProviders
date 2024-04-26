package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.BrainTree_PaymentMethod;
import utility.Params;

public class BrainTree_GetPaymentMethodAsync extends AsyncTask<Void, Void, ArrayList<BrainTree_PaymentMethod>> {
    private static final String URL_BRAINTREE_GETPAYMENTMETHOD = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/braintree/getpaymentmethods";
    private static Context mContext;
    private static int mCustomerCk;
    public BrainTree_GetPaymentMethodAsync(Context context, int customerCk) {
        mContext                = context;
        mCustomerCk             = customerCk;
    }
    @Override
    protected ArrayList<BrainTree_PaymentMethod> doInBackground(Void... params) {
        ArrayList<BrainTree_PaymentMethod> paymentMethodList  = new ArrayList<BrainTree_PaymentMethod>();
        String finalUrl = this.URL_BRAINTREE_GETPAYMENTMETHOD;
        finalUrl        += "?customerck=" + mCustomerCk;
        try {
            URL url                             = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result                       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONArray jsonArr                   = new JSONArray(result);
            String paymentMethods               = jsonArr.toString();
            paymentMethodList                   = (ArrayList<BrainTree_PaymentMethod>) BrainTree_PaymentMethod.fromJsonToJava(paymentMethods);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Inside BrainTree_GetPaymentMethodAsync, paymentMethodList: " + paymentMethodList);
        return paymentMethodList;
    }
    @Override
    public void onPostExecute(ArrayList<BrainTree_PaymentMethod> list){
        super.onPostExecute(list);
    }
}
