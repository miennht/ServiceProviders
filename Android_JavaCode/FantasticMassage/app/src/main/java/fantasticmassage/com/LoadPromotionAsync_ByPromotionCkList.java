package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.Promotion;
import utility.Params;

public class LoadPromotionAsync_ByPromotionCkList extends AsyncTask<ArrayList<Integer>,Void, ArrayList<Promotion>> {
    public static final String URL_LOAD_PRODUCT_PROMOTION = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/promotion/getpromotions_bypromotioncks";
    boolean isSuccess   = false;
    String resultString = "";
    android.content.Context mContext;
    public LoadPromotionAsync_ByPromotionCkList(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public ArrayList<Promotion> doInBackground(ArrayList<Integer>... productCks){
        ArrayList<Promotion> promotionList = new ArrayList<Promotion>();
        ArrayList<Integer> promotionCkList = productCks[0];
        String finalUrl = this.URL_LOAD_PRODUCT_PROMOTION;
        try {
            JSONArray jsonPromotionCkList = new JSONArray(promotionCkList.toString());
            finalUrl += "?promotionCkList=" + jsonPromotionCkList;
            URL url = new URL(finalUrl);
            System.out.println("Inside LoadPromotionAsync_ByPromotionCkList, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            System.out.println("Inside LoadPromotionAsync_ByPromotionCkList, result: " + result);
            JSONArray jsonArr = new JSONArray(result);
            promotionList = (ArrayList<Promotion>) Promotion.fromJsonToJava(jsonArr);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("Inside LoadPromotionAsync_ByPromotionCkList, promotionList: " + promotionList);
        return promotionList;
    }

    @Override
    public void onPostExecute(ArrayList<Promotion> promotionList){
        super.onPostExecute(promotionList);
    }
}