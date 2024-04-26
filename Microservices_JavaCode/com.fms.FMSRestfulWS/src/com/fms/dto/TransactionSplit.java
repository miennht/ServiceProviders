package com.fms.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.sql.Date;//import java.util.Date;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

public class TransactionSplit implements Serializable {
	@SerializedName("transactionSplitCk")
    private int transactionSplitCk;
    @SerializedName("transactionSplitIndex")
    private int transactionSplitIndex;
    @SerializedName("transactionCk")
    private int  transactionCk;
    @SerializedName("accountCk")
    private int accountCk;
    @SerializedName("transactionSplitDt")
    private Date transactionSplitDt;
    @SerializedName("transactionSplitName")
    private String transactionSplitName;
    @SerializedName("transactionSplitQty")
    private int transactionSplitQty;
    @SerializedName("transactionSplitPrice")
    private BigDecimal transactionSplitPrice;
    @SerializedName("transactionSplitAmt")
    private BigDecimal transactionSplitAmt;
    @SerializedName("transactionSplitNativeAmt")
    private BigDecimal transactionSplitNativeAmt;
    @SerializedName("transactionSplitDeleted")
    private Boolean transactionSplitDeleted;
    @SerializedName("modifyUser")
    private String modifyUser;
    public TransactionSplit(){}

    public TransactionSplit(
    		int transactionSplitIndex
            ,int transactionCk
            ,int accountCk
            ,Date transactionSplitDt
            ,String transactionSplitName
            ,int transactionSplitQty
            ,BigDecimal transactionSplitPrice
            ,BigDecimal transactionSplitAmt
            ,BigDecimal transactionSplitNativeAmt
            ,Boolean transactionSplitDeleted
            ,String modifyUser){
        this.transactionSplitIndex      = transactionSplitIndex;
        this.transactionCk              = transactionCk;
        this.accountCk                  = accountCk;
        this.transactionSplitDt         = transactionSplitDt;
        this.transactionSplitName       = transactionSplitName;
        this.transactionSplitQty        = transactionSplitQty;
        this.transactionSplitPrice      = transactionSplitPrice;
        this.transactionSplitAmt		= transactionSplitAmt;
        this.transactionSplitNativeAmt  = transactionSplitNativeAmt;
        this.transactionSplitDeleted    = transactionSplitDeleted;
        this.modifyUser                 = modifyUser;
    }
    public int getTransactionSplitCk(){
        return this.transactionSplitCk;
    }
    public void setTransactionSplitCk(int transactionSplitCk){
        this.transactionSplitCk = transactionSplitCk;
    }
    public int getTransactionSplitIndex(){
        return this.transactionSplitIndex;
    }
    public void setTransactionSplitIndex(int transactionSplitIndex){
        this.transactionSplitIndex = transactionSplitIndex;
    }
    public int getTransactionCk(){
        return this.transactionCk;
    }
    public void setTransactionCk(int transactionCk){
        this.transactionCk = transactionCk;
    }
    public int getAccountCk(){
        return this.accountCk;
    }
    public void setAccountCk(int accountCk){
        this.accountCk = accountCk;
    }
    public Date getTransactionSplitDt(){
        return this.transactionSplitDt;
    }
    public void setTransactionSplitDt(Date transactionSplitDt){
        this.transactionSplitDt = transactionSplitDt;
    }
    public String getTransactionSplitName(){
        return this.transactionSplitName;
    }
    public void setTransactionSplitName(String transactionSplitName){
        this.transactionSplitName = transactionSplitName;
    }
    public int getTransactionSplitQty(){
        return this.transactionSplitQty;
    }
    public void setTransactionSplitQty(int transactionSplitQty){
        this.transactionSplitQty = transactionSplitQty;
    }
    public BigDecimal getTransactionSplitPrice(){
        return this.transactionSplitPrice;
    }
    public void setTransactionSplitPrice(BigDecimal transactionSplitPrice){
        this.transactionSplitPrice = transactionSplitPrice;
    }
    public BigDecimal getTransactionSplitAmt(){
        return this.transactionSplitAmt;
    }
    public void setTransactionSplitAmt(BigDecimal transactionSplitAmt){
        this.transactionSplitAmt = transactionSplitAmt;
    }
    public BigDecimal getTransactionSplitNativeAmt(){
        return this.transactionSplitNativeAmt;
    }
    public void setTransactionSplitNativeAmt(BigDecimal transactionSplitNativeAmt){
        this.transactionSplitNativeAmt = transactionSplitNativeAmt;
    }
    public Boolean getTransactionSplitDeleted(){
        return this.transactionSplitDeleted;
    }
    public void setTransactionSplitDeleted(Boolean transactionSplitDeleted){
        this.transactionSplitDeleted = transactionSplitDeleted;
    }
    public String getModifyUser(){
        return this.modifyUser;
    }
    public void setModifyUser(String modifyUser){
        this.modifyUser = modifyUser;
    }
    public static List<TransactionSplit> fromJsonToJava(String tranSplitsList) throws Exception {
    	List<TransactionSplit> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(tranSplitsList).getAsJsonArray();
            System.out.println("Inside fromJasonToJava, jsonArray: " + array);
            lst =  new ArrayList<TransactionSplit>();
            for(final JsonElement json: array){

                System.out.println("Inside fromJasonToJava, jsonElement: " + json);
            	TransactionSplit entity = new Gson().fromJson(json, TransactionSplit.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}

