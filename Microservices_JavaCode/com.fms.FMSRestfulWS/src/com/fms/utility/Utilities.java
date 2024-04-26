package com.fms.utility;

import java.math.BigInteger;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.CookieStore;
import java.net.HttpCookie;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class Utilities {
	
	public static String dbClass 	= "com.microsoft.sqlserver.jdbc.SQLServerDriver";
	public static String url 		= "jdbc:sqlserver://";
	public static String dbName 	= "FMS";//System.getProperty("RDS_DB_NAME");//"FMS";
	public static String userName 	= "sa";//System.getProperty("RDS_USERNAME");//"sa";
	public static String password 	= "serviceone";//System.getProperty("RDS_PASSWORD");//"serviceone";
	public static String hostName 	= "localhost";//System.getProperty("RDS_HOSTNAME");//"fms-db.c4frpxssgunf.us-west-1.rds.amazonaws.com";//"localhost";
	public static String port 		= System.getProperty("RDS_PORT");
	public static String selectedMethod = "cursor";
	
	public static String 			DEFAULT_TERM_DT 		= "12-31-2099";
	public static String 			DEFAULT_EFF_DT 			= "01-01-1900";
	public static SimpleDateFormat 	JAVA_SDF_WITH_TIME 		= new SimpleDateFormat("MM-dd-yyyy HH:mm");
	public static SimpleDateFormat 	JAVA_SDF_WITHOUT_TIME 	= new SimpleDateFormat("MM-dd-yyyy");
	public static SimpleDateFormat 	JAVA_SDF_MMDDYYYY 		= new SimpleDateFormat("MMDDYYYY");
	public static final Date 		CURRENT_JAVA_DT 		= Calendar.getInstance().getTime();//MM-dd-yyyy
	public static final String 		CURRENT_JAVA_DATE_TIME 	= JAVA_SDF_WITH_TIME.format(CURRENT_JAVA_DT);//06/11/2017 12:26:18
	//public static final String 		SERVER_IMAGE_DIR 		= "C:\\LENOVO\\TEMP\\FMSImages";
	public static final int 		BIG_DECIMAL_SCALE 		= 4;
	public static final String 		SERVER_LOGGING_DIR 		= "C:\\LENOVO\\TEMP\\FMSLogging";
	public static final String 		SERVER_LOG_FILE_PATTERN = ".%u.%g.log";
	public static final int 		SERVER_LOG_FILE_LIMIT 	= 1024 * 1024;
	public static final int 		SERVER_LOG_FILE_COUNT 	= 10;
	//public static final String 		SERVER_IMAGE_COUNTRY_FLAG = "C:\\LENOVO\\TEMP\\FMSWorldCountries\\flags\\128x128";
	public static final String		GLOBAL_SESSION_ID 		= "";
	public static final int 		NO_MINS_TOKEN_EXPIRED 	= 60;//60 mins
	public static final String		SYSTEM_USER				= "SYSTEM";
	public static final String		STRIPE_APIKEY			= "sk_test_51IsdQkK3GIdAPzMtje7MOb8L0XoEkJTEZv8w93QO8YB692qeMQHKyvIQWj3SPdeLD2jBExg5Qh5JzLgqyOdhvTGN005h7q7lb6";
	
	public static final String 		AWS_S3_CREDENTIAL_FILE_PATH		= "C:\\Users\\mienn\\.aws\\credentials";
	public static final String 		AWS_S3_CREDENTIAL_PROFILE_NAME	= "DEV1_PowerUserAccess";
	
	public static final String 		AWS_ROLEARN				= "arn:aws:iam::665584125289:role/aws-reserved/sso.amazonaws.com/us-west-1/AWSReservedSSO_PowerUserAccess_680e17869f219ddc";//"arn:aws:iam::665584125289:role/fms-role-dev-s3bucket";
	public static final String 		AWS_ROLESESSIONNAME		= "session1";
	
	public static boolean isNotNull(String txt){
		return txt!=null && txt.trim().length()>0 ? true: false;
	}
	
	public static String constructJSON(String tag, Object object){
		JSONObject json = new JSONObject();
		try{
			json.put("tag", tag);
			json.put("status", object);
		}catch (JSONException e) {
			System.out.print("Utility - Cannot construct JSON");
		}
		return json.toString();
	}
	
	public static String constructJSON(String tag, String value){
		JSONObject json = new JSONObject();
		try{
			json.put("tag", tag);
			json.put("value", value);
		}catch (JSONException e) {
			System.out.print("Utility - Cannot construct JSON");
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
	
	public static String constructJSON(String tag, boolean status, String error_msg){
		JSONObject json = new JSONObject ();
		try{
			json.put("tag", tag);
			json.put("status", status);
			json.put("error_msg", error_msg);
		}catch (JSONException e){
			System.out.println("Utility - Cannot construct JSON");
		}
		
		return json.toString();
	}
	public static String constructJSON(String tag, boolean status, Object object){
		JSONObject json = new JSONObject ();
		try{
			json.put("tag", tag);
			json.put("status", status);
			json.put("object", object);
		}catch (JSONException e){
			System.out.println("Utility - Cannot construct JSON");
		}
		
		return json.toString();
	}
	public static String constructJSON(String tag, boolean status, String err_msg, int value){
		JSONObject json = new JSONObject ();
		try{
			json.put("tag", tag);
			json.put("status", status);
			json.put("error_msg", err_msg);
			json.put("value", value);
		}catch (JSONException e){
			System.out.println("Utility - Cannot construct JSON");
		}
		
		return json.toString();
	}
	//This method generate a long token, 22 characters tho
	public static String TokenGenerator(String username) {
		UUID uuid = UUID.randomUUID();
		String randomUUIDString = uuid.toString();
		return (username + ":" + randomUUIDString);
	}
	
	public static String TokenGenerator_6digits() {
	    // It will generate 6 digit random Number.
	    // from 0 to 999999
	    Random rnd = new Random();
	    int number = rnd.nextInt(999999);

	    // this will convert any number sequence into 6 character.
	    return String.format("%06d", number);
	}
	
    public static byte[] getSHA(String input) throws Exception
	{	byte[] hashByteArray = null;
		// Static getInstance method is called with hashing SHA
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		// digest() method called
		// to calculate message digest of an input
		// and return array of byte
		hashByteArray = md.digest(input.getBytes(StandardCharsets.UTF_8));
		return hashByteArray;
	}
	public static String toHexString(byte[] hash)
	{
		// Convert byte array into signum representation
		BigInteger number = new BigInteger(1, hash);
		// Convert message digest into hex value
		StringBuilder hexString = new StringBuilder(number.toString(16));
		// Pad with leading zeros
		while (hexString.length() < 32)
		{
			hexString.insert(0, '0');
		}
		return hexString.toString();
	}
	public static String hashToken(String token){
        System.out.println("token: " + token);
        String stringTokenHash = null;
        try {
        	stringTokenHash = Utilities.toHexString(Utilities.getSHA(token));
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.out.println("stringHashToken: " + stringTokenHash);
		return stringTokenHash;
	}
	public static String convertToBase64String (byte[] byteArray){
        return Base64.getEncoder().encodeToString(byteArray);
    }
    public static byte[] convertToByteArray (String base64Str){
        byte[] decodedBytes = Base64.getDecoder().decode(base64Str);/*.substring(base64Str.indexOf(",") + 1));*/
        return decodedBytes;
    }
    public static Date toUnknownFuture(){
    	Date javaDt = null;
    	try {
			javaDt	= JAVA_SDF_WITHOUT_TIME.parse(DEFAULT_TERM_DT);
		} catch (ParseException e) {
			e.printStackTrace();
		}
    	return javaDt;
    }
    public static String getCurrentDateMMDDYYYY(){
    	return JAVA_SDF_WITHOUT_TIME.format(CURRENT_JAVA_DT);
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

    public static ArrayList<String> fromJsonArrayToJavaArray(JSONArray jsonArray){
		ArrayList<String> list = new ArrayList<String>();     
		if (jsonArray != null) { 
		   int len = jsonArray.length();
		   for (int i=0; i<len; i++){ 
			    try {
					list.add(jsonArray.get(i).toString());
				} catch (JSONException e) {
					e.printStackTrace();
				}
		   } 
		}
		return list;
    }
    public static LocalDateTime convertJavaToLocalDt (Date date) {
        return date.toInstant()
          .atZone(ZoneId.of("UTC"))
          .toLocalDateTime();
    }
    
    public static java.sql.Timestamp convertJavaToSqlTimeStamp (java.util.Date date) {
        return new java.sql.Timestamp(date.getTime());
    }
}
