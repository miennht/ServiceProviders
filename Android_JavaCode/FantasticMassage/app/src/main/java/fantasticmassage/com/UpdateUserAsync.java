package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONException;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.User;
import utility.Params;

/**
 * Created by mien.nguyen on 9/21/2017.
 */

public class UpdateUserAsync extends AsyncTask<User,Void,ArrayList> {
    public static final String URL_UPDATE_USER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/login/updateuser";
    Context mContext;
    boolean isSuccess;
    String resultString;
    public UpdateUserAsyncResponseInterface delegate = null;
    public UpdateUserAsync(Context context){
        mContext = context;
    }
    @Override
    public ArrayList doInBackground(User... userLists){
        ArrayList<Integer> updatedUserIds = null;
        User user = userLists[0];
        isSuccess = false;
        resultString = "";
        String finalUrl = this.URL_UPDATE_USER;
        finalUrl += "?username=" + user.getUserId();
        finalUrl += "&password=" + user.getPassword();
        finalUrl += "&phone="    + user.getPhone();
        finalUrl += "&category=" + user.getCategory();
        finalUrl += "&desc="     + user.getDescription();
        finalUrl += "&modifyuser=" + user.getUserId();
        System.out.println("Inside UpdateUserAsync, doInBackGround, finalUrl: " + finalUrl);
        try {
            System.out.println("Inside UpdateUserAsync, doInBackground, inside try, finalUrl: " + finalUrl);
            URL url = new URL(finalUrl);
            System.out.println("Inside UpdateUserAsync, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            System.out.println("Inside UpdateUserAsync, doInBackground, inside try, httpURLConnection: ");
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            System.out.println("Inside UpdateUserAsync, doInBackground, inside try, result:  " + result);
            try {
                JSONArray jsonArr = new JSONArray(result);
                String updatedUserCks = jsonArr.toString();
                updatedUserIds = (ArrayList<Integer>) User.fromJsonToJava(updatedUserCks);
                System.out.println("Inside doInBackground, Inside try, updatedUserIds: " + updatedUserIds);
                isSuccess = true;
                resultString = "Updated user Ids list" + updatedUserIds;
            } catch (JSONException e) {
                isSuccess = false;
                resultString = "Error Occured [Server's JSON response might be invalid]!";
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return updatedUserIds;
    }
    @Override
    public void onPostExecute(ArrayList updatedUserIds) {
        super.onPostExecute(updatedUserIds);
        delegate.processUpdateUserFinish(updatedUserIds);
    }

}
