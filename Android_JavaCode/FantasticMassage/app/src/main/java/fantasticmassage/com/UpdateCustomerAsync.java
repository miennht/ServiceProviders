package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import DAO.Customer;
import utility.Params;

/**
 * Created by mien.nguyen on 7/23/2017
 * Updated by mien.nguyen on 08/10/2022: . Changed from Query string parameters to Path parameters.
 *                                       . Used URLEncoder to encode data, to fix a defect of invalid characters in request header through a physical device.
 */

public class UpdateCustomerAsync extends AsyncTask<Customer,Void,ArrayList> {
    public static final String URL_UPDATE_CUSTOMER = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/customer/doregister/updatecustomer";
    Context mContext;
    String resultString;
    public UpdateCustomerAsyncResponseInterface delegate = null;
    public UpdateCustomerAsync(Context context){
        mContext = context;
    }
    @Override
    public ArrayList doInBackground(Customer... custLists){
        ArrayList<Integer> updatedCustIds = null;
        Customer customer = custLists[0];
        System.out.println("Inside UpdateCustomerAsync, customer: " + customer);
        String      finalUrl    = this.URL_UPDATE_CUSTOMER;
        JSONObject  postData    = new JSONObject();
        String      strPostData = null;
        String 		uname       = customer.getUserId();
        String 		lastName    = customer.getLastName();
        String 		firstName   = customer.getFirstName();
        String 		title       = customer.getTitle();//(customer.getTitle()!=null)?customer.getTitle().trim():"";
        String 		sex         = customer.getSex();
        int 		photoId     = customer.getPhotoId();
        String 		birthDate   = customer.getBirthday();
        String 		email       = customer.getEmail();
        String 		mobile      = customer.getMobile();
        String 		address1    = customer.getAdd1();
        String 		address2    = customer.getAdd2();
        String 		city        = customer.getCity();
        String 		state       = customer.getState();
        String 		zip         = (customer.getZip()!=null)?customer.getZip().trim():"";
        String 		county      = customer.getCounty();
        String 		country     = customer.getCountry();
        Double      lat         = customer.getLat();
        Double 	    lng         = customer.getLng();
        String 		modifyUser  = customer.getUserId();
        try{
            postData.put("username" , uname);
            postData.put("lastname" , lastName);
            postData.put("firstname" , firstName);
            postData.put("title" , title);
            postData.put("sex" , sex);
            postData.put("photoid" , photoId);
            postData.put("birthdate" , birthDate);
            postData.put("email" , email);
            postData.put("mobile" , mobile);
            postData.put("address1" , address1);
            postData.put("address2" , address2);
            postData.put("city" , city);
            postData.put("state" , state);
            postData.put("zip" , zip);
            postData.put("county" , county);
            postData.put("country" , country);
            postData.put("latitude" , lat == null ? JSONObject.NULL : lat);
            postData.put("longitude" , lng == null ? JSONObject.NULL : lng);
            postData.put("modifyuser" , modifyUser);
            strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + strPostData;

            System.out.println("Inside UpdateCustomerAsync, doInBackground, inside try, finalUrl:  " + finalUrl);
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(strPostData);

            int responseCode = httpURLConnection.getResponseCode();
            InputStream inputStream;
            if(responseCode >= 200 && responseCode < 400){
                inputStream = httpURLConnection.getInputStream();
            }
            else{
                inputStream = httpURLConnection.getErrorStream();
            }
            String result = IOUtils.toString(inputStream, "UTF-8");
            resultString = result;

            JSONArray jsonArr = new JSONArray(resultString);
            String updatedCustomerCks = jsonArr.toString();
            updatedCustIds = (ArrayList<Integer>) fromJasonToJava(updatedCustomerCks);

            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println ("Inside UpdateCustomerAsync, updatedCustIds: " + updatedCustIds);
        return updatedCustIds;
    }
    @Override
    public void onPostExecute(ArrayList updatedCustIds) {
        super.onPostExecute(updatedCustIds);
        delegate.processUpdateCustomerFinish(updatedCustIds);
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
            throw new Exception(Params.MSG_JSON_RESPONSE_ERROR);
        }
        return lst;
    }
}
