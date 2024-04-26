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
import utility.Params;

/**
 * Created by Mien on 1/4/2018.
 * Updated by Mien on 12/19/2023: Change from GET to POST
 */
public class GetDataForCitySpinnerAsync extends AsyncTask<Integer,Void,ArrayList<City>> {
    private static final String URL_GET_CITY = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/City/GetCities";
    android.content.Context mContext;
    ArrayList<City> mCities;
    Boolean mIsCitySelected;
    String mCityName;
    public GetDataForCitySpinnerAsyncResponseInterface delegate = null;
    public GetDataForCitySpinnerAsync(Context _mContext, ArrayList<City> _mCities, Boolean _mIsCitySelected, String _mCityName) {
        mContext = _mContext;
        mCities = _mCities;
        mIsCitySelected = _mIsCitySelected;
        mCityName = _mCityName;
    }
    public GetDataForCitySpinnerAsync(GetDataForCitySpinnerAsyncResponseInterface asyncResponse,Context _mContext, ArrayList<City> _mCities) {
        delegate = asyncResponse;//Assigning call back interfacethrough constructor
        mContext = _mContext;
        mCities = _mCities;
    }
    @Override
    public ArrayList<City> doInBackground(Integer... stateIds){
        /*
        int stateIdTemp = stateIds[0];
        StringBuilder finalUrl = new StringBuilder(this.URL_GET_CITY);
        try {
            finalUrl.append("?stateid=");
            finalUrl.append(URLEncoder.encode(String.valueOf(stateIdTemp), "UTF-8"));
            URL url = new URL(finalUrl.toString());
            System.out.println("Inside GetDataForCitySpinner, doInBackground, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            try {
                JSONArray jsonArr = new JSONArray(result);
                String cityList = jsonArr.toString();
                mCities = (ArrayList<City>) City.fromJsonToJava_City(cityList);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mCities;
        */

        String      finalUrl    = this.URL_GET_CITY;
        int         stateId     = stateIds[0];
        JSONObject  postData;
        String      postDataStr = null;
        try {
            postData = new JSONObject();
            postData.put("stateId", stateId);
            postDataStr = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + postDataStr;

            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            //httpURLConnection.setRequestMethod("GET");
            //HTTP GET with body is not supported.
            //The request type is identified automatically depending on the connection.getInputStream() and connection.getOutPutStream().
            //When you call connection.getOutPutStream() the request type is automatically set to POST even if you have explicitly set request type to GET using connection.setRequestMethod("GET").
            //Remember, if you want to send Request parameters in the body, then a POST request is the most appropriate request.
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setDoInput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(postDataStr);
            System.out.println("Inside GetDataForCitySpinnerAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());

            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONArray jsonArr = new JSONArray(result);
            String cityList = jsonArr.toString();
            mCities = (ArrayList<City>) City.fromJsonToJava_City(cityList);
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (Exception e){
            e.printStackTrace();
        }

        return mCities;

    }

    @Override
    public void onPostExecute(ArrayList<City> result){
        super.onPostExecute(result);
        delegate.setDataForCitySpinner(result, mIsCitySelected, mCityName);
    }
}
