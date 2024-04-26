package utility;

import android.app.Activity;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import DAO.ProductItem;

import static android.content.Context.MODE_PRIVATE;

public class SharedPreferencesExtension {
    public SharedPreferencesExtension(){

    }
    public static boolean addFavoriteItem(Activity activity, String favoriteItem){
        //Get previous favorite items
        String favoriteList = getStringFromPreferences(activity,null,"favorites");
        System.out.println("Inside SharedPreferencesExtension, addFavoriteItem, favoriteList:" + favoriteList);
        // Append new Favorite item
        if(favoriteList!=null){
            favoriteList = favoriteList+","+favoriteItem;
            System.out.println("Inside SharedPreferencesExtension, addFavoriteItem, favoriteList: " + favoriteList);
        }else{

            favoriteList = favoriteItem;
            System.out.println("Inside SharedPreferencesExtension, addFavoriteItem, favoriteList: "+ favoriteList);
        }
        // Save in Shared Preferences
        return putStringInPreferences(activity,favoriteList,"favorites");
    }

    public static boolean addFavoriteObject(Activity activity, Object favoriteObject) {
        //Convert object to a string using Gson
        Gson gson = new Gson();
        //11/08/2019 Mien Note: Since the productItem has productPhoto which is a byteArray,
        // when converting to json, the byteArray is too long, make system crashed
        String json = gson.toJson(favoriteObject);
        System.out.println("Inside SharedPreferencesExtension, addFavoriteObject, favoriteObject:" + favoriteObject);
        System.out.println("Inside SharedPreferencesExtension, addFavoriteObject, json:" + json);
        //Get previous favorite items
        String favoriteList = getStringFromPreferences(activity, null, "favorites");
        System.out.println("Inside SharedPreferencesExtension, addFavoriteObject, favoriteList = temp:" + favoriteList);
        //favoriteList = null;
        // Append new Favorite item
        if (favoriteList==null || favoriteList.equals("")){
            favoriteList = "[" + json + "]";
            System.out.println("Inside SharedPreferencesExtension, addFavoriteObject, favoriteList: " + favoriteList);
        } else if (favoriteList.equals("[]")){
            favoriteList = favoriteList.replace("]", json + "]");
            System.out.println("Inside SharedPreferencesExtension, addFavoriteObject, favoriteList: " + favoriteList);
        } else {
            favoriteList = favoriteList.replace("]", "");
            favoriteList = favoriteList + "," + json + "]";
            System.out.println("Inside SharedPreferencesExtension, addFavoriteObject, favoriteList: " + favoriteList);
        }
        // Save in Shared Preferences
        return putStringInPreferences(activity, favoriteList, "favorites");
    }

    public static boolean removeFavoriteItem(Activity activity, String favoriteItem){
        //Get previous favorite items
        String favoriteList = getStringFromPreferences(activity,null,"favorites");
        System.out.println("Inside SharedPreferencesExtension, removeFavoriteItem, favoriteList:" + favoriteList);
        // Append new Favorite item
        if(favoriteList!=null){
            favoriteList = favoriteList.replace("," + favoriteItem,"");
            System.out.println("Inside SharedPreferencesExtension, removeFavoriteItem, favoriteList: " + favoriteList);
        }else{

            favoriteList = "";
            System.out.println("Inside SharedPreferencesExtension, removeFavoriteItem, favoriteList: "+ favoriteList);
        }
        // Save in Shared Preferences
        return putStringInPreferences(activity,favoriteList,"favorites");
    }
    public static boolean removeFavoriteObject(Activity activity, Object favoriteObject){
        //Convert object to a string using Gson
        Gson gson = new Gson();
        String json = gson.toJson(favoriteObject);
        //Get previous favorite items
        String favoriteList = getStringFromPreferences(activity,null,"favorites");
        System.out.println("Inside SharedPreferencesExtension, removeFavoriteObject, favoriteList:" + favoriteList);
        // Append new Favorite item
        if(!favoriteList.equals("")){
            favoriteList = favoriteList.replace("," + json,""); //More than one item left in the list, remove the "," + itself like the way it was added to the list
            favoriteList = favoriteList.replace(json,""); //One item left in the list, remove itself
            favoriteList = favoriteList.replace("[" + json + ",","["); //More than one item left in the list, like [a,b] replace the [a, by [
            System.out.println("Inside SharedPreferencesExtension, removeFavoriteObject, favoriteList wasn't [] or '', favoriteList: " + favoriteList);
        }else{
            favoriteList = "";
            System.out.println("Inside SharedPreferencesExtension, removeFavoriteObject, favoriteList: "+ favoriteList);
        }
        // Save in Shared Preferences
        return putStringInPreferences(activity,favoriteList,"favorites");
    }
    public static List<String> getFavoriteList(Activity activity){
        String favoriteList = getStringFromPreferences(activity,null,"favorites");
        System.out.println("Inside SharedPreferencesExtension, getFavoriteList, favoriteList: " + favoriteList);
        return convertStringToList(favoriteList);
    }

    public static List<ProductItem> getFavoriteProductsList(Activity activity){
        List<ProductItem> productsList;
        String favoriteList;
        favoriteList = getStringFromPreferences(activity,null,"favorites");
        System.out.println("Inside SharedPreferencesExtension, getFavoriteList, favoriteList: " + favoriteList);
        productsList = convertJsonToProductItems(favoriteList);
        return productsList;

    }
    public static String getFavoriteProductsList_Json(Activity activity) {
        String favoriteList;
        favoriteList = getStringFromPreferences(activity, null, "favorites");
        System.out.println("Inside SharedPreferencesExtension, getFavoriteList, favoriteList: " + favoriteList);
        return favoriteList;
    }
    public static boolean removeFavoriteProductsList(Activity activity) {
        // Clear out the favoriteList
        String favoriteList = "";
        System.out.println("Inside SharedPreferencesExtension, removeFavoriteProductsList, favoriteList:" + favoriteList);
        // Save in Shared Preferences
        return putStringInPreferences(activity, favoriteList, "favorites");
    }

    private static boolean putStringInPreferences(Activity activity,String mien,String key){
        SharedPreferences sharedPreferences = activity.getSharedPreferences("save", MODE_PRIVATE);//activity.getPreferences(MODE_PRIVATE);
        System.out.println("Inside SharedPreferencesExtension, putStringInPreferences, sharedPreferences: " + sharedPreferences);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        System.out.println("Inside SharedPreferencesExtension, putStringInPreferences, editor: " + editor);
        editor.putString(key, mien);
        editor.commit();
        return true;
    }

    private static String getStringFromPreferences(Activity activity,String defaultValue,String key){
        SharedPreferences sharedPreferences = activity.getSharedPreferences("save", MODE_PRIVATE);//activity.getPreferences(MODE_PRIVATE);
        System.out.println("Inside SharedPreferencesExtension, getStringFromPreferences, sharedPreferences: " + sharedPreferences);
        String temp = sharedPreferences.getString(key, defaultValue);
        System.out.println("Inside SharedPreferencesExtension, getStringFromPreferences, temp: " + temp);
        return temp;
    }

    private static List<String> convertStringToList(String str){
        System.out.println("Inside SharedPreferencesExtension, convertStringToArray, str: " + str);
        List<String> list = Arrays.asList(str.split(","));
        System.out.println("Inside SharedPreferencesExtension, convertStringToArray, list: " + list);
        return list;
    }

    private static List<ProductItem> convertJsonToProductItems(String str){
        List<ProductItem> lst = null;
        try {
            JSONArray jsonArr = new JSONArray(str);
            System.out.println("Inside SharedPreferencesExtension convertJsonToObject, inside try jsonArr:" + jsonArr);
            String products = jsonArr.toString();
            System.out.println("Inside SharedPreferencesExtension convertJsonToObject, inside try products:" + products);
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(products).getAsJsonArray();
            lst =  new ArrayList<ProductItem>();
            for(final JsonElement json: array){
                ProductItem entity = new Gson().fromJson(json, ProductItem.class);
                lst.add(entity);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return lst;
    }
}
