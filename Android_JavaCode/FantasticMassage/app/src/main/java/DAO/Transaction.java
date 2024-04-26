package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Transaction implements Serializable {
    @SerializedName("transactionCk")
    private int transactionCk;
    @SerializedName("orderCk")
    private int orderCk;
    @SerializedName("userCk")
    private int userCk;
    @SerializedName("customerCk")
    private int  customerCk;
    @SerializedName("transactionTypeCk")
    private int transactionTypeCk;
    @SerializedName("accountCk")
    private int accountCk;
    @SerializedName("transactionDt")
    private Date transactionDt;
    @SerializedName("transactionDes")
    private String transactionDes;
    @SerializedName("transactionData")
    private String transactionData;
    @SerializedName("transactionDeleted")
    private Boolean transactionDeleted;
    @SerializedName("modifyTranUser")
    private String modifyTranUser;
    public Transaction(){}

    public Transaction(int orderCk, int userCk, int  customerCk, int transactionTypeCk, int accountCk,
                       Date transactionDt, String transactionDes, String transactionData, Boolean transactionDeleted, String modifyTranUser){
        this.orderCk            = orderCk;
        this.userCk             = userCk;
        this.customerCk         = customerCk;
        this.transactionTypeCk  = transactionTypeCk;
        this.accountCk          = accountCk;
        this.transactionDt      = transactionDt;
        this.transactionDes     = transactionDes;
        this.transactionData    = transactionData;
        this.transactionDeleted = transactionDeleted;
        this.modifyTranUser     = modifyTranUser;
    }
    public int getTransactionCk(){
        return transactionCk;
    }
    public void setTransactionCk(int transactionCk){
        transactionCk = transactionCk;
    }
    public int getOrderCk(){
        return orderCk;
    }
    public void setOrderCk(int orderCk){
        orderCk = orderCk;
    }
    public int getUserCk(){
        return userCk;
    }
    public void setUserCk(int userCk){
        userCk = userCk;
    }
    public int getCustomerCk(){
        return customerCk;
    }
    public void setCustomerCk(int customerCk){
        customerCk = customerCk;
    }
    public int getTransactionTypeCk(){
        return transactionTypeCk;
    }
    public void setTransactionTypeCk(int transactionTypeCk){
        transactionTypeCk = transactionTypeCk;
    }
    public int getAccountCk(){
        return accountCk;
    }
    public void setAccountCk(int accountCk){
        accountCk = accountCk;
    }
    public Date getTransactionDt(){
        return transactionDt;
    }
    public void setTransactionDt(Date transactionDt){
        transactionDt = transactionDt;
    }
    public String getTransactionDes(){
        return transactionDes;
    }
    public void setTransactionDes(String transactionDes){
        transactionDes = transactionDes;
    }
    public String getTransactionData(){
        return transactionData;
    }
    public void setTransactionData(String transactionData){
        transactionData = transactionData;
    }
    public Boolean getTransactionDeleted(){
        return transactionDeleted;
    }
    public void setTransactionDeleted(Boolean transactionDeleted){
        transactionDeleted = transactionDeleted;
    }
    public String getModifyTranUser(){
        return modifyTranUser;
    }
    public void setModifyTranUser(String modifyTranUser){
        modifyTranUser = modifyTranUser;
    }
    public static List<Transaction> fromJsonToJava(String transactionList) throws Exception {
        List<Transaction> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(transactionList).getAsJsonArray();
            System.out.println("Inside fromJasonToJava, array: " + array);
            lst =  new ArrayList<Transaction>();
            for(final JsonElement json: array){
                Transaction entity = new Gson().fromJson(json, Transaction.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}
