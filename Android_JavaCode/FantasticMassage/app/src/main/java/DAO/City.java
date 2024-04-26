package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Mien on 1/4/2018.
 */

public class City implements Comparable<City> {

    @SerializedName("cityID")
    private int cityID;
    @SerializedName("cityName")
    private String cityName;
    @SerializedName("stateID")
    private int stateID;
    public City(){}
    public City(int cityID, String cityName, int stateID) {
        this.cityID = cityID;
        this.cityName = cityName;
        this.stateID = stateID;
    }

    public int getCityID() {
        return cityID;
    }

    public void setCityID(int cityID) {
        this.cityID = cityID;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public int getStateID() {
        return stateID;
    }

    public void setStateID(int stateID) {
        this.stateID = stateID;
    }

    @Override
    public String toString() {
        return cityName;
    }

    @Override
    public int compareTo(City another) {
        return this.cityID - another.getCityID();//ascending order
           //return another.getCityID() - this.cityID;//descending order
    }
    public City getCityFromList(ArrayList<City> cityList, String cityName){
        if (cityList!=null && !cityName.equals(null)) {
            for (City c : cityList) {
                if (c.getCityName().equals(cityName)) {
                    return c;
                }
            }
        }
        return null;
    }
    public static List<City> fromJsonToJava_City(String cityList) throws Exception {
        List<City> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(cityList).getAsJsonArray();
            lst =  new ArrayList<City>();
            for(final JsonElement json: array){
                City entity = new Gson().fromJson(json, City.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert jason to java error [fromJasonToJava()]", e);
        }
        return lst;
    }

}
