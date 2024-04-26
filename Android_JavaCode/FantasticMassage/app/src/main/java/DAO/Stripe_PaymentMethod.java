package DAO;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import fantasticmassage.com.Stripe_GetArtistPaymentMethodAsync;
import fantasticmassage.com.Stripe_LoadAccountAsync;

public class Stripe_PaymentMethod {
    private int 	paymentMethodCk;
    private int 	customerCk;
    private String 	stripeAccountId;
    private String 	paymentOption;
    private String 	accountType;
    private String	bankName;
    private String	routingNo;
    private String 	bankAccountNo;
    public Stripe_PaymentMethod(){

    }
    public Stripe_PaymentMethod(int customerCk, String stripeAccountId, String paymentOption,
                                String accountType, String bankName, String routingNo, String bankAccountNo){
        this.customerCk 		= customerCk;
        this.stripeAccountId 	= stripeAccountId;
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
    public static List<Stripe_PaymentMethod> fromJsonToJava(String paymentMethodList) throws Exception {
        List<Stripe_PaymentMethod> lst = new ArrayList<Stripe_PaymentMethod>();
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(paymentMethodList).getAsJsonArray();
            System.out.println("Inside fromJasonToJava, array: " + array);
            for(final JsonElement json: array){
                Stripe_PaymentMethod entity = new Gson().fromJson(json, Stripe_PaymentMethod.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
    public static String getStripeAccountId(int custCk, Context context){
        String accountId = null;
        Stripe_GetArtistPaymentMethodAsync stripeGetArtistPaymentMethodAsync = new Stripe_GetArtistPaymentMethodAsync(context);
        try {
            ArrayList<Stripe_PaymentMethod> stripePaymentMethods = stripeGetArtistPaymentMethodAsync.execute(custCk).get();
            if (!stripePaymentMethods.isEmpty()) {
                Stripe_PaymentMethod stripePaymentMethod = stripePaymentMethods.get(0);
                if (stripePaymentMethod != null) {
                    accountId = stripePaymentMethod.getStripeAccountId();
                }
            }
        } catch (ExecutionException|InterruptedException e) {
            e.printStackTrace();
        }
        return accountId;
    }
    public static Boolean isStripeAccountDetailsSubmitted(String accountId, Context context){
        String stripeAccount = null;
        Stripe_LoadAccountAsync stripe_loadAccountAsync = new Stripe_LoadAccountAsync(context);
        try {
            stripeAccount = stripe_loadAccountAsync.execute(accountId).get();
            String accountJson = stripeAccount.substring(stripeAccount.indexOf("JSON:") + 5);
            JSONObject jsonObject = new JSONObject(accountJson);
            String detailsSubmitted = jsonObject.getString("details_submitted");
            if (detailsSubmitted.equals("true"))
                return true;
        } catch (ExecutionException |InterruptedException| JSONException e) {
            e.printStackTrace();
        }
        return false;
    }
}
