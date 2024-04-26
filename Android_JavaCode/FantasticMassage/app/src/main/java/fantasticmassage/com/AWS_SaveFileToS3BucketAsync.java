package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Build;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

import DAO.Customer;
import androidx.annotation.RequiresApi;
import utility.MultipartUtility;
import utility.Params;
/**
 ** Created by mien.nguyen on 03/20/2023.
 **/
public class AWS_SaveFileToS3BucketAsync extends AsyncTask<ArrayList,Void,String> {
    private static final String URL_SAVE_FILE = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/aws/writefiletos3";
    private static final String SAVE_PHOTO_SUCCESS = "Photo is saved successfully to storage.";
    private static final String SAVE_PHOTO_EXCEPTION = "Error occured when saving the photo, please contact Administrator.";
    android.content.Context mContext;
    public AWS_SaveFileToS3BucketAsync(Context _mContext) {
        mContext = _mContext;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public String doInBackground(ArrayList... arrayLists) {
        String resultString = null;
        String response     = null;
        ArrayList arrayList = arrayLists[0];
        String fileName     = arrayList.get(Customer.ARR_PHOTO_ID) + "";
        String fileExt      = arrayList.get(Customer.ARR_FILE_EXTENSION)+ "";
        String s3BucketName = arrayList.get(Customer.ARR_S3_BUCKET)+ "";
        byte[] fileBitmap   = (byte[]) arrayList.get(Customer.ARR_PHOTO_BITMAP);
        MultipartUtility multipart = null;
        try {
            multipart = new MultipartUtility(URL_SAVE_FILE);

            System.out.println("Inside AWS_SaveFileToS3BucketAsync, multipart: " + multipart);
            System.out.println("Inside AWS_SaveFileToS3BucketAsync, s3BucketName: " + s3BucketName);
            multipart.addFormField("s3BucketName", s3BucketName);
            multipart.addFormField("fileName", fileName);
            multipart.addFormField("fileExt", fileExt);
            multipart.addFilePart("file", fileBitmap);
            System.out.println("Inside AWS_SaveFileToS3BucketAsync, multipart: " + multipart);
            response = multipart.finish(); // response from server.
            System.out.println("Inside AWS_SaveFileToS3BucketAsync, response: " + response);
            JSONObject json = new JSONObject(response);
            if (json.getBoolean("status")){
                resultString = SAVE_PHOTO_SUCCESS;
            }
            else resultString = SAVE_PHOTO_EXCEPTION;
        } catch (IOException | JSONException e) {
            e.printStackTrace();
            resultString = SAVE_PHOTO_EXCEPTION;
        }
        System.out.println("Inside SaveCustPhotoFileToStorage, doInBackground, resultString: " + resultString);
        return resultString;
    }
    @Override
    public void onPostExecute(String result){
        super.onPostExecute(result);
    }

}
