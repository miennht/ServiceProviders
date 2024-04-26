package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import DAO.Promotion;
import utility.Params;

public class LoadPromotionsAsync_ByPromotionCk extends AsyncTask<Integer,Void, List<Promotion>> {
    public static final String URL_LOAD_PRODUCT_PROMOTION = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/promotion/getpromotions";
    boolean isSuccess   = false;
    String resultString = "";
    android.content.Context mContext;
    public LoadPromotionsAsync_ByPromotionCk(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public List<Promotion> doInBackground(Integer... productCks){
        List<Promotion> promotionList = new ArrayList<Promotion>();
        int productCk = productCks[0];
        String finalUrl = this.URL_LOAD_PRODUCT_PROMOTION;
        //Promotion parameters
        finalUrl += "?productck=" + productCk;
        try {
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject jsonObject = new JSONObject(result);
            promotionList = (ArrayList<Promotion>) Promotion.fromJsonToJava(jsonObject.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return promotionList;
    }

    @Override
    public void onPostExecute(List<Promotion> promotionList){
        super.onPostExecute(promotionList);
    }
}