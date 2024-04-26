package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Build;
import java.io.IOException;
import java.util.ArrayList;

import androidx.annotation.RequiresApi;
import utility.MultipartUtility;
import utility.Params;

public class LoadPhotoFileFromServerAsync extends AsyncTask<ArrayList,Void,byte[]> {
    private static final String URL_LOAD_FILE = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/image/readfile";
    android.content.Context mContext;
    public LoadPhotoFileFromServerAsync(Context _mContext) {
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
        String fileDir      = arrayList.get(2) + "";
        MultipartUtility multipart = null;
        try {
            multipart = new MultipartUtility(URL_LOAD_FILE);
            multipart.addFormField("fileName", fileName);
            multipart.addFormField("fileExt", fileExt);
            multipart.addFormField("fileDir", fileDir);
            fileContent = multipart.finishWithByteArr(); // response from server.
        } catch (IOException e) {
            e.printStackTrace();
        }
        if(fileContent!=null) {
            return fileContent;
        } else
            return null;
    }

    @Override
    public void onPostExecute(byte[] result){
        super.onPostExecute(result);
    }
}

