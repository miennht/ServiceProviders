package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;

import java.net.HttpURLConnection;
import java.net.URL;

import utility.Params;

public class Stripe_LoadAccountAsync extends AsyncTask<String, Void, String> {
    public static final String URL_STRIPE_LOAD_ACCOUNT = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/stripe/v1/accounts";
    android.content.Context mContext;
    public Stripe_LoadAccountAsync(Context _mContext) {
        mContext            = _mContext;
    }
    @Override
    public String doInBackground(String... params){
        String accountId = params[0];
        String stripeAccount = null;
        String finalUrl = this.URL_STRIPE_LOAD_ACCOUNT;
        finalUrl += "?accountId=" + accountId;
        try {
            URL url                             = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result                       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            stripeAccount = result;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stripeAccount;
    }

    @Override
    public void onPostExecute(String stripeAccount){
        super.onPostExecute(stripeAccount);
    }
}

