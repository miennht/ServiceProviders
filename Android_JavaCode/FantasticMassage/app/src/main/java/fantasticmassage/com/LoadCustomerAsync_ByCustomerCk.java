package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import com.google.gson.Gson;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import DAO.Customer;
import utility.Params;

public class LoadCustomerAsync_ByCustomerCk extends AsyncTask<Integer,Void, Customer> {
    public static final String URL_GET_CUSTOMER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/customer/doregister/getcustomerbyck";
    android.content.Context mContext;
    public LoadCustomerAsync_ByCustomerCk(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public Customer doInBackground(Integer... custCks){
        Customer customer = new Customer();
        int custCk = custCks[0];
        String finalUrl = this.URL_GET_CUSTOMER;
        finalUrl += "?custck=" + custCk;
        try {
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            try {
                JSONObject json = new JSONObject(result);
                String customerTemp = json.toString();
                customer = (new Gson().fromJson(customerTemp, Customer.class));
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return customer;
    }

    @Override
    public void onPostExecute(Customer customer){
        super.onPostExecute(customer);
    }

}

