package com.fms.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

public class Order {
    //Order's properties
    private int orderCk;
    private int customerCk;
    private Date orderPlacedDt;
    private String orderPlacedAddress;
    private BigDecimal orderTotalAmt;
    private String orderStatus;
    private Date orderPaidDt;
    private Date orderDeliveredDt;
    private Date orderActualDeliveredDt;
    private String orderComments;

    public Order(){}

    public Order(int orderCk, int customerCk, Date orderPlacedDt,
                 String orderPlacedAddress, BigDecimal orderTotalAmt, String orderStatus,
                 Date orderPaidDt, Date orderDeliveredDt, Date orderActualDeliveredDt, String orderComments){
        this.orderCk        = orderCk;
        this.customerCk     = customerCk;
        this.orderPlacedDt  = orderPlacedDt;
        this.orderPlacedAddress = orderPlacedAddress;
        this.orderTotalAmt  = orderTotalAmt;
        this.orderStatus    = orderStatus;
        this.orderPaidDt    = orderPaidDt;
        this.orderDeliveredDt   = orderDeliveredDt;
        this.orderActualDeliveredDt   = orderActualDeliveredDt;
        this.orderComments  = orderComments;
    }
    public int getOrderCk(){
        return orderCk;
    }
    public void setOrderCk(int ck){
        orderCk = ck;
    }
    public int getCustomerCk(){
        return customerCk;
    }
    public void setCustomerCk(int ck){
        customerCk = ck;
    }
    public Date getOrderPlacedDt(){
        return orderPlacedDt;
    }
    public void setOrderPlacedDt(Date date){
        orderPlacedDt = date;
    }
    public String getOrderPlacedAddress(){
        return orderPlacedAddress;
    }
    public void setOrderPlacedAddress(String address){
        orderPlacedAddress = address;
    }
    public BigDecimal getOrderTotalAmt(){
        return orderTotalAmt;
    }
    public void setOrderTotalAmt(BigDecimal amount){
        orderTotalAmt = amount;
    }
    public String getOrderStatus(){
        return orderStatus;
    }
    public void setOrderStatus(String status){
        orderStatus = status;
    }
    public Date getOrderPaidDt(){
        return orderPaidDt;
    }
    public void setOrderPaidDt(Date date){
        orderPaidDt = date;
    }
    public Date getOrderDeliveredDt(){
        return orderDeliveredDt;
    }
    public void setOrderDeliveredDt(Date date){
        orderDeliveredDt = date;
    }
    public Date getOrderActualDeliveredDt(){
        return orderActualDeliveredDt;
    }
    public void setOrderActualDeliveredDt(Date date){
        orderActualDeliveredDt = date;
    }
    public String getOrderComments(){
        return orderComments;
    }
    public void setOrderComments(String comments){
        orderComments = comments;
    }
    public static List<Order> fromJsonToJava(String orderList) throws Exception {
        List<Order> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(orderList).getAsJsonArray();
            System.out.println("Inside fromJasonToJava, array: " + array);
            lst =  new ArrayList<Order>();
            for(final JsonElement json: array){
                Order entity = new Gson().fromJson(json, Order.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}
