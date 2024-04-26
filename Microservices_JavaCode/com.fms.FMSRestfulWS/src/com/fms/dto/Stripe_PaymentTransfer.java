package com.fms.dto;

public class Stripe_PaymentTransfer {
	private int 	paymentTransferCk;
	private String 	transferGroup;
	private int		paymentIndex;
	private String 	stripeTransferId; 
	private String 	stripeAccountId;  
	private String 	stripePaymentId; 
	private String 	stripeChargeId;
	public Stripe_PaymentTransfer(){
		
	}
	public Stripe_PaymentTransfer(
								String 	transferGroup,
								int		paymentIndex,
								String 	stripeTransferId,
								String 	stripeAccountId, 
								String 	stripePaymentId,
								String 	stripeChargeId){
		this.transferGroup 		= transferGroup;
		this.paymentIndex		= paymentIndex;
		this.stripeTransferId	= stripeTransferId;
		this.stripeAccountId	= stripeAccountId;
		this.stripePaymentId	= stripePaymentId;
		this.stripeChargeId		= stripeChargeId;
	}
	public int getPaymentTransferCk(){
        return this.paymentTransferCk;
    }
    public void setPaymentTransferCk(int paymentTransferCk){
    	this.paymentTransferCk = paymentTransferCk;
    }
    public String getTransferGroup(){
        return this.transferGroup;
    }
    public void setTransferGroup(String transferGroup){
    	this.transferGroup = transferGroup;
    }
    public int getPaymentIndex(){
        return this.paymentIndex;
    }
    public void setPaymentIndex(int paymentIndex){
    	this.paymentIndex = paymentIndex;
    }
    public String getStripeTransferId(){
        return this.stripeTransferId;
    }
    public void setStripeTransferId(String stripeTransferId){
    	this.stripeTransferId = stripeTransferId;
    }
    public String getStripeAccountId(){
        return this.stripeAccountId;
    }
    public void setStripeAccountId(String stripeAccountId){
    	this.stripeAccountId = stripeAccountId;
    }
    public String getStripePaymentId(){
        return this.stripePaymentId;
    }
    public void setStripePaymentId(String stripePaymentId){
    	this.stripePaymentId = stripePaymentId;
    }
    public String getStripeChargeId(){
        return this.stripeChargeId;
    }
    public void setStripeChargeId(String stripeChargeId){
    	this.stripeChargeId = stripeChargeId;
    }
}
