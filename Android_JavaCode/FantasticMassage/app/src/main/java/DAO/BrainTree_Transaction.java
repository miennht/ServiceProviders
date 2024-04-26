package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

public class BrainTree_Transaction {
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
    public String getTransactionId(){
        return this.transaction_id;
    }
    public void setTransactionId(String transaction_id){
        this.transaction_id = transaction_id;
    }
    public String getAmount(){
        return this.amount;
    }
    public void setAmount(String amount){
        this.amount = amount;
    }
    public String getStatus(){
        return this.status;
    }
    public void setStatus(String status){
        this.status = status;
    }
    public String getType(){
        return this.type;
    }
    public void setType(String type){
        this.type = type;
    }
    public String getBillingAddress(){
        return this.billing_address;
    }
    public void setBillingAddress(String billing_address){
        this.billing_address = billing_address;
    }
    public String getShippingAddress(){
        return this.shipping_address;
    }
    public void setShippingAddress(String shipping_address){
        this.shipping_address = shipping_address;
    }
    public String getShippingAmount(){
        return this.shipping_amount;
    }
    public void setShippingAmount(String shipping_amount){
        this.shipping_amount = shipping_amount;
    }
    public String getTaxAmount(){
        return this.tax_amount;
    }
    public void setTaxAmount(String tax_amount){
        this.tax_amount = tax_amount;
    }
    public String getCreatedDate(){
        return this.created_date;
    }
    public void setCreatedDate(String created_date){
        this.created_date = created_date;
    }
    public String getCurrency(){
        return this.currency;
    }
    public void setCurrency(String currency){
        this.currency = currency;
    }
    public String getAvsResponseCode(){
        return this.avs_response_code;
    }
    public void setAvsResponseCode(String avs_response_code){
        this.avs_response_code = avs_response_code;
    }
    public String getCvvResponseCode(){
        return this.cvv_response_code;
    }
    public void setCvvResponseCode(String cvv_response_code){
        this.cvv_response_code = cvv_response_code;
    }
    public String getProcessorResponseType(){
        return this.processor_response_type;
    }
    public void setProcessorResponseType(String processor_response_type){
        this.processor_response_type = processor_response_type;
    }
    public String getProcessorResponseCode(){
        return this.processor_response_code;
    }
    public void setProcessorResponseCode(String processor_response_code){
        this.processor_response_code = processor_response_code;
    }
    public String getGatewayRejectReason(){
        return this.gateway_reject_reason;
    }
    public void getGatewayRejectReason(String gateway_reject_reason){
        this.gateway_reject_reason = gateway_reject_reason;
    }
    public String getAuthorizationAdjustments(){
        return this.authorization_adjustments;
    }
    public void getAuthorizationAdjustments(String authorization_adjustments){
        this.authorization_adjustments = authorization_adjustments;
    }
    public String getAuthorizationExpireAt(){
        return this.authorization_expires_at;
    }
    public void setAuthorizationExpireAt(String authorization_expires_at){
        this.authorization_expires_at = authorization_expires_at;
    }
    public String getAuthorizationTransactionId(){
        return this.authorization_transaction_id;
    }
    public void setAuthorizationTransactionId(String authorization_transaction_id){
        this.authorization_transaction_id = authorization_transaction_id;
    }
    public String getDiscounts(){
        return this.discounts;
    }
    public void setDiscounts(String discounts){
        this.discounts = discounts;
    }
    public String getDisputes(){
        return this.disputes;
    }
    public void setDisputes(String disputes){
        this.disputes = disputes;
    }
    public String getLineItems(){
        return this.line_items;
    }
    public void setLineItems(String line_items){
        this.line_items = line_items;
    }
    public String getOrderId(){
        return this.order_id;
    }
    public void setOrderId(String order_id){
        this.order_id = order_id;
    }
    public String getPurchaseOrderId(){
        return this.purchase_order_id;
    }
    public void setPurchaseOrderId(String purchase_order_id){
        this.purchase_order_id = purchase_order_id;
    }
    public String getPaymentInstrumentType(){
        return this.payment_instrument_type;
    }
    public void setPaymentInstrumentType(String payment_instrument_type){
        this.payment_instrument_type = payment_instrument_type;
    }
    public String getCreditCard(){
        return this.credit_card;
    }
    public void setCreditCard(String credit_card){
        this.credit_card = credit_card;
    }
    public String getBraintreeInteractionStatus(){
        return this.braintree_interaction_status;
    }
    public void setBraintreeInteractionStatus(String credit_card){
        this.braintree_interaction_status = braintree_interaction_status;
    }

    public static List<BrainTree_Transaction> fromJsonToJava(String transactionList) throws Exception {
        List<BrainTree_Transaction> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(transactionList).getAsJsonArray();
            System.out.println("Inside fromJasonToJava, array: " + array);
            lst =  new ArrayList<BrainTree_Transaction>();
            for(final JsonElement json: array){
                BrainTree_Transaction entity = new Gson().fromJson(json, BrainTree_Transaction.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}
