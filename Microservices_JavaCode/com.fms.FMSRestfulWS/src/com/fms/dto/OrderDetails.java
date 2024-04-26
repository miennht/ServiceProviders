package com.fms.dto;

import java.math.BigDecimal;

public class OrderDetails {
	//OrderDetails's properties
    private int orderCk;
    private int orderDetailsCk;
    private int productCk;
    private int orderDetailsQuantity;
    private BigDecimal orderDetailsFee;
    private BigDecimal orderDetailsTotal;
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

}