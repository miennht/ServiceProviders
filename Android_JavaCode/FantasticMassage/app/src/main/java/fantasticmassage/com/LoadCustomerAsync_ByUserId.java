package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import com.google.gson.Gson;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import DAO.Customer;
import DAO.FileItem;
import utility.Params;

/**
 * Created by mien.nguyen on 07/15/2017.
 * Updated by mien.nguyen on 01/09/2024: Change to POST method
 */

public class LoadCustomerAsync_ByUserId extends AsyncTask<String,Void, Customer> {
    public static final String URL_GET_CUSTOMER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/customer/doregister/getcustomer";
    public LoadCustomerAsyncResponseInterface delegate = null;
    android.content.Context mContext;
    public LoadCustomerAsync_ByUserId(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public Customer doInBackground(String... userIds){
        Customer customer   = new Customer();
        String userId       = userIds[0];
        String finalUrl     = this.URL_GET_CUSTOMER;
        JSONObject postData;
        String postDataStr  = null;
        try {
            postData        = new JSONObject();
            postData.put("username", userId);
            postDataStr     = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + postDataStr;

            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setDoInput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(postDataStr);
            System.out.println("Inside LoadCustomerAsync_ByUserId, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json     = new JSONObject(result);
            System.out.println("Inside LoadCustomerAsync_ByUserId, doInBackground, json: " + json);
            String customerTemp = json.toString();
            System.out.println("Inside LoadCustomerAsync_ByUserId, doInBackground, customerTemp: " + customerTemp);
            customer            = (Customer) (new Gson().fromJson(customerTemp, Customer.class));
            System.out.println("Inside LoadCustomerAsync_ByUserId, doInBackground, returned user from Gson: " + customer);

            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (Exception e){
            e.printStackTrace();
        }
        System.out.println ("Inside LoadCustomerAsync_ByUserId, doInBackground, customer: " + customer);
        return customer;
        /*
        Customer customer = new Customer();
        String userId = userIds[0];
        String finalUrl = this.URL_GET_CUSTOMER;
        finalUrl += "?username=" + userId;
        System.out.println("Inside LoadCustomerAsync_ByUserId, finalUrl: " + finalUrl);
        try {
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");

            JSONObject json = new JSONObject(result);
            System.out.println("Inside LoadCustomerAsync_ByUserId, doInBackground, json: " + json);
            String customerTemp = json.toString();
            System.out.println("Inside LoadCustomerAsync_ByUserId, doInBackground, customerTemp: " + customerTemp);
            customer = (Customer) (new Gson().fromJson(customerTemp, Customer.class));
            System.out.println("Inside LoadCustomerAsync_ByUserId, doInBackground, returned user from Gson: " + customer);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return customer;
        */
    }

    @Override
    public void onPostExecute(Customer customer){
        super.onPostExecute(customer);
        System.out.println("LoadCustomerAsync, onPostExecute, customer: " + customer);
        delegate.processLoadCustomerFinish(customer);
    }

}
