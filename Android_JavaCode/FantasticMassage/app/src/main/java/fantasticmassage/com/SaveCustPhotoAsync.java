package fantasticmassage.com;
import android.os.AsyncTask;
import android.os.Build;

import org.apache.commons.io.IOUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Base64;

import DAO.Customer;
import DAO.Transaction;
import androidx.annotation.RequiresApi;
import utility.AndroidFileUtils;
import utility.Params;
/**
 * Created by mien.nguyen on 6/18/2017.
 * Updated by mien.nguyen on 9/22/2023: The old GET method causes header encoded error at finalUrl += "&fileimage=" + arrayList.get(Customer.ARR_PHOTO_BITMAP);
 *                                      Update to POST method
 */

public class SaveCustPhotoAsync extends AsyncTask<ArrayList,Void,Integer>{
    public static final String URL_SAVE_PHOTO = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/image/createimage";
    int savedPhotoId    = 0;
    public SaveCustPhotoAsyncResponseInterface delegate = null;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public Integer doInBackground(ArrayList... arrayLists){
        ArrayList arrayList = arrayLists[0];
        System.out.println("Inside SaveCustPhotoAsync, arrayList.get(Customer.ARR_PHOTO_BITMAP): " + arrayList.get(Customer.ARR_PHOTO_BITMAP));
        JSONObject postData = new JSONObject();
        String strPostData = null;
        String finalUrl = this.URL_SAVE_PHOTO;
        try {
            postData.put("filename", arrayList.get(Customer.ARR_FILE_NAME));
            postData.put("fileextension", arrayList.get(Customer.ARR_FILE_EXTENSION));
            postData.put("modifyuser", arrayList.get(Customer.ARR_PHOTO_MODIFY_USER));
            postData.put("fileimage", arrayList.get(Customer.ARR_PHOTO_BITMAP));

            strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + strPostData;

            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(strPostData);
            System.out.println("Inside SaveCustPhotoAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            System.out.println("Inside SaveCustPhotoAsync, result: " + result);
            JSONObject jsonObject = new JSONObject(result);
            savedPhotoId = jsonObject.getInt("value");
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
        /*
        ArrayList arrayList = arrayLists[0];
        System.out.println("Inside SaveCustPhotoAsync, arrayList.get(Customer.ARR_PHOTO_BITMAP): " + arrayList.get(Customer.ARR_PHOTO_BITMAP));
        //byte[] imageBytes = (byte[])arrayList.get(Customer.ARR_PHOTO_BITMAP);
        //String encodedCustomerPhoto = AndroidFileUtils.convertToBase64String(imageBytes);
        //System.out.println("Inside saveCustPhotoAsync, encodedCustomerPhoto: " + encodedCustomerPhoto);
        String finalUrl = this.URL_SAVE_PHOTO;
        finalUrl += "?filename=" + arrayList.get(Customer.ARR_FILE_NAME);
        finalUrl += "&fileextension=" + arrayList.get(Customer.ARR_FILE_EXTENSION);
        finalUrl += "&modifyuser=" + arrayList.get(Customer.ARR_PHOTO_MODIFY_USER);
        finalUrl += "&fileimage=" + arrayList.get(Customer.ARR_PHOTO_BITMAP);
        //finalUrl += "&fileimage=" + encodedCustomerPhoto;
        try {
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "text/plain; charset=UTF-8");
            httpURLConnection.connect();
            System.out.println("Inside SaveCustPhotoAsync, url: " + url);
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            System.out.println("Inside SaveCustPhotoAsync, result: " + result);
            JSONObject jsonObject = new JSONObject(result);
            savedPhotoId = jsonObject.getInt("value");
        } catch (Exception e) {
            e.printStackTrace();
        }
        */
        return savedPhotoId;
    }
    @Override
    public void onPostExecute(Integer result){
        super.onPostExecute(result);
        delegate.processSaveCustPhotoFinish(result);
    }
}
