package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

import DAO.City;
import DAO.State;
import utility.Params;

/**
 * Created by Mien on 12/31/2017.
 * Updated by Mien on 01/03/2024: Change from GET to POST
 */
public class GetDataForStateSpinnerAsync extends AsyncTask<Integer,Void,ArrayList<State>> {
    private static final String URL_GET_STATE 	= "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/State/GetStates";
    android.content.Context mContext;
    ArrayList<State> mStates;
    Boolean mIsStateSelected;
    String mStateName;
    String mCityName;
    public GetDataForStateSpinnerAsyncResponseInterface delegate = null;
    public GetDataForStateSpinnerAsync(Context _mContext, ArrayList<State> _mStates,
                                       Boolean _mIsStateSelected, String _mStateName, String _mCityName) {
        mContext        = _mContext;
        mStates         = _mStates;
        mIsStateSelected= _mIsStateSelected;
        mStateName      = _mStateName;
        mCityName       = _mCityName;
    }
    public GetDataForStateSpinnerAsync(GetDataForStateSpinnerAsyncResponseInterface asyncResponse,Context _mContext, ArrayList<State> _mStates) {
        delegate = asyncResponse;//Assigning call back interfacethrough constructor
        mContext = _mContext;
        mStates  = _mStates;
    }
    @Override
    public ArrayList<State> doInBackground(Integer... countryIds){
        String finalUrl     = this.URL_GET_STATE;
        int countryId       = countryIds[0];
        JSONObject postData;
        String postDataStr  = null;
        try {
            postData = new JSONObject();
            postData.put("countryId", countryId);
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
            System.out.println("Inside GetDataForStateSpinnerAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result       = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONArray jsonArr   = new JSONArray(result);
            String stateList    = jsonArr.toString();
            mStates = (ArrayList<State>) State.fromJsonToJava_State(stateList);
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (Exception e){
            e.printStackTrace();
        }
        return mStates;

        /*This is for GET method, it WORKS
        int countryIdTemp = countryIds[0];
        stateURL += "?countryid=" + countryIdTemp;
        try {
            URL url = new URL(stateURL);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            try {
                JSONArray jsonArr = new JSONArray(result);
                String stateList = jsonArr.toString();
                mStates = (ArrayList<State>) State.fromJsonToJava_State(stateList);
            } catch (JSONException e) {
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return mStates;
        */
    }

    @Override
    public void onPostExecute(ArrayList<State> result){
        super.onPostExecute(result);
        delegate.setDataForStateSpinner(result, mIsStateSelected, mStateName, mCityName);
    }
}
