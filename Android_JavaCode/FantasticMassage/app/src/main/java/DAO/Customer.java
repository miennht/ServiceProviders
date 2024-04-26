package DAO;

import android.content.Context;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.concurrent.ExecutionException;

import fantasticmassage.com.LoadCustomerAsync_ByCustomerCk;
import fantasticmassage.com.LoadCustomerAsync_ByUserId;

/**
 * Created by mien.nguyen on 5/15/2017.
 */

public class Customer implements Serializable {
    //Constants for customer properties in an ArrayList
    public static final int ARR_CUST_CK         = 0;
    public static final int ARR_USER_ID         = 1;
    public static final int ARR_CUST_LAST_NAME  = 2;
    public static final int ARR_CUST_FIRST_NAME = 3;
    public static final int ARR_CUST_TITLE      = 4;
    public static final int ARR_CUST_SEX        = 5;
    public static final int ARR_CUST_PHOTO      = 6;
    public static final int ARR_CUST_BIRTHDAY   = 7;
    public static final int ARR_CUST_EMAIL      = 8;
    public static final int ARR_CUST_MOBILE     = 9;
    public static final int ARR_CUST_ADD1       = 10;
    public static final int ARR_CUST_ADD2       = 11;
    public static final int ARR_CUST_CITY       = 12;
    public static final int ARR_CUST_STATE      = 13;
    public static final int ARR_CUST_ZIP        = 14;
    public static final int ARR_CUST_COUNTY     = 15;
    public static final int ARR_CUST_COUNTRY    = 16;
    public static final int ARR_CUST_LAT        = 17;
    public static final int ARR_CUST_LNG        = 18;
    public static final int ARR_CUST_MODIFY_USER= 19;
    public static final int ARR_CUST_PHOTO_ID   = 20;

    //Constants for customer's photo properties in an ArrayList
    public static final int ARR_FILE_NAME           = 0;
    public static final int ARR_FILE_EXTENSION      = 1;
    public static final int ARR_PHOTO_MODIFY_USER   = 2;
    public static final int ARR_PHOTO_ID            = 3;
    public static final int ARR_PHOTO_BITMAP        = 4;
    public static final int ARR_FILE_DIR            = 5;
    public static final int ARR_S3_BUCKET           = 6;

    // Customer properties
    @SerializedName("customerCk")
    private int customerCk;
    @SerializedName("customerPhotoId")
    private int customerPhotoId;
    @SerializedName("userId")
    private String 	userId;
    @SerializedName("customerLastName")
    private String 	customerLastName;
    @SerializedName("customerFirstName")
    private String 	customerFirstName;
    @SerializedName("customerTitle")
    private String 	customerTitle;
    @SerializedName("customerSex")
    private String 	customerSex;
    @SerializedName("customerBirthday")
    private String 	customerBirthday;
    @SerializedName("customerEmail")
    private String 	customerEmail;
    @SerializedName("customerMobile")
    private String 	customerMobile;
    @SerializedName("customerAdd1")
    private String 	customerAdd1;
    @SerializedName("customerAdd2")
    private String 	customerAdd2;
    @SerializedName("customerCity")
    private String 	customerCity;
    @SerializedName("customerState")
    private String 	customerState;
    @SerializedName("customerZip")
    private String 	customerZip;
    @SerializedName("customerCounty")
    private String 	customerCounty;
    @SerializedName("customerCountry")
    private String 	customerCountry;
    @SerializedName("customerLat")
    private Double  customerLat;
    @SerializedName("customerLng")
    private Double  customerLng;

    public Customer(){

    }

    public Customer(int customerCk,
                    String userId,
                    String customerLastName,
                    String customerFirstName,
                    String customerTitle,
                    String customerSex,
                    int customerPhotoId,
                    String customerBirthday,
                    String customerEmail,
                    String customerMobile,
                    String customerAdd1,
                    String customerAdd2,
                    String customerCity,
                    String customerState,
                    String customerZip,
                    String customerCounty,
                    String customerCountry,
                    Double customerLat,
                    Double customerLng){
        this.customerCk = customerCk;
        this.userId = userId;
        this.customerLastName = customerLastName;
        this.customerFirstName = customerFirstName;
        this.customerTitle = customerTitle;
        this.customerSex = customerSex;
        this.customerPhotoId = customerPhotoId;
        this.customerBirthday = customerBirthday;
        this.customerEmail = customerEmail;
        this.customerMobile = customerMobile;
        this.customerAdd1 = customerAdd1;
        this.customerAdd2 = customerAdd2;
        this.customerCity = customerCity;
        this.customerState = customerState;
        this.customerZip = customerZip;
        this.customerCounty = customerCounty;
        this.customerCountry = customerCountry;
        this.customerLat = customerLat;
        this.customerLng = customerLng;
    }

    public int getCustomerCk(){
        return customerCk;
    }
    public void setCustomerCk(int customerCk){
        this.customerCk = customerCk;
    }
    public String getUserId(){
        return userId;
    }
    public void setUserId(String userId){
        this.userId = userId;
    }
    public String getLastName(){
        return customerLastName;
    }
    public void setLastName(String customerLastName){
        this.customerLastName = customerLastName;
    }
    public String getFirstName(){
        return customerFirstName;
    }
    public void setFirstName(String customerFirstName){
        this.customerFirstName = customerFirstName;
    }
    public String getTitle(){
        return customerTitle;
    }
    public void setTitle(String customerTitle){
        this.customerTitle = customerTitle;
    }
    public String getSex(){
        return customerSex;
    }
    public void setSex(String customerSex){
        this.customerSex = customerSex;
    }
    public int getPhotoId(){
        return customerPhotoId;
    }
    public void setPhotoId(int customerPhotoId){
        this.customerPhotoId = customerPhotoId;
    }
    public String getBirthday(){
        return customerBirthday;
    }
    public void setBirthday(String customerBirthday){
        this.customerBirthday = customerBirthday;
    }
    public String getEmail(){
        return customerEmail;
    }
    public void setEmail(String customerEmail){
        this.customerEmail = customerEmail;
    }
    public String getMobile(){
        return customerMobile;
    }
    public void setMobile(String customerMobile){
        this.customerMobile = customerMobile;
    }
    public String getAdd1(){
        return customerAdd1;
    }
    public void setAdd1(String customerAdd1){
        this.customerAdd1 = customerAdd1;
    }
    public String getAdd2(){
        return customerAdd2;
    }
    public void setAdd2(String customerAdd2){
        this.customerAdd2 = customerAdd2;
    }
    public String getCity(){
        return customerCity;
    }
    public void setCity(String customerCity){
        this.customerCity = customerCity;
    }
    public String getState(){
        return customerState;
    }
    public void setState(String customerState){
        this.customerState = customerState;
    }
    public String getZip(){
        return customerZip;
    }
    public void setZip(String customerZip){
        this.customerZip = customerZip;
    }
    public String getCounty(){
        return customerCounty;
    }
    public void setCounty(String customerCounty){
        this.customerCounty = customerCounty;
    }
    public String getCountry(){
        return customerCountry;
    }
    public void setCountry(String customerCountry){
        this.customerCountry = customerCountry;
    }
    public Double getLat(){
        return customerLat;
    }
    public void setLat(Double customerLat){
        this.customerLat = customerLat;
    }
    public Double getLng(){
        return customerLng;
    }
    public void setLng(Double customerLng){
        this.customerLng = customerLng;
    }
    public static Customer getCustomer(Context context, int customerCk) throws ExecutionException, InterruptedException {
        Customer customer;
        LoadCustomerAsync_ByCustomerCk loadCustomerAsync_byCustomerCk = new LoadCustomerAsync_ByCustomerCk(context);
        customer = loadCustomerAsync_byCustomerCk.execute(customerCk).get();
        return customer;
    }

}
