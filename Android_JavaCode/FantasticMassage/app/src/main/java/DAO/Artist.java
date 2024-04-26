package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by mien.nguyen on 5/15/2017.
 */

public class Artist implements Serializable{
    //Constants for artist property position in an ArrayList - For loadArtistAsync_WithinRadius
    public static final int ARR_PRODUCT_CAT = 0;
    public static final int ARR_BEGIN_PRICE = 1;
    public static final int ARR_END_PRICE = 2;
    public static final int ARR_CURRENT_LAT = 3;
    public static final int ARR_CURRENT_LNG = 4;
    public static final int ARR_DISTANCE = 5;

    public static final int ART_WITHIN_BOUNDS_PRODUCT_CAT = 0;
    public static final int ART_WITHIN_BOUNDS_BEGIN_PRICE = 1;
    public static final int ART_WITHIN_BOUNDS_END_PRICE = 2;
    public static final int ART_WITHIN_BOUNDS_NE_LAT = 3;
    public static final int ART_WITHIN_BOUNDS_NE_LNG = 4;
    public static final int ART_WITHIN_BOUNDS_SW_LAT = 5;
    public static final int ART_WITHIN_BOUNDS_SW_LNG = 6;
    //Artist properties
    @SerializedName("artistCk")
    private int artistCk;
    @SerializedName("product")
    ProductItem product;
    @SerializedName("customer")
    Customer customer;
    public Artist(){

    }
    public Artist(int artistCk, ProductItem product, Customer customer){
        this.artistCk =  artistCk;
        this.product = product;
        this.customer = customer;
    }
    public int getArtistCk(){
        return artistCk;
    }
    public void setArtistCk(int artistCk){
        this.artistCk = artistCk;
    }
    public ProductItem getProduct(){
        return product;
    }
    public void setProduct(ProductItem product){
        this.product = product;
    }
    public Customer getCustomer(){
        return customer;
    }
    public void setCustomer(Customer customer){
        this.customer = customer;
    }
    public static List<Artist> fromJsonToJava(String artistList) throws Exception {
        List<Artist> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(artistList).getAsJsonArray();
            lst =  new ArrayList<Artist>();
            for(final JsonElement json: array){
                Artist entity = new Gson().fromJson(json, Artist.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}
