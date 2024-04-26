package fantasticmassage.com;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.AsyncTask;

import com.google.android.gms.maps.model.LatLng;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import DAO.Customer;
import utility.Params;

/*
 * Author: mien.nguyen
 * Created: 5/29/2017
 * Tested: 08/10/2022 - PASSED
 * Modified: 11/26/2023: Changed from GET to POST
 */

public class SaveCustLatLngAsync_SingleRecord extends AsyncTask<ArrayList,Void,ArrayList>{
    public static final String URL_UPDATE_ADDRESS = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/customer/doregister/customerdetails/modifycustomeraddress";
    public static final String UPDATE_ADDRESS_USER = "SYSTEM";
    public ArtistAsyncResponseInterface delegate = null;
    android.content.Context mContext;
    boolean isSuccess   = false;
    String resultString = "";
    public SaveCustLatLngAsync_SingleRecord(Context _mContext) {
        mContext = _mContext;
    }

    @Override
    public ArrayList doInBackground(ArrayList... params) {
        ArrayList param = params[0];
        ArrayList<Integer> customerList = null;
        System.out.println("Inside SaveCustLatLngAsync_SingleRecord AsyncTask, doInBackground");
        String artistAddress = "" + param.get(Customer.ARR_CUST_ADD1);
        artistAddress += param.get(Customer.ARR_CUST_ADD2) + ", ";
        artistAddress += param.get(Customer.ARR_CUST_CITY) + ", ";
        artistAddress += param.get(Customer.ARR_CUST_STATE) + " ";
        artistAddress += param.get(Customer.ARR_CUST_ZIP) + ", ";
        artistAddress += param.get(Customer.ARR_CUST_COUNTRY);
        if (!artistAddress.equals("")) {
            LatLng latLng = getLatLongFromPlace(artistAddress);
            if (latLng != null) {
                /*
                String finalUrl = this.URL_UPDATE_ADDRESS;
                finalUrl += "?username=" + param.get(Customer.ARR_USER_ID);
                finalUrl += "&address2=" + param.get(Customer.ARR_CUST_ADD2);
                finalUrl += "&address1=" + param.get(Customer.ARR_CUST_ADD1);
                finalUrl += "&city="     + param.get(Customer.ARR_CUST_CITY);
                finalUrl += "&state="    + param.get(Customer.ARR_CUST_STATE);
                finalUrl += "&zip="      + param.get(Customer.ARR_CUST_ZIP);
                finalUrl += "&county="   + param.get(Customer.ARR_CUST_COUNTY);
                finalUrl += "&country="  + param.get(Customer.ARR_CUST_COUNTRY);
                finalUrl += "&lattitude="   + latLng.latitude;//Mien NOTE 07/24/22: It is better to send latitude and longitude as String as doing here. Look at the method
                finalUrl += "&longitude="   + latLng.longitude;//UpdateCustomerAsync, sending latitude and longitude as JSONObject is painful
                finalUrl += "&modifyuser="  + UPDATE_ADDRESS_USER;
                try {
                    URL url = new URL(finalUrl);
                    System.out.println ("Inside SaveCustLatLngAsync_SingleRecord doInBackground, inside try, url: " + url);
                    HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                    httpURLConnection.connect();
                    String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
                    try {
                        JSONArray jsonArr = new JSONArray(result);
                        String customers = jsonArr.toString();
                        customerList = (ArrayList<Integer>) fromJasonToJava(customers);
                        System.out.println("Inside doInBackground, Inside try, updatedCustomer: " + customerList);
                        isSuccess = true;
                        resultString = "Updated customer" + customerList;
                    } catch (JSONException e) {
                        isSuccess = false;
                        resultString = "Error Occured [Server's JSON response might be invalid]!";
                        e.printStackTrace();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
                */
                String finalUrl = this.URL_UPDATE_ADDRESS;
                JSONObject postData = new JSONObject();
                String strPostData = null;
                try {
                    postData.put("username", param.get(Customer.ARR_USER_ID));
                    postData.put("address1", param.get(Customer.ARR_CUST_ADD1));
                    postData.put("address2", param.get(Customer.ARR_CUST_ADD2));
                    postData.put("city", param.get(Customer.ARR_CUST_CITY));
                    postData.put("state", param.get(Customer.ARR_CUST_STATE));
                    postData.put("zip", param.get(Customer.ARR_CUST_ZIP));
                    postData.put("county", param.get(Customer.ARR_CUST_COUNTY));
                    postData.put("country", param.get(Customer.ARR_CUST_COUNTRY));
                    postData.put("lattitude", latLng.latitude);//Mien NOTE 07/24/22: It is better to send latitude and longitude as String as doing here. Look at the method
                                                                     //UpdateCustomerAsync, sending latitude and longitude as JSONObject is painful
                    postData.put("longitude", latLng.longitude);
                    postData.put("modifyuser", UPDATE_ADDRESS_USER);
                    strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
                    finalUrl += "/" + strPostData;

                    URL url = new URL(finalUrl);
                    HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                    httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    httpURLConnection.setRequestMethod("POST");
                    httpURLConnection.setDoInput(true);
                    httpURLConnection.setDoOutput(true);
                    DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
                    dataOutputStream.writeBytes(strPostData);
                    System.out.println("Inside SaveCustLatLngAsync_SingleRecord, doInBackground, RESPONSE CODE: " + httpURLConnection.getResponseCode());

                    String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
                    JSONArray jsonArr = new JSONArray(result);
                    String customers = jsonArr.toString();
                    customerList = (ArrayList<Integer>) fromJasonToJava(customers);
                    System.out.println("Inside SaveCustLatLngAsync_SingleRecord, doInBackground, updatedCustomer: " + customerList);
                    isSuccess = true;
                    resultString = "Updated customer" + customerList;
                    dataOutputStream.flush();
                    dataOutputStream.close();
                } catch (JSONException e) {
                    isSuccess = false;
                    resultString = Params.MSG_JSON_RESPONSE_ERROR;
                    e.printStackTrace();
                } catch (Exception e){
                    isSuccess = false;
                    resultString = Params.MSG_UNEXPECTED_ERROR;
                    e.printStackTrace();
                }
            } else{
                //Mien 05/17/2017: It needs to record the null address artist to a Log file to report.
                System.out.println ("CustomerCk: " + param.get(Customer.ARR_CUST_CK) + " has a null coordinates, please contact Administrator.");
            }
        } else {
            //Mien 05/17/2017: It needs to record the null address artist to a Log file to report.
            System.out.println ("CustomerCk: " + param.get(Customer.ARR_CUST_CK) + " has a null address, please contact Administrator.");
        }
        return customerList;
    }

    @Override
    public void onPostExecute(ArrayList customerList) {
        super.onPostExecute(customerList);
        //delegate.processSaveCustLatLngFinish(artistListList);
    }
    private LatLng getLatLongFromPlace(String place) {
        LatLng latLng = null;
        System.out.println("Inside getLatLongFromPlace, place: " + place);
        try {
            Geocoder selected_place_geocoder = new Geocoder(mContext);
            List<Address> address;
            System.out.println("Inside getLatLongFromPlace, inside try, selected_place_geocoder: " + selected_place_geocoder);
            address = selected_place_geocoder.getFromLocationName(place, 5);
            System.out.println("Inside getLatLongFromPlace, inside try, address: " + address);
            if (address == null || address.size()==0) {
                System.out.println("getLatLongFromPlace, geocoder-address is null");
                // Mien Note 05/19/2017 - This method doesn't work, need to work on it
                //fetchLatLongFromService fetch_latlng_from_service_abc = new fetchLatLongFromService(
                //        place.replaceAll("\\s+", ""));
                //fetch_latlng_from_service_abc.execute();
            } else {
                Address location = address.get(0);
                System.out.println("Inside getLatLongFromPlace, inside try, location: " + location);
                if (location!=null) {
                    latLng = new LatLng(location.getLatitude(), location.getLongitude());
                }
                else {
                    System.out.println("Can't obtain coordinates for the artist address: " + place);
                }
                return latLng;
            }

        } catch (Exception e) {
            e.printStackTrace();
            SaveCustLatLngAsync_SingleRecord.fetchLatLongFromService fetch_latlng_from_service_abc = new SaveCustLatLngAsync_SingleRecord.fetchLatLongFromService(
                    place.replaceAll("\\s+", ""));
            fetch_latlng_from_service_abc.execute();

        }
        return latLng;

    }
    //Sometimes happens that device gives location = null
    //Mien 05/20/2017: This class has not been tested
    private class fetchLatLongFromService extends AsyncTask<Void, Void, StringBuilder> {
        String place;

        public fetchLatLongFromService(String place) {
            super();
            this.place = place;
        }

        @Override
        protected void onCancelled() {
            // TODO Auto-generated method stub
            super.onCancelled();
            this.cancel(true);
        }

        @Override
        protected StringBuilder doInBackground(Void... params) {
            // TODO Auto-generated method stub
            try {
                HttpURLConnection conn = null;
                StringBuilder jsonResults = new StringBuilder();
                String googleMapUrl = "http://maps.googleapis.com/maps/api/geocode/json?address="
                        + this.place + "&sensor=false";

                URL url = new URL(googleMapUrl);
                conn = (HttpURLConnection) url.openConnection();
                InputStreamReader in = new InputStreamReader(conn.getInputStream());
                int read;
                char[] buff = new char[1024];
                while ((read = in.read(buff)) != -1) {
                    jsonResults.append(buff, 0, read);
                }
                String a = "";
                return jsonResults;
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;

        }

        @Override
        protected void onPostExecute(StringBuilder result) {
            // TODO Auto-generated method stub
            super.onPostExecute(result);
            try {
                JSONObject jsonObj = new JSONObject(result.toString());
                JSONArray resultJsonArray = jsonObj.getJSONArray("results");

                // Extract the Place descriptions from the results
                // resultList = new ArrayList<String>(resultJsonArray.length());

                JSONObject before_geometry_jsonObj = resultJsonArray.getJSONObject(0);

                JSONObject geometry_jsonObj = before_geometry_jsonObj.getJSONObject("geometry");

                JSONObject location_jsonObj = geometry_jsonObj.getJSONObject("location");

                String lat_helper = location_jsonObj.getString("lat");
                double lat = Double.valueOf(lat_helper);

                String lng_helper = location_jsonObj.getString("lng");
                double lng = Double.valueOf(lng_helper);

                LatLng latLng = new LatLng(lat, lng);
                System.out.println("LatLng: " + latLng);
            } catch (JSONException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();

            }
        }
    }

    private List<Integer> fromJasonToJava(String customerCkList) throws Exception {
        List<Integer> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(customerCkList).getAsJsonArray();
            lst =  new ArrayList<Integer>();
            for(final JsonElement json: array){
                Integer entity = new Gson().fromJson(json, Integer.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}
