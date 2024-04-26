package fantasticmassage.com;

import android.os.AsyncTask;

import com.google.gson.Gson;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.net.HttpURLConnection;
import java.net.URL;

import DAO.User;
import utility.Params;

/**
 * Created by mien.nguyen on 7/1/2017.
 */

public class LoadUserAsync_ByUserId extends AsyncTask<String,Void, User> {
    public static final String URL_LOAD_USER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/login/getuser";
    @Override
    public User doInBackground(String... userIds){
        User user = null;
        String userId = userIds[0];
        String finalUrl = this.URL_LOAD_USER;
        //Artist Loading criteria
        finalUrl += "?username=" + userId;
        try {
            URL url = new URL(finalUrl);
            System.out.println("Inside SaveCustPhotoAsync, arrayList.get(Customer.ARR_PHOTO_BITMAP): "+ url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            if (Utility.isNotNull(result)) {//If user doesn't exist in the system, result = null
                JSONObject json = new JSONObject(result);
                String userTemp = json.toString();
                user = (User) (new Gson().fromJson(userTemp, User.class));
            }
            else user = null;
        } catch (Exception e) {
            e.printStackTrace();
            user = null;
        }
        return user;
    }

    @Override
    public void onPostExecute(User user){
        super.onPostExecute(user);
    }

}
