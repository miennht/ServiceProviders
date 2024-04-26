package fantasticmassage.com;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.AsyncTask;

import com.google.android.gms.maps.model.LatLng;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

import DAO.Artist;
import utility.Params;

/**
 * Created by mien.nguyen on 5/28/2017.
 */

public class SaveCustLatLngAsync extends AsyncTask<List<Artist>,Void,List<Artist>>{
    public static final String URL_UPDATE_ADDRESS = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/customer/doregister/customerdetails/modifycustomeraddress";
    public ArtistAsyncResponseInterface delegate = null;
    android.content.Context mContext;
    boolean isSuccess   = false;
    String resultString = "";
    public SaveCustLatLngAsync(Context _mContext) {
        mContext = _mContext;
    }

    @Override
    public List<Artist> doInBackground(List<Artist>... listArtist) {
        List<Artist> list = listArtist[0];
        System.out.println("Inside SaveCustLatLngAsync AsyncTask, doInBackground");
        for (int i = 0; i < list.size(); i++) {
            String artistAddress = list.get(i).getCustomer().getAdd1() +
                    list.get(i).getCustomer().getAdd2() + ", " +
                    list.get(i).getCustomer().getCity() +
                    list.get(i).getCustomer().getState() +
                    list.get(i).getCustomer().getZip() + ", " +
                    list.get(i).getCustomer().getCountry();
            if (!artistAddress.trim().equals("")) {
                LatLng latLng = getLatLongFromPlace(artistAddress);
                if (latLng != null) {
                    list.get(i).getCustomer().setLat(latLng.latitude);
                    list.get(i).getCustomer().setLng(latLng.longitude);
                    // Mien 05/28: At this point we have enough information to display ALL Therapists on the map.
                    // However, we also want to display Therapists within a certain radius so we need to save the Lat and Lng of therapists to the DB in order to calculate the radius.
                    String finalUrl = this.URL_UPDATE_ADDRESS;
                    finalUrl += "?username=" + list.get(i).getCustomer().getUserId();
                    finalUrl += "&address1=" + list.get(i).getCustomer().getAdd1();
                    finalUrl += "&address2=" + list.get(i).getCustomer().getAdd2();
                    finalUrl += "&city=" + list.get(i).getCustomer().getCity();
                    finalUrl += "&state=" + list.get(i).getCustomer().getState();
                    finalUrl += "&zip=" + list.get(i).getCustomer().getZip();
                    finalUrl += "&county=" + list.get(i).getCustomer().getCounty();
                    finalUrl += "&country=" + list.get(i).getCustomer().getCountry();
                    finalUrl += "&lattitude=" + latLng.latitude;
                    finalUrl += "&longitude=" + latLng.longitude;
                    finalUrl += "&modifyuser=" + "SYSTEM";
                    System.out.println ("finalUrl: " + finalUrl);
                    try {
                        System.out.println ("Inside doInBackground, inside try, finalUrl: " + finalUrl);
                        URL url = new URL(finalUrl);
                        System.out.println ("Inside doInBackground, inside try, url: " + url);
                        HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
                        httpURLConnection.connect();
                        String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
                        JSONObject json;
                        try {
                            json = new JSONObject(result);
                            if(json.getBoolean("status")){
                                isSuccess = true;
                                resultString = "You saved address successfully!";
                            } else {
                                isSuccess = false;
                                resultString = json.getString("error_msg");
                            }
                        } catch (JSONException e) {
                            isSuccess = false;
                            resultString = "Error Occured [Server's JSON response might be invalid]!";
                            e.printStackTrace();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else{
                    //Mien 05/17/2017: It needs to record the null address artist to a Log file to report.
                    System.out.println ("CustomerCk: " + list.get(i).getCustomer().getCustomerCk() + " has a null coordinates, please contact Administrator.");
                }
            } else {
                //Mien 05/17/2017: It needs to record the null address artist to a Log file to report.
                System.out.println ("CustomerCk: " + list.get(i).getCustomer().getCustomerCk() + " has a null address, please contact Administrator.");
            }
        }
        return list;
    }

    @Override
    public void onPostExecute(List<Artist> artistListList) {
        super.onPostExecute(artistListList);
        delegate.processSaveCustLatLngFinish(artistListList);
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
            fetchLatLongFromService fetch_latlng_from_service_abc = new fetchLatLongFromService(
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

}
