package com.fms.dto;

import java.math.BigDecimal;
import java.util.Date;

public class Transaction{
	private int 	transactionCk;
	private int 	orderCk;
	private int 	customerCk;
    private int 	userCk;
    private int 	transactionTypeCk;
    private int 	accountCk;
    private Date 	transactionDt;
    private String 	transactionDesc;
    private String 	transactionData;
    private boolean transactionDeleted;

    public Transaction(){}
    public Transaction(int 	transactionCk,
				    int 	orderCk,
				    int 	customerCk,
				    int 	userCk,
				    int 	transactionTypeCk,
				    int 	accountCk,
				    Date 	transactionDt,
				    String 	transactionDesc,
				    String 	transactionData,
				    boolean transactionDeleted){
    	this.transactionCk 		= transactionCk;
    	this.orderCk			= orderCk;
    	this.customerCk 		= customerCk;
    	this.userCk 			= userCk;
    	this.transactionTypeCk 	= transactionTypeCk;
    	this.accountCk 			= accountCk;
    	this.transactionDt 		= transactionDt;
    	this.transactionDesc 	= transactionDesc;
    	this.transactionData 	= transactionData;
    	this.transactionDeleted = transactionDeleted;
    }
    public int getTransactionCk(){
        return this.transactionCk;
    }
    public void setTransactionCk(int transactionCk){
    	this.transactionCk = transactionCk;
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
    public int getUserCk(){
        return userCk;
    }
    public void setUserCk(int ck){
    	userCk = ck;
    }
    public int getTransactionTypeCk(){
        return transactionTypeCk;
    }
    public void setTransactionTypeCk(int ck){
    	transactionTypeCk = ck;
    }
    public int getAccountCk(){
        return accountCk;
    }
    public void setAccountCk(int ck){
    	accountCk = ck;
    }
    public Date getTransactionDt(){
        return transactionDt;
    }
    public void setTransactionDt(Date transactionDt){
    	this.transactionDt = transactionDt;
    }

    public String getTransactionDesc(){
        return transactionDesc;
    }
    public void setTransactionDesc(String transactionDesc){
    	this.transactionDesc= transactionDesc;
    }
    public String getTransactionData(){
        return transactionData;
    }
    public void setTransactionData(String transactionData){
    	this.transactionData= transactionData;
    }
    public boolean getTransactionDeleted(){
        return transactionDeleted;
    }
    public void setTransactionDeleted(boolean transactionDeleted){
    	this.transactionDeleted = transactionDeleted;
    }
}
