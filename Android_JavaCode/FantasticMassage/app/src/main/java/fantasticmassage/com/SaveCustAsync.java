package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

import DAO.Customer;
import utility.Params;
/**
 * Created by mien.nguyen on 11/27/2023. To replace the AsyncHttpClient method in the RegisterCustomer_ProfileFragment.java
 */
public class SaveCustAsync extends AsyncTask<ArrayList,Void,String> {
    public static final String URL_SAVE_CUST = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/customer/doregister/customerdetails";
    android.content.Context mContext;
    private String resultString = null;
    public SaveCustAsync(Context _mContext){
        mContext    = _mContext;
    }

    @Override
    public String doInBackground(ArrayList... custDetailsParams){
        ArrayList   custDetailParam = custDetailsParams[0];
        System.out.println("Inside SaveCustAsync, doInBackground, custDetailParam:  " + custDetailParam);
        JSONObject  postData    = new JSONObject();
        String      strPostData = null;
        String      finalUrl    = this.URL_SAVE_CUST;
        try{
            postData.put("username" , custDetailParam.get(Customer.ARR_USER_ID));
            postData.put("lastname" , custDetailParam.get(Customer.ARR_CUST_LAST_NAME));
            postData.put("firstname" , custDetailParam.get(Customer.ARR_CUST_FIRST_NAME));
            postData.put("title" , custDetailParam.get(Customer.ARR_CUST_TITLE));
            postData.put("sex" , custDetailParam.get(Customer.ARR_CUST_SEX));
            postData.put("birthdate" , custDetailParam.get(Customer.ARR_CUST_BIRTHDAY));
            postData.put("email" , custDetailParam.get(Customer.ARR_CUST_EMAIL));
            postData.put("mobile" , custDetailParam.get(Customer.ARR_CUST_MOBILE));
            postData.put("address1" , custDetailParam.get(Customer.ARR_CUST_ADD1));
            postData.put("address2" , custDetailParam.get(Customer.ARR_CUST_ADD2));
            postData.put("city" , custDetailParam.get(Customer.ARR_CUST_CITY));
            postData.put("state" , custDetailParam.get(Customer.ARR_CUST_STATE));
            postData.put("zip" , custDetailParam.get(Customer.ARR_CUST_ZIP));
            postData.put("county" , custDetailParam.get(Customer.ARR_CUST_COUNTY));
            postData.put("country" , custDetailParam.get(Customer.ARR_CUST_COUNTRY));
            postData.put("modifyuser" , custDetailParam.get(Customer.ARR_CUST_MODIFY_USER));
            postData.put("photoid" , custDetailParam.get(Customer.ARR_CUST_PHOTO_ID));
            strPostData = URLEncoder.encode(postData.toString(), "UTF-8");
            finalUrl += "/" + strPostData;

            URL url = new URL(finalUrl);
            System.out.println("Inside SaveCustAsync, doInBackground, inside try, url: " + url);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoInput(true);
            httpURLConnection.setDoOutput(true);

            DataOutputStream dataOutputStream = new DataOutputStream(httpURLConnection.getOutputStream());
            dataOutputStream.writeBytes(strPostData);
            System.out.println("Inside SaveCustAsync, RESPONSE CODE: " + httpURLConnection.getResponseCode());
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            JSONObject json = new JSONObject(result);
            if(json.getBoolean("status")) {
                resultString = "You registered customer successfully!";
            } else{
                resultString = json.getString("error_msg");
            }
            dataOutputStream.flush();
            dataOutputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
            resultString = e.getMessage();
        }
        System.out.println ("Inside SaveCustAsync, resultString: " + resultString);
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
    }
}
