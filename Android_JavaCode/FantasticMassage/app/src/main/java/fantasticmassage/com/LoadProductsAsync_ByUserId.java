package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import DAO.ProductItem;
import utility.Params;

/**
 * Created by mien.nguyen on 5/10/2017.
 */

public class LoadProductsAsync_ByUserId extends AsyncTask<String,Void,List<ProductItem>> {
    public static final String URL_LOAD_PRODUCT = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/product/getproducts";
    public LoadProductsAsync_ByUserIdResponseInterface delegate = null;
    android.content.Context mContext;
    public LoadProductsAsync_ByUserId(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public List<ProductItem> doInBackground(String... users){
        List<ProductItem> productList = new ArrayList<ProductItem>();
        String user = users[0];
        String finalUrl = this.URL_LOAD_PRODUCT;
        finalUrl += "?userid=" + user;
        try {
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            try {
                JSONArray jsonArr = new JSONArray(result);
                String products = jsonArr.toString();
                productList = (ArrayList<ProductItem>) ProductItem.fromJsonToJava(products);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
                e.printStackTrace();
        }
        return productList;
    }

    @Override
    public void onPostExecute(List<ProductItem> productList){
        super.onPostExecute(productList);
        delegate.processLoadProductsFinish(productList);
    }
}
