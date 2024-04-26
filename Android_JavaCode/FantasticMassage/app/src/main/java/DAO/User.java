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
 * Created by mien.nguyen on 7/1/2017.
 */

public class User implements Serializable {
    @SerializedName("userCk")
    private int 	userCk;
    @SerializedName("userId")
    private String 	userId;
    @SerializedName("password")
    private String password;
    @SerializedName("phone")
    private String phone;
    @SerializedName("category")
    private String category;
    @SerializedName("description")
    private String description;

    public User(){

    }

    public User(int userCk, String userId, String password,
                String phone, String category, String description){
        this.userCk = userCk;
        this.password = password;
        this.phone = phone;
        this.category = category;
        this.description = description;
    }

    public int getUserCk(){
        return userCk;
    }
    public void setUserCk(int userCk){
        this.userCk = userCk;
    }
    public String getUserId(){
        return userId;
    }
    public void setUserId(String userId){
        this.userId = userId;
    }
    public String getPassword(){
        return password;
    }
    public void setPassword(String password){
        this.password = password;
    }
    public String getPhone(){
        return phone;
    }
    public void setPhone(String phone){
        this.phone = phone;
    }
    public String getCategory(){
        return category;
    }
    public void setCategory(String category){
        this.category = category;
    }
    public String getDescription(){
        return description;
    }
    public void setDescription(String description){
        this.description = description;
    }
    public static List<Integer> fromJsonToJava(String userCkList) throws Exception {
        List<Integer> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(userCkList).getAsJsonArray();
            lst =  new ArrayList<Integer>();
            for(final JsonElement json: array){
                Integer entity = new Gson().fromJson(json, Integer.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }
        return lst;
    }
}
