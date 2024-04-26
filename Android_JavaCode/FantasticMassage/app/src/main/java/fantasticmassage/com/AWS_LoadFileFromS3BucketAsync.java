package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Build;

import java.io.IOException;
import java.util.ArrayList;

import androidx.annotation.RequiresApi;
import utility.MultipartUtility;
import utility.Params;

public class AWS_LoadFileFromS3BucketAsync extends AsyncTask<ArrayList,Void,byte[]> {
    private static final String URL_LOAD_FILE = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/aws/readfilefroms3";
    android.content.Context mContext;
    public AWS_LoadFileFromS3BucketAsync(Context _mContext) {
        mContext = _mContext;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public byte[] doInBackground(ArrayList... arrayLists) {
        byte[] fileContent   = null;
        String response     = null;
        ArrayList arrayList = arrayLists[0];
        String fileName     = arrayList.get(0) + "";
        String fileExt      = arrayList.get(1) + "";
        //String fileDir      = arrayList.get(2) + "";
        String s3BucketName = arrayList.get(3) + "";
        MultipartUtility multipart = null;
        try {
            multipart = new MultipartUtility(URL_LOAD_FILE);
            multipart.addFormField("fileName", fileName);
            multipart.addFormField("fileExt", fileExt);
            //multipart.addFormField("fileDir", fileDir);
            multipart.addFormField("s3BucketName", s3BucketName);
            fileContent = multipart.finishWithByteArr(); // response from server.
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("Inside AWS_LoadFileFromS3BucketAsync, fileContent: " + fileContent);
        return fileContent;
    }

    @Override
    public void onPostExecute(byte[] result){
        super.onPostExecute(result);
    }
}

