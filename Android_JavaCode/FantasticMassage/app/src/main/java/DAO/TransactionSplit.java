package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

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
            , int transactionCk
            , int accountCk
            , Date transactionSplitDt
            , String transactionSplitName
            , int transactionSplitQty
            , BigDecimal transactionSplitPrice
            , BigDecimal transactionSplitAmt
            , BigDecimal transactionSplitNativeAmt
            , Boolean transactionSplitDeleted
            , String modifyUser){
        this.transactionSplitIndex      = transactionSplitIndex;
        this.transactionCk              = transactionCk;
        this.accountCk                  = accountCk;
        this.transactionSplitDt         = transactionSplitDt;
        this.transactionSplitName       = transactionSplitName;
        this.transactionSplitQty        = transactionSplitQty;
        this.transactionSplitPrice      = transactionSplitPrice;
        this.transactionSplitAmt        = transactionSplitAmt;
        this.transactionSplitNativeAmt  = transactionSplitNativeAmt;
        this.transactionSplitDeleted    = transactionSplitDeleted;
        this.modifyUser                 = modifyUser;
    }

    public int getTransactionSplitIndex(){
        return transactionSplitIndex;
    }
    public void setTransactionSplitIndex(int transactionSplitIndex){
        transactionSplitIndex = transactionSplitIndex;
    }
    public int getTransactionCk(){
        return transactionCk;
    }
    public void setTransactionCk(int transactionCk){
        transactionCk = transactionCk;
    }
    public int getAccountCk(){
        return accountCk;
    }
    public void setAccountCk(int accountCk){
        accountCk = accountCk;
    }
    public Date getTransactionSplitDt(){
        return transactionSplitDt;
    }
    public void setTransactionSplitDt(Date transactionSplitDt){
        transactionSplitDt = transactionSplitDt;
    }
    public String getTransactionSplitName(){
        return transactionSplitName;
    }
    public void setTransactionSplitName(String transactionSplitName){
        transactionSplitName = transactionSplitName;
    }
    public int getTransactionSplitQty(){
        return transactionSplitQty;
    }
    public void setTransactionSplitQty(int transactionSplitQty){
        transactionSplitQty = transactionSplitQty;
    }
    public BigDecimal getTransactionSplitPrice(){
        return transactionSplitPrice;
    }
    public void setTransactionSplitPrice(BigDecimal transactionSplitPrice){
        transactionSplitPrice = transactionSplitPrice;
    }
    public BigDecimal getTransactionSplitAmt(){
        return transactionSplitAmt;
    }
    public void setTransactionSplitAmt(BigDecimal transactionSplitAmt){
        transactionSplitAmt = transactionSplitAmt;
    }
    public BigDecimal getTransactionSplitNativeAmt(){
        return transactionSplitNativeAmt;
    }
    public void setTransactionSplitNativeAmt(BigDecimal transactionSplitNativeAmt){
        transactionSplitNativeAmt = transactionSplitNativeAmt;
    }
    public Boolean getTransactionSplitDeleted(){
        return transactionSplitDeleted;
    }
    public void setTransactionSplitDeleted(Boolean transactionSplitDeleted){
        transactionSplitDeleted = transactionSplitDeleted;
    }
    public String getModifyUser(){
        return modifyUser;
    }
    public void setModifyUser(String modifyUser){
        modifyUser = modifyUser;
    }
    public static List<TransactionSplit> fromJsonToJava(String transactionSplitList) throws Exception {
        List<TransactionSplit> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(transactionSplitList).getAsJsonArray();
            lst =  new ArrayList<TransactionSplit>();
            for(final JsonElement json: array){
                TransactionSplit entity = new Gson().fromJson(json, TransactionSplit.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}

