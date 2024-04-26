package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.ProductItem;
import utility.Params;

/**
 * Created by mien.nguyen on 6/22/2017.
 */

public class SaveProductListPhotoProfileAsync_TOBEDELETED extends AsyncTask<ArrayList<ProductItem>,Void,ArrayList<ProductItem>> {
    private static final String URL_SAVE_PHOTO = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/image/createimage";
    android.content.Context mContext;
    String mUserID;
    public SaveProductPhotoAsyncResponseInterface delegate = null;
    int savedPhotoId    = 0;
    public SaveProductListPhotoProfileAsync_TOBEDELETED(Context _mContext, String _mUserID) {
        mContext = _mContext;
        mUserID = _mUserID;
    }
    @Override
    public ArrayList<ProductItem> doInBackground(ArrayList<ProductItem>... arrayLists) {
        ArrayList<ProductItem> arrayList = arrayLists[0];
        for (int i = 0; i < arrayList.size(); i++) {
            ProductItem productItem = arrayList.get(i);
            if (productItem.getProductPhoto()!=null) {
                String finalUrl = this.URL_SAVE_PHOTO;
                finalUrl += "?filename=" + productItem.getProductPhotoFileName();
                finalUrl += "&fileextension=" + productItem.getProductPhotoFileExtension();
                finalUrl += "&modifyuser=" + mUserID;
                finalUrl += "&fileimage=" + productItem.getProductPhoto();
                System.out.println("finalUrl: " + finalUrl);
                try {
                    URL url = new URL(finalUrl);
                    HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                    httpURLConnection.connect();
                    String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
                    JSONObject jsonObject = new JSONObject(result);
                    savedPhotoId = jsonObject.getInt("value");
                    productItem.setProductPhotoId(savedPhotoId);
                    arrayList.set(i,productItem);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return arrayList;
    }
    @Override
    public void onPostExecute(ArrayList<ProductItem> result){
        super.onPostExecute(result);
        delegate.processSavePhotoFinish(result);
    }
}

