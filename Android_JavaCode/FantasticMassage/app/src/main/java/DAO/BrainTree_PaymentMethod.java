package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class BrainTree_PaymentMethod implements Serializable{
    @SerializedName("paymentMethodCk")
    private int 	paymentMethodCk;
    @SerializedName("customerCk")
    private int 	customerCk;
    @SerializedName("braintreePaymentMethodType")
    private String 	braintreePaymentMethodType;
    @SerializedName("braintreeCreditCard")
    private BrainTree_CreditCard braintreeCreditCard;

    public static String BRAINTREE_PAYMENT_METHOD_CK = "paymentMethodCk";
    public static String BRAINTREE_PAYMENT_METHOD_CUSTOMER_CK = "customerCk";
    public static String BRAINTREE_PAYMENT_METHOD_TYPE = "braintreePaymentMethodType";
    public static String BRAINTREE_PAYMENT_METHOD_CREDIT_CARD = "braintreeCreditCard";
    public BrainTree_PaymentMethod(){

    }
    public BrainTree_PaymentMethod(int customerCk, String braintreePaymentMethodType, BrainTree_CreditCard braintreeCreditCard){
        this.customerCk 				= customerCk;
        this.braintreePaymentMethodType	= braintreePaymentMethodType;
        this.braintreeCreditCard 	    = braintreeCreditCard;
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
    public void setBraintreeCreditCard(BrainTree_CreditCard braintreeCreditCard){
        this.braintreeCreditCard = braintreeCreditCard;
    }
    public static List<BrainTree_PaymentMethod> fromJsonToJava(String braintreePaymentMethodList) throws Exception {
        List<BrainTree_PaymentMethod> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(braintreePaymentMethodList).getAsJsonArray();
            System.out.println("Inside fromJasonToJava, array: " + array);
            lst =  new ArrayList<BrainTree_PaymentMethod>();
            for(final JsonElement json: array){
                BrainTree_PaymentMethod entity = new Gson().fromJson(json, BrainTree_PaymentMethod.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }
        return lst;
    }
    public JSONObject fromJavaToJson() {
        JSONObject jsonPaymentMethod = new JSONObject();
        JSONObject jsonCreditCard = braintreeCreditCard.fromJavaToJson();
        try {
            jsonPaymentMethod.put(BrainTree_PaymentMethod.BRAINTREE_PAYMENT_METHOD_CK, paymentMethodCk);
            jsonPaymentMethod.put(BrainTree_PaymentMethod.BRAINTREE_PAYMENT_METHOD_CUSTOMER_CK, customerCk);
            jsonPaymentMethod.put(BrainTree_PaymentMethod.BRAINTREE_PAYMENT_METHOD_TYPE, braintreePaymentMethodType);
            jsonPaymentMethod.put(BrainTree_PaymentMethod.BRAINTREE_PAYMENT_METHOD_CREDIT_CARD, jsonCreditCard);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return jsonPaymentMethod;
    }
}
