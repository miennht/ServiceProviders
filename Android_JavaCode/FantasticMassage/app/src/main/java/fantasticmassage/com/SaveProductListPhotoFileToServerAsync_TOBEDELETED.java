package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

import DAO.ProductItem;
import utility.MultipartUtility;
import utility.Params;

/**
 * Created by mien.nguyen on 4/17/2021.
 */
public class SaveProductListPhotoFileToServerAsync_TOBEDELETED extends AsyncTask<ArrayList<ProductItem>,Void,ArrayList<String>> {
    private static final String URL_SAVE_FILE = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/image/writefile";
    private static final String SAVE_PHOTO_SUCCESS = "Photo is saved successfully to storage";
    private static final String SAVE_PHOTO_EXCEPTION = "Error occured when saving the photo, please contact Administrator!";
    android.content.Context mContext;
    public SaveProductListPhotoFileToServerAsync_TOBEDELETED(Context _mContext) {
        mContext = _mContext;
    }

    @Override
    public ArrayList<String> doInBackground(ArrayList<ProductItem>... arrayLists){
        String resultString = null;
        String response     = null;
        ArrayList<ProductItem> arrayList = arrayLists[0];
        ArrayList<String> resultList = new ArrayList<String>();
        for (int idx = 0; idx < arrayList.size(); idx++) {
            ProductItem productItem = arrayList.get(idx);
            resultString = "";
            if (productItem.getProductPhotoId()>0){//(productItem.getProductPhoto()!=null) {
                //Save the image to "your-image-path/(ID).(ext)" in the file system. For ex, "/images/350.png".
                String fileName     = productItem.getProductPhotoId()+"";// + "." + productItem.getProductPhotoFileExtension();
                String fileExt      = productItem.getProductPhotoFileExtension()+"";
                String fileDir      = Params.IMAGE_DIR + "";
                byte[] fileBitmap   = (byte[]) productItem.getProductPhoto();
                System.out.println("Inside SaveProductListPhotoFileToServerAsync, fileName: " + fileName);
                System.out.println("Inside SaveProductListPhotoFileToServerAsync, fileExt: " + fileExt);
                System.out.println("Inside SaveProductListPhotoFileToServerAsync, fileBitmap: " + fileBitmap);
                MultipartUtility multipart = null;
                try {
                    multipart = new MultipartUtility(URL_SAVE_FILE);
                    multipart.addFormField("fileDir", fileDir);
                    multipart.addFormField("fileName", fileName);
                    multipart.addFormField("fileExt", fileExt);
                    multipart.addFilePart("file", fileBitmap);
                    response = multipart.finish(); // response from server.

                    JSONObject json = new JSONObject(response);
                    if (json.getBoolean("status")){
                        resultString = SAVE_PHOTO_SUCCESS;
                    }
                    else resultString = SAVE_PHOTO_EXCEPTION;
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                    resultString = SAVE_PHOTO_EXCEPTION;
                }
            }
            resultList.add(idx, resultString);
        }
        return resultList;
    }

    @Override
    public void onPostExecute(ArrayList<String> result){
        super.onPostExecute(result);
        for (int idx = 0; idx < result.size(); idx++) {
            System.out.println("Inside SaveProductListPhotoFileToServerAsync, onPostExecute, resultList at: " + idx + " is: " + result.get(idx));
        }

    }
}

