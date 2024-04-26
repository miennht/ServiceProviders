package utility;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Environment;

import java.io.File;
import java.io.FileOutputStream;
public class AndroidFileUtils {
    //Get the EXTERNAL PUBLIC storage that is shared by many applications
    //when your application is deleted, files in this storage are NOT deleted
    public static File getAlbumStorageDir(String albumName) {
        // Get the directory for the user's public pictures directory.
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), albumName);
        //File dir = mContext.getDir(FMS_PRIVATE_DIR,MODE_PRIVATE);
        //File file = new File(dir.getAbsoluteFile()+ File.separator + albumName)
        if (!file.canWrite()) {
            if(!(file.exists() && file.isDirectory())) {
                if (!file.mkdirs()) {
                    System.out.println("Directory not created, please contact Administrator.");
                }
            }
        }
        return file;
    }
    //Get the EXTERNAL PRIVATE storage that is private to your application only.
    //when your application is deleted, files in this storage are deleted
    public File getAlbumStorageDir(Context context, String albumName) {
        // Get the directory for the app's private pictures directory.
        File file = new File(context.getExternalFilesDir(
                Environment.DIRECTORY_PICTURES), albumName);
        if (!file.mkdirs()) {
            System.out.println("Directory not created, please contact Administrator.");
        }
        return file;
    }
    /* Checks if external storage is available for read and write */
    public static boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        if (Environment.MEDIA_MOUNTED.equals(state)) {
            return true;
        }
        return false;
    }
    /* Checks if external storage is available to at least read */
    public static boolean isExternalStorageReadOnly() {
        String state = Environment.getExternalStorageState();
        if (Environment.MEDIA_MOUNTED_READ_ONLY.equals(state)) {
            return true;
        }
        return false;
    }
    public static void writeImage(byte[] bitmap, File directory, String fileName){
        //File file = new File (directory, fileName);
        File file = new File(directory + "//" + fileName);
        if (file.exists ()){
            file.delete ();
        }
        try {
            FileOutputStream out = new FileOutputStream(file);
            out.write(bitmap);
            out.flush();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static String writeImage1(byte[] bitmap, File directory, String fileName){
        File file = new File(directory + "//" + fileName);
        if (file.exists ()){
            file.delete ();
        }
        try {
            FileOutputStream out = new FileOutputStream(file);
            out.write(bitmap);
            out.flush();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return file.getAbsolutePath();
    }
    public static String writeImage(Bitmap bitmap, File directory, String fileName){
        File file = new File(directory + "//" + fileName);
        if (file.exists ()){
            file.delete ();
        }
        try {
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
            out.flush();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return file.getAbsolutePath();
    }

}
