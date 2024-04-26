package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import com.google.gson.Gson;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

import DAO.FileItem;
import DAO.State;
import utility.Params;

/**
 * Created by mien.nguyen on 7/15/2017.
 */

public class LoadCustPhotoProfileAsync extends AsyncTask<Integer,Void,FileItem> {
    private static final String URL_READ_FILE_INFO = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/image/getfileprofile";
    public LoadCustPhotoProfileAsyncResponseInterface delegate = null;
    Context mContext;
    public LoadCustPhotoProfileAsync(Context _mContext) {
        mContext = _mContext;
    }

    @Override
    public FileItem doInBackground(Integer... fileCks){
        FileItem fileItem = null;
        String finalUrl = this.URL_READ_FILE_INFO;
        int fileCk = fileCks[0];
        JSONObject postData;
        String postDataStr  = null;
        try {
            postData = new JSONObject();
            postData.put("fileck", fileCk);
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
            System.out.println("Inside LoadCustPhotoProfileAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            fileItem = new Gson().fromJson(result, FileItem.class);

            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (Exception e){
            e.printStackTrace();
        }

        System.out.println ("Inside LoadCustPhotoProfileAsync, doInBackground, fileItem: " + fileItem);
        return fileItem;
        /*This is for GET method, it WORKS
        FileItem fileItem = null;
        int fileCk = fileCks[0];
        String finalUrl = this.URL_READ_FILE_INFO;
        finalUrl += "?fileck=" + fileCk;
        try {
            System.out.println ("Inside doInBackground, inside try, finalUrl: " + finalUrl);
            URL url = new URL(finalUrl);
            System.out.println ("Inside doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            fileItem = new Gson().fromJson(result, FileItem.class);
            System.out.println ("Inside doInBackground, inside try, fileItem: " + fileItem);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println ("Inside doInBackground, outside try, fileItem: " + fileItem);
        return fileItem;
        */
    }

    @Override
    public void onPostExecute(FileItem profileImage){
        super.onPostExecute(profileImage);
        delegate.processLoadCustPhotoProfileFinish(profileImage);
        delegate.processLoadArtistPhotoProfileFinish(profileImage);
    }
}

