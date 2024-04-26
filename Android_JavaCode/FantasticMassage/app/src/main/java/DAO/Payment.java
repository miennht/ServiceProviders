package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Payment implements Serializable {
    @SerializedName("paymentCk")
    private int paymentCk;
    @SerializedName("customerCk")
    private int  customerCk;
    @SerializedName("orderCk")
    private int orderCk;
    @SerializedName("cardCk")
    private int cardCk;
    @SerializedName("brainTreePaymentMethod")
    private String brainTreePaymentMethod;
    @SerializedName("brainTreePaymentAmount")
    private BigDecimal brainTreePaymentAmount;
    @SerializedName("brainTreeTransactionId")
    private String brainTreeTransactionId;
    @SerializedName("brainTreeTransactionStatus")
    private String brainTreeTransactionStatus;
    @SerializedName("brainTreeTransactionCreatedDt")
    private Date brainTreeTransactionCreatedDt;
    @SerializedName("brainTreeIsRefunded")
    private Boolean brainTreeIsRefunded;
    @SerializedName("otherDetails")
    private String otherDetails;

    public Payment(){}
    public Payment(int paymentCk,
                   int customerCk,
                   int orderCk,
                   int cardCk,
                   String brainTreePaymentMethod,
                   BigDecimal brainTreePaymentAmount,
                   String brainTreeTransactionId,
                   String brainTreeTransactionStatus,
                   Date brainTreeTransactionCreatedDt,
                   Boolean brainTreeIsRefunded,
                   String otherDetails){
        this.paymentCk 	= paymentCk;
        this.customerCk = customerCk;
        this.orderCk	= orderCk;
        this.cardCk 	= cardCk;
        this.brainTreePaymentMethod = brainTreePaymentMethod;
        this.brainTreePaymentAmount = brainTreePaymentAmount;
        this.brainTreeTransactionId = brainTreeTransactionId;
        this.brainTreeTransactionStatus = brainTreeTransactionStatus;
        this.brainTreeTransactionCreatedDt = brainTreeTransactionCreatedDt;
        this.brainTreeIsRefunded		= brainTreeIsRefunded;
        this.otherDetails 				= otherDetails;
    }
    public int getPaymentCk(){
        return paymentCk;
    }
    public void setPaymentCk(int ck){
        paymentCk = ck;
    }
    public int getCustomerCk(){
        return customerCk;
    }
    public void setCustomerCk(int ck){
        customerCk = ck;
    }
    public int getOrderCk(){
        return orderCk;
    }
    public void setOrderCk(int ck){
        orderCk = ck;
    }
    public int getCardCk(){
        return cardCk;
    }
    public void setCardCk(int ck){
        cardCk = ck;
    }
    public String getBrainTreePaymentMethod(){
        return brainTreePaymentMethod;
    }
    public void setBrainTreePaymentMethod(String brainTreePaymentMethod){
        this.brainTreePaymentMethod = brainTreePaymentMethod;
    }
    public BigDecimal getBrainTreePaymentAmount(){
        return brainTreePaymentAmount;
    }
    public void setBrainTreePaymentAmount(BigDecimal brainTreePaymentAmount){
        this.brainTreePaymentAmount = brainTreePaymentAmount;
    }
    public String getBrainTreeTransactionId(){
        return brainTreeTransactionId;
    }
    public void setBrainTreeTransactionId(String brainTreeTransactionId){
        this.brainTreeTransactionId= brainTreeTransactionId;
    }
    public String getBrainTreeTransactionStatus(){
        return brainTreeTransactionStatus;
    }
    public void setBrainTreeTransactionStatus(String brainTreeTransactionStatus){
        this.brainTreeTransactionStatus = brainTreeTransactionStatus;
    }
    public Date getBrainTreeTransactionCreatedDt(){
        return brainTreeTransactionCreatedDt;
    }
    public void setBrainTreeTransactionCreatedDt(Date brainTreeTransactionCreatedDt){
        this.brainTreeTransactionCreatedDt = brainTreeTransactionCreatedDt;
    }
    public Boolean getBrainTreeIsRefunded(){
        return brainTreeIsRefunded;
    }
    public void setBrainTreeIsRefunded(Boolean brainTreeIsRefunded){
        this.brainTreeIsRefunded = brainTreeIsRefunded;
    }
    public String getOtherDetails(){
        return otherDetails;
    }
    public void setOtherDetails(String otherDetails){
        this.otherDetails = otherDetails;
    }
    public static List<Payment> fromJsonToJava(String paymentList) throws Exception {
        List<Payment> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(paymentList).getAsJsonArray();
            lst =  new ArrayList<Payment>();
            for(final JsonElement json: array){
                Payment entity = new Gson().fromJson(json, Payment.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }
        return lst;
    }
}
