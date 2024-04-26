package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;
import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import java.util.ArrayList;


import DAO.Customer;
import DAO.ProductItem;
import utility.Params;

/**
 * Created by Mien on 6/27/2018.
 */

public class SaveOrderInputsAsync extends AsyncTask<ArrayList<ProductItem>,Void,ArrayList<String>> {
    private static final String URL_SAVE_ORDERINPUTS = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/order/createorderinput?";
    private static final int ORDER_DETAIL_QUANTITY = 1;
    private static final String ORDER_DETAIL_COMMENTS = "ORDER_DETAIL_COMMENTS";
    android.content.Context mContext;
    Customer mCustomer;
    public SaveOrderInputsAsync(Context _mContext){
        mContext = _mContext;
    }
    @Override
    public ArrayList<String> doInBackground(ArrayList<ProductItem>... arrayLists){
        ArrayList<ProductItem> arrayList = arrayLists[0];
        ArrayList<String> resultList = new ArrayList<String>();
        boolean isSuccess;
        String resultString;

        for (int i = 0; i < arrayList.size(); i++) {
            System.out.println("Inside SaveOrderInputsAsync, doInBackground, arrayList at :" + i + ": " + arrayList.get(i));
            isSuccess = false;
            resultString = "";
            ProductItem productItem = arrayList.get(i);
            String finalUrl = this.URL_SAVE_ORDERINPUTS;
            finalUrl += "&productCk=" + productItem.getProductCk();
            finalUrl += "&orderDetailQuantity=" + ORDER_DETAIL_QUANTITY;
            finalUrl += "&orderDetailPrice=" + (productItem.getProductPriceFinal()!=null? productItem.getProductPriceFinal(): 0.0);
            finalUrl += "&orderDetailComments=" + ORDER_DETAIL_COMMENTS;
            System.out.println("Inside SaveOrderInputsAsync, doInBackGround, finalUrl: " + finalUrl);
            try {
                URL url = new URL(finalUrl);
                System.out.println("Inside SaveOrderInputsAsync, doInBackground, inside try, url: " + url);
                HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                httpURLConnection.connect();
                String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
                JSONObject json;
                try {
                    json = new JSONObject(result);
                    if (json.getBoolean("status")) {
                        isSuccess = true;
                        resultString = "You saved order successfully!";
                    } else {
                        isSuccess = false;
                        resultString = json.getString("error_msg");
                    }
                } catch (JSONException e) {
                    isSuccess = false;
                    resultString = "Error Occured [Server's JSON response might be invalid]!";
                    e.printStackTrace();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
            resultList.add(i,resultString);
        }
        return resultList;
    }

    @Override
    public void onPostExecute(ArrayList<String> result){
        super.onPostExecute(result);
        System.out.println("Inside SaveOrderInputsAsync, onPostExecute, result: " + result);
    }
}