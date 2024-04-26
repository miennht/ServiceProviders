package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONException;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

import DAO.Country;
import utility.Params;

/**
 * Created by Mien on 1/1/2018.
 */

public class GetDataForCountrySpinnerAsync extends AsyncTask<Void,Void,ArrayList<Country>> {
    private static String countryURL = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/Country/GetCountries";
    private static int COUNTRY_ID_USA = 231;
    private Context mContext;
    private ArrayList<Country> mCountries;
    private Boolean mIsCountrySelected;
    private String mCountryName;
    private String mStateName;
    private String mCityName;
    public GetDataForCountrySpinnerAsyncResponseInterface delegate = null;
    public GetDataForCountrySpinnerAsync(Context _mContext, ArrayList<Country> _mCountries,
                                         Boolean _mIsCountrySelected, String _mCountryName, String _mStateName, String _mCityName){
        mContext = _mContext;
        mCountries = _mCountries;
        mIsCountrySelected = _mIsCountrySelected;
        mCountryName = _mCountryName;
        mStateName = _mStateName;
        mCityName = _mCityName;
    }

    @Override
    public ArrayList<Country> doInBackground(Void... params) {
        try {
            URL url = new URL(countryURL);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            try {
                JSONArray jsonArr = new JSONArray(result);
                String countryList = jsonArr.toString();
                mCountries = (ArrayList<Country>) Country.fromJsonToJava_Country(countryList);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return mCountries;
    }

    @Override
    public void onPostExecute(ArrayList<Country> result) {
        super.onPostExecute(result);
        delegate.setDataForCountrySpinner(result, mIsCountrySelected, mCountryName, mStateName, mCityName);
    }
}