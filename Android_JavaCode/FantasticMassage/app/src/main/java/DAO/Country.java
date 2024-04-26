package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Created by Mien on 1/1/2018.
 */

public class Country implements Comparator<Country> {

    @SerializedName("countryID")
    private int countryID;

    @SerializedName("countryName")
    private String countryName;

    @SerializedName("countrySortName")
    private String countrySortName;

    public Country() {
    }

    public Country(int countryID, String countryName) {
        this.countryID = countryID;
        this.countryName = countryName;
    }
    public Country(String countryName) {
        this.countryName = countryName;
    }
    public int getCountryID() {
        return countryID;
    }

    public void setCountryID(int countryID) {
        this.countryID = countryID;
    }

    public String getCountryName() {
        return countryName;
    }

    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    public String getCountryShortName() {
        return countrySortName;
    }

    public void setCountrySortName(String countrySortName) {
        this.countrySortName = countrySortName;
    }

    @Override
    public String toString() {
        return countryName;
    }

    @Override
    public int compare(Country lhs, Country rhs) {
        return lhs.getCountryName().compareTo(rhs.getCountryName());
    }

    public Country getCountryFromList(ArrayList<Country> countryList, String countryName){
        if (countryList!=null && !countryName.equals(null)) {
            for (Country c : countryList) {
                if (c.getCountryName().equals(countryName)) {
                    return c;
                }
            }
        }

        return null;
    }

    public static List<Country> fromJsonToJava_Country(String countryList) throws Exception {
        List<Country> lst;
        try {
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(countryList).getAsJsonArray();
            lst = new ArrayList<Country>();
            for (final JsonElement json : array) {
                Country entity = new Gson().fromJson(json, Country.class);
                lst.add(entity);
            }
        } catch (Exception e) {
            throw new Exception("Convert jason to java error [fromJasonToJava()]", e);
        }
        return lst;
    }
}