package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import org.json.JSONObject;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Mien on 8/2/2018.
 */

public class OrderDetails implements Serializable {
    //OrderDetails's properties
    @SerializedName("orderCk")
    private int orderCk;

    @SerializedName("orderDetailsCk")
    private int orderDetailsCk;

    @SerializedName("productCk")
    private int productCk;

    @SerializedName("orderDetailsQuantity")
    private int orderDetailsQuantity;

    @SerializedName("orderDetailsFee")
    private BigDecimal orderDetailsFee;

    @SerializedName("orderDetailsTotal")
    private BigDecimal orderDetailsTotal;

    @SerializedName("orderDetailsComments")
    private String orderDetailsComments;

    public OrderDetails(){}

    public OrderDetails(int orderCk, int orderDetailsCk, int productCk,
                        int orderDetailsQuantity, BigDecimal orderDetailsFee, BigDecimal orderDetailsTotal,
                        String orderDetailsComments){
        this.orderCk                = orderCk;
        this.orderDetailsCk         = orderDetailsCk;
        this.productCk              = productCk;
        this.orderDetailsQuantity   = orderDetailsQuantity;
        this.orderDetailsFee        = orderDetailsFee;
        this.orderDetailsTotal      = orderDetailsTotal;
        this.orderDetailsComments   = orderDetailsComments;
    }
    public int getOrderCk(){
        return orderCk;
    }
    public void setOrderCk(int ck){
        orderCk = ck;
    }
    public int getOrderDetailsCk(){
        return orderDetailsCk;
    }
    public void setOrderDetailsCk(int ck){
        orderDetailsCk = ck;
    }
    public int getProductCk(){
        return productCk;
    }
    public void setProductCk(int ck){
        productCk = ck;
    }
    public int getOrderDetailsQuantity(){
        return orderDetailsQuantity;
    }
    public void setOrderDetailsQuantity(int quantity){
        orderDetailsQuantity = quantity;
    }
    public BigDecimal getOrderDetailsFee(){
        return orderDetailsFee;
    }
    public void setOrderDetailsFee(BigDecimal amount){
        orderDetailsFee = amount;
    }
    public BigDecimal getOrderDetailsTotal(){
        return orderDetailsTotal;
    }
    public void setOrderDetailsTotal(BigDecimal amount){
        orderDetailsTotal = amount;
    }
    public String getOrderDetailsComments(){
        return orderDetailsComments;
    }
    public void setOrderDetailsComments(String comments){
        orderDetailsComments = comments;
    }
    public static List<OrderDetails> fromJsonToJava(String orderDetailsList) throws Exception {
        List<OrderDetails> lst;
        Gson gson = new Gson();
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(orderDetailsList).getAsJsonArray();
            System.out.println("Inside fromJasonToJava, array: " + array);
            lst = new ArrayList<>();
            if(array.size()!=0) {//This if condition doesn't work. If the array is [], it'll throw exception
                //Value is not null
                for (final JsonElement json : array) {
                    JSONObject jsonObject = new JSONObject(String.valueOf(json));
                    System.out.println("Inside fromJasonToJava, jsonObject:" + jsonObject);
                    OrderDetails entity = gson.fromJson(String.valueOf(jsonObject), OrderDetails.class);
                    lst.add(entity);
                }
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }
        return lst;
    }
    public static String fromJavaToJson(List<OrderDetails> orderDetailsList) throws Exception {
        String result;
        Gson gson = new Gson();
        result = gson.toJson(orderDetailsList);
        System.out.println("fromJavaToJson, result: " + result);
        return result;
    }
}

