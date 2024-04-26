package com.fms.dto;

import org.json.JSONException;
import org.json.JSONObject;

public class BrainTree_Transaction {
	public static String BRAINTREE_TRANSACTION_ID = "transaction_id";
	public static String BRAINTREE_TRANSACTION_AMOUNT = "amount";
	public static String BRAINTREE_TRANSACTION_STATUS = "status";
	public static String BRAINTREE_TRANSACTION_TYPE = "type";
	public static String BRAINTREE_TRANSACTION_BILLING_ADDRESS = "billing_address";
	public static String BRAINTREE_TRANSACTION_SHIPPING_ADDRESS = "shipping_address";	
	public static String BRAINTREE_TRANSACTION_SHIPPING_AMOUNT = "shipping_amount";
	public static String BRAINTREE_TRANSACTION_TAX_AMOUNT = "tax_amount";
	public static String BRAINTREE_TRANSACTION_CREATED_DATE = "created_date";
	public static String BRAINTREE_TRANSACTION_CURRENCY = "currency";	
	public static String BRAINTREE_TRANSACTION_AVS_ERROR_RESPONSE_CODE = "avs_response_code";
	public static String BRAINTREE_TRANSACTION_CVV_RESPONSE_CODE = "cvv_response_code";
	public static String BRAINTREE_TRANSACTION_PROCESSOR_RESPONSE_TYPE = "processor_response_type";
	public static String BRAINTREE_TRANSACTION_PROCESSOR_RESPONSE_CODE = "processor_response_code";
	public static String BRAINTREE_TRANSACTION_GATEWAY_REJECT_REASON = "gateway_reject_reason";
	public static String BRAINTREE_TRANSACTION_AUTHORIZATION_ADJUSTMENTS = "authorization_adjustments";
	public static String BRAINTREE_TRANSACTION_AUTHORIZATION_EXPIRES_AT = "authorization_expires_at";	
	public static String BRAINTREE_TRANSACTION_AUTHORIZATION_TRANSACTION_ID = "authorization_transaction_id";
	public static String BRAINTREE_TRANSACTION_DISCOUNTs = "discounts";
	public static String BRAINTREE_TRANSACTION_DISPUTES = "disputes";
	public static String BRAINTREE_TRANSACTION_LINE_ITEMS = "line_items";
	public static String BRAINTREE_TRANSACTION_ORDER_ID = "order_id";
	public static String BRAINTREE_TRANSACTION_PURCHASE_ORDER_ID = "purchase_order_id";
	public static String BRAINTREE_TRANSACTION_PAYMENT_INSTRUMENT_TYPE = "payment_instrument_type";
	public static String BRAINTREE_TRANSACTION_INTERACTION_STATUS = "braintree_interaction_status";
	public static String BRAINTREE_TRANSACTION_INTERACTION_MSG = "braintree_interaction_msg";
	public static String BRAINTREE_TRANSACTION_CREDITCARD = "credit_card";
	public static String BRAINTREE_TRANSACTION_REFUND_IDS = "refund_ids";
	public static String BRAINTREE_TRANSACTION_REFUNDED_TRANSACTION_ID = "refunded_transaction_id";
	public static String BRAINTREE_TRANSACTION_ERROR_ID = "error_id";
	public static String BRAINTREE_TRANSACTION_ERROR_MSG = "error_message";
	public static String BRAINTREE_TRANSACTION_CREDITCARD_VALIDATION_STS = "credit_card_validation_STS";
	public static String BRAINTREE_TRANSACTION_PROCESSOR_RESPONSE_TXT = "processor_response_txt";
	public static String BRAINTREE_TRANSACTION_SUBMIT_FOR_SETTLEMENT = "The transaction submission has a status of";
	
	public String transaction_id;
    private String amount;
    private String status;
    private String type;
    private String billing_address;
    private String shipping_address;
    private String shipping_amount;
    private String tax_amount;
    private String created_date;
    private String currency;
    private String avs_response_code;
    private String cvv_response_code;
    private String processor_response_type;
    private String processor_response_code;
    private String gateway_reject_reason;
    private String authorization_adjustments;
    private String authorization_expires_at;
    private String authorization_transaction_id;
    private String discounts;
    private String disputes;
    private String line_items;
    private String order_id;
    private String purchase_order_id;
    private String payment_instrument_type;
    private String credit_card;
    //private String refund_ids_list;
    //private String refunded_transaction_id;
    private String braintree_interaction_status;

    public BrainTree_Transaction(){

    }
    public BrainTree_Transaction(String transactionId,
                                 String amount,
                                 String status,
                                 String type,
                                 String billingAddress,
                                 String shippingAddress,
                                 String shippingAmount,
                                 String taxAmount,
                                 String createdDate,
                                 String currency,
                                 String avsResponseCode,
                                 String cvvResponseCode,
                                 String processorResponseType,
                                 String processorResponseCode,
                                 String gatewayRejectReason,
                                 String authorizationAdjustments,
                                 String authorizationExpiredAt,
                                 String authorizationTransactionId,
                                 String discounts,
                                 String disputes,
                                 String lineItems,
                                 String orderId,
                                 String purchaseOrderId,
                                 String paymentInstrumentType,
                                 String creditCard){
        this.transaction_id=transactionId;
        this.amount=amount;
        this.status=status;
        this.type=type;
        this.billing_address=billingAddress;
        this.shipping_address=shippingAddress;
        this.shipping_amount=shippingAmount;
        this.tax_amount=taxAmount;
        this.created_date=createdDate;
        this.currency=currency;
        this.avs_response_code=avsResponseCode;
        this.cvv_response_code=cvvResponseCode;
        this.processor_response_type=processorResponseType;
        this.processor_response_code=processorResponseCode;
        this.gateway_reject_reason=gatewayRejectReason;
        this.authorization_adjustments=authorizationAdjustments;
        this.authorization_expires_at=authorizationExpiredAt;
        this.authorization_transaction_id=authorizationTransactionId;
        this.discounts=discounts;
        this.disputes=disputes;
        this.line_items=lineItems;
        this.order_id=orderId;
        this.purchase_order_id=purchaseOrderId;
        this.payment_instrument_type=paymentInstrumentType;
        this.credit_card=creditCard;
    }
	
	public static JSONObject constructJson(String transactionId,
										String amount,
										String status,
										String type,
										String billingAddress,
										String shippingAddress,	
										String shippingAmount,
										String taxAmount,
										String createdDate,
										String currency,	
										String avsErrorResponseCode,
										String cvvResponseCode,
										String processorResponseType,
										String processorResponseCode,
										String gatewayRejectReason,
										String authorizationAdjustments,
										String authorizationExpiredAt,	
										String authorizationTransactionId,
										String discounts,
										String disputes,
										String lineItems,
										String orderId,
										String purchaseOrderId,
										String paymentInstrumentType,
										JSONObject creditCard,
										//String creditCard,
										String refundIdsList,
										String refundedTransactionId,
										String braintreeInteractionStatus){
		JSONObject jsonResult = new JSONObject();
		try {
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_ID, transactionId);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_AMOUNT, amount);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_STATUS, status);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_TYPE, type);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_CREDITCARD, creditCard);//strCreditCard or jsonCreditCard doesn't work here
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_BILLING_ADDRESS, billingAddress);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_SHIPPING_ADDRESS, shippingAddress);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_SHIPPING_AMOUNT, shippingAmount);//null
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_TAX_AMOUNT, taxAmount);//null
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_CREATED_DATE, createdDate);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_CURRENCY, currency);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_PAYMENT_INSTRUMENT_TYPE, paymentInstrumentType);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_AVS_ERROR_RESPONSE_CODE, avsErrorResponseCode);//null
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_CVV_RESPONSE_CODE, cvvResponseCode);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_PROCESSOR_RESPONSE_TYPE, processorResponseType);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_PROCESSOR_RESPONSE_CODE, processorResponseCode);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_GATEWAY_REJECT_REASON, gatewayRejectReason);//null
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_AUTHORIZATION_ADJUSTMENTS, authorizationAdjustments);//empty
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_AUTHORIZATION_EXPIRES_AT, authorizationExpiredAt);	
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_AUTHORIZATION_TRANSACTION_ID, authorizationTransactionId);//null
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_DISCOUNTs, discounts);//empty
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_DISPUTES, disputes);//empty
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_LINE_ITEMS, lineItems);//empty
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_ORDER_ID, orderId);//null
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_PURCHASE_ORDER_ID, purchaseOrderId);//null
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_REFUND_IDS, refundIdsList);//null
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_REFUNDED_TRANSACTION_ID, refundedTransactionId);//null
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS, braintreeInteractionStatus);//null
		} catch (JSONException e) {
			e.printStackTrace();
		}
		System.out.println("Inside BrainTree_Transaction, constructJson, jsonResult: " + jsonResult);
		return jsonResult;
	}
}
