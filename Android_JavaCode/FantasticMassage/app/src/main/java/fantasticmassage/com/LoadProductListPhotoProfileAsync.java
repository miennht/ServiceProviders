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
import java.util.List;

import DAO.FileItem;
import DAO.ProductItem;
import utility.Params;

/**
 * Created by mien.nguyen on 5/11/2017.
 */

public class LoadProductListPhotoProfileAsync extends AsyncTask<List<ProductItem>,Void,List<ProductItem>> {
    private static final String URL_READ_FILE_INFO = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/image/getfileprofile";
    android.content.Context mContext;
    boolean isSuccess   = false;
    String resultString = "";
    public LoadProductsAsync_ByUserIdResponseInterface delegate = null;
    public LoadProductListPhotoProfileAsync(Context _mContext) {
        mContext = _mContext;
    }

    @Override
    public List<ProductItem> doInBackground(List<ProductItem>... productList){
        List<ProductItem> list = productList[0];
        for (int i = 0; i<list.size();i++){
            String finalUrl = this.URL_READ_FILE_INFO;
            JSONObject postData;
            String postDataStr  = null;
            FileItem fileItem = null;
            try {
                postData = new JSONObject();
                postData.put("fileck", list.get(i).getProductPhotoId());
                postDataStr = URLEncoder.encode(postData.toString(), "UTF-8");
                finalUrl += "/" + postDataStr;

                URL url = new URL(finalUrl);
                HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setDoOutput(true);
                httpURLConnection.setDoInput(true);
                DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
                dataOutputStream.writeBytes(postDataStr);
                System.out.println("Inside LoadProductListPhotoProfileAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

                String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
                fileItem = new Gson().fromJson(result, FileItem.class);

                dataOutputStream.flush();
                dataOutputStream.close();
            } catch (JSONException e) {
                e.printStackTrace();
            } catch (Exception e){
                e.printStackTrace();
            }
            list.get(i).setProductPhotoFile(fileItem);
        }
        return list;
        /*This is for GET method, it WORKs
        List<ProductItem> list = productList[0];
        for (int i = 0; i<list.size();i++){
            String finalUrl = this.URL_READ_FILE_INFO;
            FileItem fileItem = null;
            finalUrl += "?fileck=" + list.get(i).getProductPhotoId();
            try {
                URL url = new URL(finalUrl);
                HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                httpURLConnection.connect();
                String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
                fileItem = new Gson().fromJson(result, FileItem.class);
            } catch (Exception e) {
                e.printStackTrace();
            }
            list.get(i).setProductPhotoFile(fileItem);
        }
        return list;
        */
    }

    @Override
    public void onPostExecute(List<ProductItem> productList){
        super.onPostExecute(productList);
        delegate.processLoadProductListPhotoProfileFinish(productList);
    }

}
