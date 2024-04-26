package com.fms.dto;

import org.json.JSONException;
import org.json.JSONObject;

public class BrainTree_PaymentMethod {
	private int 	paymentMethodCk;
	private int 	customerCk;
	private String 	braintreePaymentMethodType;
	//private JSONObject 	braintreeCreditCard;
	private BrainTree_CreditCard braintreeCreditCard;
	public BrainTree_PaymentMethod(){
		
	}
	public BrainTree_PaymentMethod(int customerCk, String braintreePaymentMethodType, BrainTree_CreditCard braintreeCreditCard){
		this.customerCk 				= customerCk;
		this.braintreePaymentMethodType	= braintreePaymentMethodType;
		this.braintreeCreditCard 		= braintreeCreditCard;
	}
	public static JSONObject constructJson(	int customerCk,
											String braintreePaymentMethodType,
											JSONObject braintreeCreditCard){
		JSONObject jsonResult = new JSONObject();
		try {
			jsonResult.put("customer_ck", customerCk);
			jsonResult.put("braintree_payment_method_type", braintreePaymentMethodType);
			jsonResult.put("braintree_credit_card", braintreeCreditCard);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return jsonResult;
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
    public String getBraintreePaymentMethodType(){
        return braintreePaymentMethodType;
    }
    public void setBraintreePaymentMethodType(String braintreePaymentMethodType){
    	this.braintreePaymentMethodType = braintreePaymentMethodType;
    }
    public BrainTree_CreditCard getBraintreeCreditCard(){
        return braintreeCreditCard;
    }
    public void setBraintreePaymentMethodString(BrainTree_CreditCard braintreeCreditCard){
    	this.braintreeCreditCard = braintreeCreditCard;
    }
    
}
