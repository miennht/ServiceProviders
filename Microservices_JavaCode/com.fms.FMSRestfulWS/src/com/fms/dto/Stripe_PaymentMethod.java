package com.fms.dto;

public class Stripe_PaymentMethod {
	private int 	paymentMethodCk;
	private int 	customerCk;
	private String 	stripeAccountId;
	private String 	stripeAccountType;
	private Boolean stripeAccountCapabilities_CardPayments;
	private Boolean stripeAccountCapabilities_Transfers;
	private String 	paymentOption;
	private String 	accountType;
	private String	bankName;
	private String	routingNo;
	private String 	bankAccountNo;
	public Stripe_PaymentMethod(){
		
	}
	public Stripe_PaymentMethod(int customerCk, String stripeAccountId, String stripeAccountType, 
			Boolean stripeAccountCapability_CardPayment, Boolean stripeAccountCapability_Transfer,
			String paymentOption, String accountType, String bankName, String routingNo, String bankAccountNo){
		this.customerCk 		= customerCk;
		this.stripeAccountId 	= stripeAccountId;
		this.stripeAccountType  = stripeAccountType;
		this.stripeAccountCapabilities_CardPayments = stripeAccountCapability_CardPayment;
		this.stripeAccountCapabilities_Transfers = stripeAccountCapability_Transfer;
		this.paymentOption		= paymentOption;
		this.accountType		= accountType;
		this.bankName			= bankName;
		this.routingNo			= routingNo;
		this.bankAccountNo		= bankAccountNo;
		
	}
	public int getPaymentMethodCk(){
        return paymentMethodCk;
    }
    public void setPaymentMethodCk(int ck){
        paymentMethodCk = ck;
    }
    public int getCustomerCk(){
        return customerCk;
    }
    public void setCustomerCk(int ck){
        customerCk = ck;
    }
    public String getStripeAccountId(){
        return stripeAccountId;
    }
    public void setStripeAccountId(String accountId){
    	this.stripeAccountId = accountId;
    }
    public String getStripeAccountType(){
        return stripeAccountType;
    }
    public void setStripeAccountType(String stripeAccountType){
    	this.stripeAccountType = stripeAccountType;
    }
    public Boolean getStripeAccountCapabilities_CardPayments(){
        return stripeAccountCapabilities_CardPayments;
    }
    public void setStripeAccountCapabilities_CardPayments(Boolean stripeAccountCapability_CardPayment){
    	this.stripeAccountCapabilities_CardPayments = stripeAccountCapability_CardPayment;
    }
    public Boolean getStripeAccountCapabilities_Transfers(){
        return stripeAccountCapabilities_Transfers;
    }
    public void setStripeAccountCapabilities_Transfers(Boolean stripeAccountCapability_Transfer){
    	this.stripeAccountCapabilities_Transfers = stripeAccountCapability_Transfer;
    }
    public String getPaymentOption(){
        return paymentOption;
    }
    public void setPaymentOption(String paymentOption){
    	this.paymentOption = paymentOption;
    }
    public String getAccountType(){
        return accountType;
    }
    public void setAccountType(String accountType){
    	this.accountType = accountType;
    }
    public String getBankName(){
        return bankName;
    }
    public void setBankName(String bankName){
    	this.bankName = bankName;
    }
    public String getRoutingNo(){
        return routingNo;
    }
    public void setRoutingNo(String routingNo){
    	this.routingNo = routingNo;
    }
    public String getBankAccountNo(){
        return bankAccountNo;
    }
    public void setBankAccountNo(String bankAccountNo){
    	this.bankAccountNo = bankAccountNo;
    }
}
