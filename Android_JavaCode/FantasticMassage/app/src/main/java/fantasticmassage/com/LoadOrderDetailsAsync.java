package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.OrderDetails;
import utility.Params;

/**
 * Created by Mien on 8/3/2018.
 */

public class LoadOrderDetailsAsync extends AsyncTask<Integer,Void,ArrayList<OrderDetails>> {
    public static final String URL_LOAD_ORDER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/order/getorderdetails";
    boolean isSuccess   = false;
    String resultString = "";
    android.content.Context mContext;
    public LoadOrderDetailsAsync(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public ArrayList<OrderDetails> doInBackground(Integer... orderCks){
        ArrayList<OrderDetails> orderDetailsList = new ArrayList<>();
        int orderCk = orderCks[0];
        String finalUrl = this.URL_LOAD_ORDER;
        //Promotion parameters
        finalUrl += "?orderck=" + orderCk;
        System.out.println ("LoadOrderDetailsAsync, doInBackground, finalUrl: " + finalUrl);
        try {
            URL url = new URL(finalUrl);
            System.out.println("LoadOrderDetailsAsync, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            System.out.println("LoadOrderDetailsAsync, doInBackground, inside try, result: " + result);
            try {

                JSONArray jsonArr = new JSONArray(result);
                System.out.println("LoadOrderDetailsAsync, doInBackground, inside try jsonArr:" + jsonArr);

                String orderDetails = jsonArr.toString();
                System.out.println("LoadOrderDetailsAsync, doInBackground, inside try orderDetails:" + orderDetails);
                orderDetailsList = (ArrayList<OrderDetails>) OrderDetails.fromJsonToJava(orderDetails);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orderDetailsList;
    }

    @Override
    public void onPostExecute(ArrayList<OrderDetails> orderDetailsList){
        super.onPostExecute(orderDetailsList);
        System.out.println("LoadOrdersAsync, onPostExecute, orderList: " + orderDetailsList);
    }

}