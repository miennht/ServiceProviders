package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.Stripe_PaymentMethod;
import utility.Params;

public class Stripe_GetArtistPaymentMethodAsync extends AsyncTask<Integer,Void, ArrayList<Stripe_PaymentMethod>> {
    public static final String URL_LOAD_PAYMENT_METHOD = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/paymentmethod/getpaymentmethods";
    android.content.Context mContext;
    public Stripe_GetArtistPaymentMethodAsync(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public ArrayList<Stripe_PaymentMethod> doInBackground(Integer... params){
        int custCk = params[0];
        ArrayList<Stripe_PaymentMethod> stripePaymentMethods = new ArrayList<Stripe_PaymentMethod>();
        String finalUrl = this.URL_LOAD_PAYMENT_METHOD;
        finalUrl += "?customerCk=" + custCk;
        try {
            URL url                             = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result                       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            stripePaymentMethods = (ArrayList<Stripe_PaymentMethod>) Stripe_PaymentMethod.fromJsonToJava(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Inside LoadArtistPaymentMethodAsync, paymentMethods: " + stripePaymentMethods);
        return stripePaymentMethods;
    }

    @Override
    public void onPostExecute(ArrayList<Stripe_PaymentMethod> stripePaymentMethods){
        super.onPostExecute(stripePaymentMethods);
    }
}

