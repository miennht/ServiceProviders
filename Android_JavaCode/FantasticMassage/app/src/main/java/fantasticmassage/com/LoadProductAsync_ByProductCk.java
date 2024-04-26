package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import com.google.gson.Gson;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import DAO.ProductItem;
import utility.Params;

public class LoadProductAsync_ByProductCk extends AsyncTask<Integer, Void, ProductItem> {
    public static final String URL_LOAD_PRODUCT = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/product/getproductdetails";
    android.content.Context mContext;
    public LoadProductAsync_ByProductCk(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public ProductItem doInBackground(Integer... productCks){
        ProductItem product = new ProductItem();
        int productCk = productCks[0];
        String finalUrl = this.URL_LOAD_PRODUCT;
        finalUrl += "?productck=" + productCk;
        try {
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            try {
                JSONObject jsonObject = new JSONObject(result);
                product = new Gson().fromJson(jsonObject.toString(), ProductItem.class);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return product;
    }

    @Override
    public void onPostExecute(ProductItem product){
        super.onPostExecute(product);
    }
}
