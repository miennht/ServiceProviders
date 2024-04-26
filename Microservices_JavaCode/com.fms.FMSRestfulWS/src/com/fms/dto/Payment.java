package com.fms.dto;

import java.math.BigDecimal;
import java.util.Date;

public class Payment {
	private int paymentCk;
	private int customerCk;
    private int orderCk;
    private int cardCk;
    private String brainTreePaymentMethod;
    private BigDecimal brainTreePaymentAmount;
    private String brainTreeTransactionId;
    private String brainTreeTransactionStatus;
    private Date brainTreeTransactionCreatedDt;
    private Boolean brainTreeIsRefunded;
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
}