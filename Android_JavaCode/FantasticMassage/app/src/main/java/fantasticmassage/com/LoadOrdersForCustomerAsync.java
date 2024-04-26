package fantasticmassage.com;
import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.Order;
import utility.Params;

/**
 * Created by mien.nguyen on 11/13/2017.
 */

public class LoadOrdersForCustomerAsync extends AsyncTask<String,Void,ArrayList<Order>> {
    public static final String URL_LOAD_ORDER_UPCOMING = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/order/getcomingorders";
    public static final String URL_LOAD_ORDER_PAST = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/order/getpastorders";
    //private static final String ORDER_UPCOMING = "UPCOMING";
    boolean isSuccess   = false;
    String resultString = "";
    android.content.Context mContext;
    public LoadOrdersForCustomerAsync(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public ArrayList<Order> doInBackground(String... params){
        ArrayList<Order> orderList = new ArrayList<Order>();
        String user = params[0];
        String upcomingOrPast = params[1];
        String finalUrl = null;
        System.out.println ("LoadOrdersAsync, doInBackground, upcomingOrPast: " + upcomingOrPast);
        if (upcomingOrPast.equals("UPCOMING")) {
            finalUrl = this.URL_LOAD_ORDER_UPCOMING;
        }
        if (upcomingOrPast.equals("PAST"))
            finalUrl = this.URL_LOAD_ORDER_PAST;
        //Promotion parameters
        finalUrl += "?userid=" + user;
        System.out.println ("LoadOrdersAsync, doInBackground, finalUrl: " + finalUrl);
        try {
            URL url = new URL(finalUrl);
            System.out.println("LoadOrdersAsync, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            //Note: MienNguyen 07/03/2019 - result is either a json string containing orders or a json string containing status = false (list of orders = null)
            System.out.println("LoadOrdersAsync, doInBackground, result: " + result);
            if (!result.contains("error_msg")) {
                System.out.println("LoadOrdersAsync, doInBackground, inside try, result: " + result);
                try {
                    JSONArray jsonArr = new JSONArray(result);
                    System.out.println("LoadOrdersAsync, doInBackground, inside try jsonArr:" + jsonArr);
                    String orders = jsonArr.toString();
                    System.out.println("LoadOrdersAsync, doInBackground, inside try orders:" + orders);
                    orderList = (ArrayList<Order>) Order.fromJsonToJava(orders);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            else{
                orderList = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            orderList = null;
        }
        System.out.println("LoadOrdersAsync, doInBackground, orderList: " + orderList);
        return orderList;
    }

    @Override
    public void onPostExecute(ArrayList<Order> orderList){
        super.onPostExecute(orderList);
        System.out.println("LoadOrdersAsync, onPostExecute, orderList: " + orderList);
    }

}

