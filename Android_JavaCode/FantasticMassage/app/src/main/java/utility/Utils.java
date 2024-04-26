package utility;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Build;
import android.util.Base64;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.CookieStore;
import java.net.HttpCookie;
import java.net.URL;
import java.net.URLConnection;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;

import androidx.annotation.RequiresApi;
import fantasticmassage.com.Utility;

public class Utils {
    private static final String TAG = "BackgroundMailLibrary";
    private static       String cryptoPass = "Thi$IsMyhAsH";

    //public static final Date CURRENT_JAVA_DT = Calendar.getInstance().getTime();//MM-dd-yyyy
    public static final Date CURRENT_JAVA_DT = new Date();//MM-dd-yyyy
    public static final java.sql.Date CURRENT_SQL_DT 	        = new java.sql.Date(CURRENT_JAVA_DT.getTime());
    public static final SimpleDateFormat JAVA_SDF_WITH_TIME     = new SimpleDateFormat("MM-dd-yyyy HH:mm");//08-02-2019 18:21
    public static final SimpleDateFormat JAVA_SDF_WITHOUT_TIME  = new SimpleDateFormat("MM-dd-yyyy");//08-02-2019
    public static final SimpleDateFormat JAVA_SDF_WITH_TIME1    = new SimpleDateFormat("MMM dd, yyyy HH:mm");//Feb 08, 2019 18:21
    public static final SimpleDateFormat JAVA_SDF_WITH_TIME2    = new SimpleDateFormat("MMM dd, yyyy hh:mm:ss aa");
    public static final SimpleDateFormat JAVA_SDF_WITHOUT_TIME1 = new SimpleDateFormat("MMM dd, yyyy");//Feb 08, 2019
    public static final SimpleDateFormat JAVA_SDF_WITHOUT_TIME2 = new SimpleDateFormat("yyyy-MM-dd");
    public static final SimpleDateFormat JAVA_SDF_WITHOUT_TIME3 = new SimpleDateFormat("MM/dd/yyyy");
    public static final SimpleDateFormat USER_FRIENDLY_SDF_WITH_TIME    = new SimpleDateFormat("EEE, d MMM yyyy HH:mm");//Fri, 2 Aug 2019 18:21
    public static final SimpleDateFormat USER_FRIENDLY_SDF_WITHOUT_TIME = new SimpleDateFormat("EEE, d MMM yyyy");

    public static String GLOBAL_SESSION_ID = "";
    public static boolean isNetworkAvailable(Context context) {
        return ((ConnectivityManager) context
                .getSystemService(Context.CONNECTIVITY_SERVICE))
                .getActiveNetworkInfo() != null;
    }
    public static String encryptIt(String value) {
        try {
            DESKeySpec keySpec = new DESKeySpec(cryptoPass.getBytes("UTF8"));
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
            SecretKey key = keyFactory.generateSecret(keySpec);

            byte[] clearText = value.getBytes("UTF8");
            // Cipher is not thread safe
            Cipher cipher = Cipher.getInstance("DES");
            cipher.init(Cipher.ENCRYPT_MODE, key);

            String encrypedValue = Base64.encodeToString(cipher.doFinal(clearText), Base64.DEFAULT);
            Log.d(TAG, "Encrypted: " + value + " -> " + encrypedValue);
            return encrypedValue;

        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (InvalidKeySpecException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (BadPaddingException e) {
            e.printStackTrace();
        } catch (NoSuchPaddingException e) {
            e.printStackTrace();
        } catch (IllegalBlockSizeException e) {
            e.printStackTrace();
        }
        return value;
    };
    public static String decryptIt(String value) {
        try {
            DESKeySpec keySpec = new DESKeySpec(cryptoPass.getBytes("UTF8"));
            SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
            SecretKey key = keyFactory.generateSecret(keySpec);

            byte[] encrypedPwdBytes = Base64.decode(value, Base64.DEFAULT);
            // cipher is not thread safe
            Cipher cipher = Cipher.getInstance("DES");
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decrypedValueBytes = (cipher.doFinal(encrypedPwdBytes));

            String decrypedValue = new String(decrypedValueBytes);
            Log.d(TAG, "Decrypted: " + value + " -> " + decrypedValue);
            return decrypedValue;

        } catch (InvalidKeyException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (InvalidKeySpecException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        } catch (BadPaddingException e) {
            e.printStackTrace();
        } catch (NoSuchPaddingException e) {
            e.printStackTrace();
        } catch (IllegalBlockSizeException e) {
            e.printStackTrace();
        }
        return value;
    }
    public static String getTodayAsyyyyMMdd(){
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(date);
    }
    public static java.sql.Date getSqlDateAsyyyyMMdd(String strDate) {
        java.util.Date javaDate = null;
        if (Utility.isNotNull(strDate)) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            try {
                javaDate = sdf.parse(strDate);
            } catch (ParseException e) {
                e.printStackTrace();
            }

        }
        return new java.sql.Date(javaDate.getTime());
    }
    public static java.sql.Date getSqlDateAsMMddyyyy(String strDate) {
        java.util.Date javaDate = null;
        if (Utility.isNotNull(strDate)) {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            try {
                javaDate = sdf.parse(strDate);
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
        return new java.sql.Date(javaDate.getTime());
    }
    public static java.sql.Date getSqlDefaultTermDtAsyyyyMMdd() {
        java.util.Date javaDate = null;
        if (Utility.isNotNull(Params.DEFAULT_TERM_DT1)) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            try {
                javaDate = sdf.parse(Params.DEFAULT_TERM_DT1);
            } catch (ParseException e) {
                e.printStackTrace();
            }

        }
        return new java.sql.Date(javaDate.getTime());
    }
    public static java.sql.Date getSqlDefaultTermDtAsMMddyyyy() {
        java.util.Date javaDate = null;
        if (Utility.isNotNull(Params.DEFAULT_TERM_DT2)) {
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
            try {
                javaDate = sdf.parse(Params.DEFAULT_TERM_DT2);
            } catch (ParseException e) {
                e.printStackTrace();
            }

        }
        return new java.sql.Date(javaDate.getTime());
    }
    public static String constructJSON(String tag, boolean status, String msg){
        JSONObject json = new JSONObject();
        try{
            json.put("tag", tag);
            json.put("status", status);
            json.put("msg", msg);
        }catch (JSONException e){
            System.out.println("Utility - Cannot construct JSON");
        }
        return json.toString();
    }
    public static String constructJSON(String tag, boolean status, int value){
        JSONObject json = new JSONObject();
        try{
            json.put("tag", tag);
            json.put("status", status);
            json.put("value", value);
        }catch (JSONException e) {
            System.out.print("Utility - Cannot construct JSON");
        }
        return json.toString();
    }
    public static boolean isTimeout(String date1, String date2){
        Date d1 = null;
        Date d2 = null;
        try {
            d1 = JAVA_SDF_WITH_TIME.parse(date1);
            d2 = JAVA_SDF_WITH_TIME.parse(date2);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        // Get msec from each, and subtract.
        long diff = d2.getTime() - d1.getTime();
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        return (minutes >= Params.DEFAULT_TIME_OUT_MINS);
    }
    public static boolean isTimeToFinishOrder(String date1, String date2){
        Date d1 = null;
        Date d2 = null;
        try {
            d1 = JAVA_SDF_WITH_TIME.parse(date1);
            d2 = JAVA_SDF_WITH_TIME.parse(date2);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        // Get msec from each, and subtract.
        long diff = d2.getTime() - d1.getTime();
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        return (minutes >= Params.DEFAULT_TIME_FINISH_MINS);
    }
    public static void setCookieUsingCookieHandler(URL url, String cookieName, String cookieValue) {
        try {
            // instantiate CookieManager
            CookieManager manager = new CookieManager();
            CookieHandler.setDefault(manager);
            CookieStore cookieJar =  manager.getCookieStore();

            // create cookie
            HttpCookie cookie = new HttpCookie(cookieName, cookieValue);

            // add cookie to CookieStore for a
            // particular URL
            cookieJar.add(url.toURI(), cookie);
            System.out.println("Added cookie using cookie handler");
        } catch(Exception e) {
            System.out.println("Unable to set cookie using CookieHandler");
            e.printStackTrace();
        }
    }
    public static void getCookieUsingCookieHandler(URL url) {
        try {
            // Instantiate CookieManager;
            // make sure to set CookiePolicy
            CookieManager manager = new CookieManager();
            manager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);
            CookieHandler.setDefault(manager);

            // get content from URLConnection;
            // cookies are set by web site
            URLConnection connection = url.openConnection();
            connection.getContent();

            // get cookies from underlying
            // CookieStore
            CookieStore cookieJar =  manager.getCookieStore();
            List<HttpCookie> cookies = cookieJar.getCookies();
            for (HttpCookie cookie: cookies) {
                System.out.println("CookieHandler retrieved cookie: " + cookie);
            }
        } catch(Exception e) {
            System.out.println("Unable to get cookie using CookieHandler");
            e.printStackTrace();
        }
    }
}

