package DAO;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class BrainTree_CreditCard implements Serializable {
    private String card_type;
    private String card_billing_address;
    private String card_holder;
    private String card_bin;
    private String card_is_commercial;
    private String card_country_issurance;
    private String card_debit;
    private String card_expiration_date;
    private String card_expiration_month;
    private String card_expiration_year;
    private Boolean card_is_expired;
    private String card_last_4digit;
    private String card_masked_number;
    private String card_issuing_bank;
    private String card_customer_id;
    private String card_unique_identifier;

    public static String BRAINTREE_CARD_TYPE = "card_type";
    public static String BRAINTREE_CARD_BILLING_ADD = "card_billing_address";
    public static String BRAINTREE_CARD_HOLDER = "card_holder";
    public static String BRAINTREE_CARD_BIN = "card_bin";
    public static String BRAINTREE_CARD_ISCOMMERCIAL = "card_is_commercial";
    public static String BRAINTREE_CARD_COUNTRY_ISSURANCE = "card_country_issurance";
    public static String BRAINTREE_CARD_DEBIT = "card_debit";
    public static String BRAINTREE_CARD_EXPIRATION_DATE = "card_expiration_date";
    public static String BRAINTREE_CARD_EXPIRATION_MONTH = "card_expiration_month";
    public static String BRAINTREE_CARD_EXPIRATION_YEAR = "card_expiration_year";
    public static String BRAINTREE_CARD_IS_EXPIRED = "card_is_expired";
    public static String BRAINTREE_CARD_LAST_4DIGIT = "card_last_4digit";
    public static String BRAINTREE_CARD_CVV = "card_cvv";
    public static String BRAINTREE_CARD_MASKED_NUMBER = "card_masked_number";
    public static String BRAINTREE_CARD_ISSUING_BANK = "card_issuing_bank";
    public static String BRAINTREE_CARD_CUSTOMER_ID = "card_customer_id";
    public static String BRAINTREE_CARD_UNIQUE_IDENTIFER = "card_unique_identifier";
    public BrainTree_CreditCard(){

    };
    public BrainTree_CreditCard(String cardType,
                                String cardBillingAddress,
                                String cardHolder,
                                String cardBin,
                                String isCommercial,
                                String countryOfIssurance,
                                String debit,
                                String expirationDate,
                                String expirationMonth,
                                String expirationYear,
                                Boolean isExpired,
                                String last4Digit,
                                String maskedNumber,
                                String issuingBank,
                                String customerId,
                                String uniqueIdentifier){
        this.card_type = cardType;
        this.card_billing_address = cardBillingAddress;
        this.card_holder = cardHolder;
        this.card_bin = cardBin;
        this.card_is_commercial = isCommercial;
        this.card_country_issurance = countryOfIssurance;
        this.card_debit = debit;
        this.card_expiration_date = expirationDate;
        this.card_expiration_month = expirationMonth;
        this.card_expiration_year = expirationYear;
        this.card_is_expired = isExpired;
        this.card_last_4digit = last4Digit;
        this.card_masked_number = maskedNumber;
        this.card_issuing_bank = issuingBank;
        this.card_customer_id = customerId;
        this.card_unique_identifier = uniqueIdentifier;
    };
    public String getCardType(){
        return this.card_type;
    }
    public void setCardType(String card_type){
        this.card_type = card_type;
    }
    public String getCardBillingAddres(){
        return this.card_billing_address ;
    }
    public void setCardBillingAddress(String card_billing_address){
        this.card_billing_address  = card_billing_address;
    }
    public String getCardHolder(){
        return this.card_holder ;
    }
    public void setCardHolder(String card_holder){
        this.card_holder  = card_holder;
    }
    public String getCardBin(){
        return this.card_bin ;
    }
    public void setCardBin(String card_bin){
        this.card_bin  = card_bin;
    }
    public String getCardIsCommercial(){
        return this.card_is_commercial ;
    }
    public void setCardIsCommercial(String card_is_commercial){
        this.card_is_commercial  = card_is_commercial;
    }
    public String getCardCountryOfIssurance(){
        return this.card_country_issurance ;
    }
    public void setCardCountryOfIssurance(String card_country_issurance){
        this.card_country_issurance  = card_country_issurance;
    }
    public String getCardDebit(){
        return this.card_debit ;
    }
    public void setCardDebit(String card_debit){
        this.card_debit  = card_debit;
    }
    public String getCardExpirationDate(){
        return this.card_expiration_date ;
    }
    public void setCardExpirationDate(String card_expiration_date){
        this.card_expiration_date  = card_expiration_date;
    }
    public String getCardExpirationMonth(){
        return this.card_expiration_month ;
    }
    public void setCardExpirationMonth(String card_expiration_month){
        this.card_expiration_month  = card_expiration_month;
    }
    public String getCardExpirationYear(){
        return this.card_expiration_year ;
    }
    public void setCardExpirationYear(String card_expiration_year){
        this.card_expiration_year  = card_expiration_year;
    }
    public Boolean getCardIsExpired(){
        return this.card_is_expired ;
    }
    public void setCardIsExpired(Boolean card_is_expired){
        this.card_is_expired  = card_is_expired;
    }
    public String getCardLast4Digit(){
        return this.card_last_4digit ;
    }
    public void setCardLast4Digit(String card_last_4digit){
        this.card_last_4digit  = card_last_4digit;
    }
    public String getCardMaskedNumber(){
        return this.card_masked_number ;
    }
    public void setCardMaskedNumber(String card_masked_number){
        this.card_masked_number  = card_masked_number;
    }
    public String getCardIssuingBank(){
        return this.card_issuing_bank ;
    }
    public void setCardIssuingBank(String card_issuing_bank){
        this.card_issuing_bank  = card_issuing_bank;
    }
    public String getCardCustomerId(){
        return this.card_customer_id ;
    }
    public void setCardCustomerId(String card_customer_id){
        this.card_customer_id  = card_customer_id;
    }
    public String getCardUniqueIdentifier(){
        return this.card_unique_identifier ;
    }
    public void setCardUniqueIdentifier(String card_unique_identifier){
        this.card_unique_identifier  = card_unique_identifier;
    }
    public JSONObject fromJavaToJson(){
        JSONObject jsonCreditCard = new JSONObject();
        try {
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_TYPE, card_type);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_BILLING_ADD, card_billing_address);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_HOLDER, card_holder);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_BIN, card_bin);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_ISCOMMERCIAL, card_is_commercial);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_COUNTRY_ISSURANCE, card_country_issurance);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_DEBIT, card_debit);
            //jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_EXPIRATION_DATE, expirationDate);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_EXPIRATION_MONTH, card_expiration_month);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_EXPIRATION_YEAR, card_expiration_year);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_IS_EXPIRED, String.valueOf(card_is_expired));
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_LAST_4DIGIT, card_last_4digit);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_MASKED_NUMBER, card_masked_number);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_ISSUING_BANK, card_issuing_bank);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_CUSTOMER_ID, card_customer_id);
            jsonCreditCard.put(BrainTree_CreditCard.BRAINTREE_CARD_UNIQUE_IDENTIFER, card_unique_identifier);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return jsonCreditCard;
    }
    public static List<BrainTree_CreditCard> fromJsonToJava(String creditCardList) throws Exception {
        List<BrainTree_CreditCard> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(creditCardList).getAsJsonArray();
            lst =  new ArrayList<BrainTree_CreditCard>();
            for(final JsonElement json: array){
                BrainTree_CreditCard entity = new Gson().fromJson(json, BrainTree_CreditCard.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}
