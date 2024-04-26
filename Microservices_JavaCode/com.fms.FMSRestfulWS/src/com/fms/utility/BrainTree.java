package com.fms.utility;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.braintreegateway.Address;
import com.braintreegateway.AndroidPayCard;
import com.braintreegateway.ApplePayCard;
import com.braintreegateway.AuthorizationAdjustment;
import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.ClientTokenRequest;
import com.braintreegateway.CreditCard;
import com.braintreegateway.CreditCard.Commercial;
import com.braintreegateway.CreditCard.Debit;
import com.braintreegateway.CreditCardRequest;
import com.braintreegateway.CreditCardVerification;
import com.braintreegateway.Customer;
import com.braintreegateway.CustomerRequest;
import com.braintreegateway.Discount;
import com.braintreegateway.Dispute;
import com.braintreegateway.Environment;
import com.braintreegateway.PayPalAccount;
import com.braintreegateway.PaymentMethod;
import com.braintreegateway.PaymentMethodNonce;
import com.braintreegateway.PaymentMethodRequest;
import com.braintreegateway.ProcessorResponseType;
import com.braintreegateway.ResourceCollection;
import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.braintreegateway.Transaction.GatewayRejectionReason;
import com.braintreegateway.TransactionLineItem;
import com.braintreegateway.TransactionRequest;
import com.braintreegateway.TransactionSearchRequest;
import com.braintreegateway.ValidationError;
import com.fms.dto.BrainTree_CreditCard;
import com.fms.dto.BrainTree_PaymentMethod;
import com.fms.dto.BrainTree_Transaction;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class BrainTree {	
	private static String mMerchantId = "vv42t4hp6hzqknxn";
	private static String mPublicKey = "m2j8ww83z653sdv2";
	private static String mPrivateKey = "14aefb0ef486dc03a9d4e0e313a13da7";
	private static BraintreeGateway gateway = new BraintreeGateway(
			  Environment.SANDBOX,
			  mMerchantId,
			  mPublicKey,
			  mPrivateKey
			);
	
	public BrainTree(){
		
	}

	//Generate a client token, 
	//which contains all authorization and configuration information 
	//your client needs to initialize the client SDK to communicate with Braintree.
	//Including a customerId() when generating the client token lets returning customers 
	//select from previously used payment method options, improving user experience over multiple checkouts.
	public static String generateToken(String aCustomerId){
		//aCustomerId = "roseng0102";
		//The token will not be generated for a customer that has not been in BrainTree
		ClientTokenRequest clientTokenRequest = new ClientTokenRequest()
		  .customerId(aCustomerId);
		String clientToken = gateway.clientToken().generate(clientTokenRequest);
		
		return clientToken;
	}
	//New customer with New payment method
	public static JSONObject generatePaymentTransactionNewCustomer(BigDecimal amount, String nonce, String customerId){
		TransactionRequest request = new TransactionRequest()
		  .amount(amount)
		  .paymentMethodNonce(nonce)
		  .customer()
		    .id(customerId)
		    .done()
		  .options()
		    .storeInVaultOnSuccess(true)
		    .done();
		//Braintree strongly recommends verifying all cards before they are stored in your Vault by enabling card verification in the Control Panel.
		//https://articles.braintreepayments.com/control-panel/vault/card-verification?_ga=1.87609432.1537515490.1608585686
		//CustomerRequest customerRequest = request.customer();
	    //customerRequest.customerId(customerId).creditCard().options().verifyCard(true); NOT_WORKING this way
	    
		Result<Transaction> result = gateway.transaction().sale(request);
		JSONObject json = parseTransactionResultSale(result);
		return json;
	}
	//Existing customer with new payment method
	public static JSONObject generatePaymentTransactionExistingCustomer(BigDecimal amount, String nonce, String customerId){
		TransactionRequest request = new TransactionRequest()
		  .amount(amount)
		  .paymentMethodNonce(nonce)
		  .options()
		  	.storeInVaultOnSuccess(true)
		    .done()
		  .customerId(customerId);
		Result<Transaction> result = gateway.transaction().sale(request);
		JSONObject json = parseTransactionResultSale(result);
		return json;
	}
	public static JSONObject generatePaymentTransactionAndSubmitForSettlement(BigDecimal amount, String customerId){
		TransactionRequest request = new TransactionRequest()
		  .customerId(customerId)
		  .amount(amount)
		  .options()
		    .submitForSettlement(true)
		  	.storeInVaultOnSuccess(true)
		    .done();
		Result<Transaction> result = gateway.transaction().sale(request);
		JSONObject json = parseTransactionResultSale(result);
		return json;
	}
	public static JSONObject generatePaymentTransactionWithAllInfo(BigDecimal amount, String nonce, Customer customer){
		TransactionRequest request = new TransactionRequest()
		  .amount(new BigDecimal("10.00"))
		  .orderId("order id")
		  //.merchantAccountId("a_merchant_account_id")
		  .paymentMethodNonce(nonce)
		  //.deviceData(deviceDataFromTheClient)
		  .customer()
		    .firstName("Drew")
		    .lastName("Smith")
		    .company("Braintree")
		    .phone("312-555-1234")
		    .fax("312-555-1235")
		    .website("http://www.example.com")
		    .email("drew@example.com")
		    .done()
		  .billingAddress()
		    .firstName("Paul")
		    .lastName("Smith")
		    .company("Braintree")
		    .streetAddress("1 E Main St")
		    .extendedAddress("Suite 403")
		    .locality("Chicago")
		    .region("IL")
		    .postalCode("60622")
		    .countryCodeAlpha2("US")
		    .done()
		  .shippingAddress()
		    .firstName("Jen")
		    .lastName("Smith")
		    .company("Braintree")
		    .streetAddress("1 E 1st St")
		    .extendedAddress("Suite 403")
		    .locality("Bartlett")
		    .region("IL")
		    .postalCode("60103")
		    .countryCodeAlpha2("US")
		    .done()
		  .options()
		    //.submitForSettlement(true)
		  	.storeInVaultOnSuccess(true)
		    .done();

		Result<Transaction> result 	= gateway.transaction().sale(request);
		JSONObject json	 			= parseTransactionResultSale(result);
		return json;
	}
	//When you're ready to collect a fund, If you do not use the options().submitForSettlement() option with Transaction.sale(), 
	//then you will have to explicitly submit the transaction for settlement.	
	//IN_USE. This method is activated when the Therapist selects to finish the service
	public static JSONObject submitForSettlementWithTransactionId(String transactionId){	
		Result<Transaction> result 	= gateway.transaction().submitForSettlement(transactionId);
		JSONObject json 			= parseTransactionResultSale(result);
		return json;
	}
	//When you're ready to collect a fund, you can use the options().submitForSettlement() option with Transaction.sale()
	public static JSONObject submitForSettlementWithOptions(String customerId, BigDecimal amount){	
		TransactionRequest request = new TransactionRequest()
		  .customerId(customerId)
		  .amount(amount)
		  .options()
			.submitForSettlement(true)
			.done();
		Result<Transaction> result 	= gateway.transaction().sale(request);
		JSONObject json 			= parseTransactionResultSale(result);
		return json;
	}
	//You can void transactions when the status is Authorized, Submitted for Settlement, 
	//or – in the case of certain PayPal transactions – Settlement Pending.
	public static JSONObject voidTransaction(String transactionId){
		Result<Transaction> result 	= gateway.transaction().voidTransaction(transactionId);
		JSONObject json 			= parseTransactionResultSale(result);
		return json;
	}
	public static JSONObject refundTransaction(String transactionId){
		Result<Transaction> result 	= gateway.transaction().refund(transactionId);

		JSONObject json 			= parseTransactionResultSale(result);
		return json;
	}

	//Result objects are wrapper objects that indicate whether or not the API call was a success and, if successful, include the requested data.
	//Test case
	//1. Amount must be greater than zero//PASSED on 12222020
	//2. Processor declined//PASSED on 12222020, enter transaction amount = 2000.00 - 2999.99, processor declined, resultHash.get(BRAINTREE_TRANSACTION_ERROR_MSG): Do Not Honor
	//3. Gateway rejected//PASSED on 12222020, enter transaction amount = 5001.00, gateway rejected, resultHash.get(BRAINTREE_TRANSACTION_ERROR_MSG): Gateway Rejected: application_incomplete
	private static JSONObject parseTransactionResultSale(Result<Transaction> result){
		JSONObject jsonResult 		= new JSONObject();
		JSONObject jsonCreditCard 	= new JSONObject();
		if (result.isSuccess()){
			//Note: In case isSuccess = false, the result.getTarget() = null. The target will be an instance of the requested resource class. 
			//In this case, the requested resource class is a Transaction
			Transaction transaction 	= result.getTarget();
			String transactionId 		= transaction.getId();
			BigDecimal amount 			= transaction.getAmount();
			Transaction.Status status 	= transaction.getStatus();
			Transaction.Type type 		= transaction.getType();		
			Address billingAddress 		= transaction.getBillingAddress();
			Address shippingAddress 	= transaction.getShippingAddress();
			BigDecimal shippingAmount 	= transaction.getShippingAmount();
			BigDecimal taxAmount 		= transaction.getTaxAmount();
			
			Calendar createdDate 		= transaction.getCreatedAt();
			Date javaCreatedDt			= createdDate.getTime();
			java.sql.Timestamp sqlCreatedDt	= Utilities.convertJavaToSqlTimeStamp(javaCreatedDt);
			//LocalDateTime localCreatedDt= Utility.convertJavaToLocalDt(javaCreatedDt);
			
			String currency 			= transaction.getCurrencyIsoCode();
			String avsErrorResponseCode = transaction.getAvsErrorResponseCode();
			String cvvResponseCode 		= transaction.getCvvResponseCode();
			String processorResponseCode= transaction.getProcessorResponseCode();
			ProcessorResponseType processorResponseType 			= transaction.getProcessorResponseType();
			GatewayRejectionReason gatewayRejectReason 				= transaction.getGatewayRejectionReason();
			List<AuthorizationAdjustment> authorizationAdjustments 	= transaction.getAuthorizationAdjustments();
			Calendar authorizationExpiredAt 						= transaction.getAuthorizationExpiresAt();
			String authorizationTransactionId 						= transaction.getAuthorizedTransactionId();
			List<Discount> discounts 								= transaction.getDiscounts();
			List<Dispute> disputes 									= transaction.getDisputes();
			List<TransactionLineItem> lineItems 					= transaction.getLineItems(gateway);
			String orderId 											= transaction.getOrderId();
			String purchaseOrderId 									= transaction.getPurchaseOrderNumber();
			String paymentInstrumentType 							= transaction.getPaymentInstrumentType();	
			CreditCard creditCard 									= transaction.getCreditCard();
			List<String> refundIdsList	= transaction.getRefundIds();
			String refundedTransId		= transaction.getRefundedTransactionId();

			if (paymentInstrumentType.equals(BrainTree_Transaction.BRAINTREE_TRANSACTION_CREDITCARD)){
				String cardType 			= creditCard.getCardType();
				Address cardBillingAddress 	= creditCard.getBillingAddress();
				String cardHolder 			= creditCard.getCardholderName();
				String cardBin 				= creditCard.getBin();
				Commercial isCommercial 	= creditCard.getCommercial();
				String countryOfIssurance 	= creditCard.getCountryOfIssuance();
				Debit debit 				= creditCard.getDebit();
				String expirationDate 		= creditCard.getExpirationDate();
				String expirationMonth 		= creditCard.getExpirationMonth();
				String expirationYear 		= creditCard.getExpirationYear();
				Boolean isExpired 			= creditCard.isExpired();
				String last4Digit 			= creditCard.getLast4();
				String maskedNumber 		= creditCard.getMaskedNumber();
				String issuingBank 			= creditCard.getIssuingBank();
				String customerId 			= creditCard.getCustomerId();
				String uniqueIdentifier 	= creditCard.getUniqueNumberIdentifier();
				
				jsonCreditCard = BrainTree_CreditCard.constructJson(cardType, 
																String.valueOf(cardBillingAddress), 
																cardHolder, 
																cardBin, 
																String.valueOf(isCommercial), 
																countryOfIssurance, 
																String.valueOf(debit), 
																//expirationDate, //BrainTree has expirationDate = 05\/2020 causing json error
																expirationMonth, 
																expirationYear, 
																isExpired, 
																last4Digit, 
																maskedNumber,
																issuingBank,
																customerId,
																uniqueIdentifier);
				jsonResult = BrainTree_Transaction.constructJson(transactionId, 
						String.valueOf(amount), 
						String.valueOf(status), 
						String.valueOf(type), 
						String.valueOf(billingAddress), 
						String.valueOf(shippingAddress), 
						String.valueOf(shippingAmount), 
						String.valueOf(taxAmount), 
						//String.valueOf(createdDate),//This is Gregorgian Calendar 
						//String.valueOf(javaCreatedDt),
						//String.valueOf(localCreatedDt),
						String.valueOf(sqlCreatedDt),
						String.valueOf(currency), 
						String.valueOf(avsErrorResponseCode), 
						String.valueOf(cvvResponseCode), 
						String.valueOf(processorResponseType), 
						String.valueOf(processorResponseCode), 
						String.valueOf(gatewayRejectReason), 
						String.valueOf(authorizationAdjustments), 
						String.valueOf(authorizationExpiredAt), 
						String.valueOf(authorizationTransactionId), 
						String.valueOf(discounts), 
						String.valueOf(disputes), 
						String.valueOf(lineItems), 
						String.valueOf(orderId), 
						String.valueOf(purchaseOrderId), 
						String.valueOf(paymentInstrumentType), 
						jsonCreditCard,
						String.valueOf(refundIdsList),
						String.valueOf(refundedTransId),
						"SUCCESS");//this SUCCESS indicates the interaction with brain tree is successful
				
				//NOTE: Mien 01/07/2021 strCreditCard is a json object, it doesn't work to include in another json object in the SaveOrderAsync, 
				//therefore has to use the creditCard string here. NEED A SOLUTION
				//NOTE: Mien 02/08/2021: FIXED
			}
		}
		else//(!result.isSuccess())//When receiving a validation error, a Transaction object will not be present on the result object. 		
		{	
			//Validation errors
			/*
			List<ValidationError> allErrors = result.getErrors().getAllDeepValidationErrors();
			for (ValidationError error : allErrors) {
				  System.out.println(error.getAttribute());
				  System.out.println(error.getCode());
				  System.out.println(error.getMessage());
			}
			
			List<ValidationError> customerErrors = result.getErrors().forObject("customer").getAllValidationErrors();
			for (ValidationError error : customerErrors) {
			  System.out.println(error.getAttribute());
			  System.out.println(error.getCode());
			  System.out.println(error.getMessage());
			}

			List<ValidationError> creditCardErrors = result.getErrors().forObject("creditCard").getAllValidationErrors();
			for (ValidationError error : creditCardErrors) {
			  System.out.println(error.getAttribute());
			  System.out.println(error.getCode());
			  System.out.println(error.getMessage());
			}
			*/
			String validationErrorMsg = result.getMessage();
			if(!validationErrorMsg.equals(null)){
				try {
					jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS, "ERROR");
					jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_ERROR_MSG, validationErrorMsg);
				} catch (JSONException e) {
					e.printStackTrace();
				}
			}
		}
		
		return jsonResult;
	}
	public static Customer getCustomer(String customerId){
		Customer customer = null;
		try{
			customer = gateway.customer().find(customerId);
		} catch (Exception ex){
			ex.printStackTrace();
		}
		return customer;
	}
	public static JSONObject updateCustomerWithCardInfo(String customerId, String paymentMethodType, String paymentMethod, 
											String cardNumber, String cardExpirationMonth, String cardExpirationYear, 
											String cardCvv, String cardCountry, String cardZip){
		JSONObject jsonResult 				= new JSONObject();
		String braintreeInteractionStatus 	= null;
		JSONObject jsonCreditCard			= null;
		JSONObject jsonPaymentMethod		= null;
		if (paymentMethodType.equals(BrainTree_Transaction.BRAINTREE_TRANSACTION_CREDITCARD)){
			CreditCardRequest creditCardRequest = new CreditCardRequest()
		  	.customerId(customerId)
		  	.cvv(cardCvv)
		  	.number(cardNumber)
		  	.expirationMonth(cardExpirationMonth)
		  	.expirationYear(cardExpirationYear)
		  	.options()
		  		.verifyCard(true)
				.done()
		  	.billingAddress()
		        .postalCode(cardZip)
		        .countryName(cardCountry)
		        .options()
			    	.updateExisting(true)
			        .done()
			    .done();
				
			Result<CreditCard> creditCardResult = gateway.creditCard().create(creditCardRequest);
			//If verification was successful, the result will contain a CreditCard response object, which will contain a CreditCardVerification response object.
			//Otherwise, you'll receive a CreditCardVerification response object directly on a Customer or PaymentMethod r		
			if (creditCardResult.isSuccess()) {

				braintreeInteractionStatus = BrainTree_CreditCard.BRAINTREE_CARD_VERIFICATION_SUCCESS;
				CustomerRequest customerRequest = new CustomerRequest();
				Result<Customer> customerResult = gateway.customer().update(customerId, customerRequest);
				if(customerResult.isSuccess()){
					braintreeInteractionStatus = BrainTree_CreditCard.BRAINTREE_CUSTOMER_UPDATE_SUCCESS;
					jsonCreditCard = BrainTree_CreditCard.constructJson(
							creditCardResult.getTarget().getCardType(), 
							creditCardResult.getTarget().getBillingAddress().toString(), 
							creditCardResult.getTarget().getCardholderName(), 
							creditCardResult.getTarget().getBin(), 
							creditCardResult.getTarget().getCommercial().toString(), 
							creditCardResult.getTarget().getCountryOfIssuance(), 
							creditCardResult.getTarget().getDebit().toString(), 
							//expirationDate, //BrainTree has expirationDate = 05\/2020 causing json error
							creditCardResult.getTarget().getExpirationMonth(), 
							creditCardResult.getTarget().getExpirationYear(), 
							creditCardResult.getTarget().isExpired(), 
							creditCardResult.getTarget().getLast4(), 
							creditCardResult.getTarget().getMaskedNumber(),
							creditCardResult.getTarget().getIssuingBank(),
							creditCardResult.getTarget().getCustomerId(),
							creditCardResult.getTarget().getUniqueNumberIdentifier());
					jsonPaymentMethod = BrainTree_PaymentMethod.constructJson(Integer.valueOf(customerId),
																						paymentMethodType,
																						jsonCreditCard);
				}else{
					braintreeInteractionStatus = BrainTree_CreditCard.BRAINTREE_CUSTOMER_UPDATE_ERROR;
				}
				
			} else {
				braintreeInteractionStatus = BrainTree_CreditCard.BRAINTREE_CARD_VERIFICATION_ERROR;
			}
			
		}
		
		try {
			jsonResult.put("customer_id", customerId);
			jsonResult.put("braintree_payment_method", jsonPaymentMethod);
			jsonResult.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS, braintreeInteractionStatus);
		} catch (JSONException e) {
			e.printStackTrace();
		}

		return jsonResult;
	}
	public static Transaction getTransaction(String transactionId){
		Transaction transaction = null;
		try{
			transaction = gateway.transaction().find(transactionId);
		} catch(Exception ex){
			ex.printStackTrace();
		}
		return transaction;
	}
	public static String getRefundTransactionIds(Transaction refundedTransaction){ 
		String refundTransactionId = null;
		//Search request for ALL refund transaction
		/*
		TransactionSearchRequest request = new TransactionSearchRequest()
		  .type().is(Transaction.Type.CREDIT)
		  .refund().is(true);
		ResourceCollection<Transaction> collection = gateway.transaction().search(request);
		for (Transaction transaction:collection){
			if (transaction.getRefundedTransactionId()==refundedTransactionId){
				System.out.println("The refund transaction Id is: " + transaction.getRefundedTransactionId());
				return transaction.getRefundedTransactionId();
			}
		}
		*/

		if(refundedTransaction.getRefundIds().size()!=0){
			refundTransactionId = refundedTransaction.getRefundIds().get(0);
		}

		return refundTransactionId;
	}
	public static ArrayList<BrainTree_PaymentMethod> getPaymentMethods(String customerCk){
		ArrayList<BrainTree_PaymentMethod> resultList = new ArrayList<>();
		List<? extends PaymentMethod> paymentMethodList = null;	
		try{
			Customer customer = gateway.customer().find(customerCk);
			paymentMethodList = customer.getPaymentMethods(); // array of PaymentMethod instances
			for(PaymentMethod paymentMethod:paymentMethodList){
				String paymentMethodType = paymentMethod.getClass().toString(); // com.braintree.CreditCard
				
				BrainTree_PaymentMethod braintree_PaymentMethod = null;

				switch(paymentMethodType.substring(paymentMethodType.indexOf("com."))){
					case "com.braintreegateway.CreditCard":
						CreditCard creditcard = (CreditCard) paymentMethod;
						
						BrainTree_CreditCard braintree_CreditCard = new BrainTree_CreditCard(creditcard.getCardType(),
																							(creditcard.getBillingAddress()!=null)?String.valueOf(creditcard.getBillingAddress()):"",
																							creditcard.getCardholderName()!=null?creditcard.getCardholderName():"",
																							creditcard.getBin()!=null?creditcard.getBin():"",
																							creditcard.getCommercial()!=null?creditcard.getCommercial().toString():"",
																							creditcard.getCountryOfIssuance()!=null?creditcard.getCountryOfIssuance():"",
																							creditcard.getDebit().toString(),
																							creditcard.getExpirationDate(),
																							creditcard.getExpirationMonth(),
																							creditcard.getExpirationYear(),
																							creditcard.isExpired(),
																							creditcard.getLast4(),
																							creditcard.getMaskedNumber(),
																							creditcard.getMaskedNumber(),
																							creditcard.getIssuingBank(),
																							creditcard.getCustomerId(),
																							creditcard.getUniqueNumberIdentifier());
						braintree_PaymentMethod = new BrainTree_PaymentMethod(Integer.valueOf(customerCk)
																			,paymentMethodType
																			,braintree_CreditCard);
						resultList.add(braintree_PaymentMethod);
						break;
					case "com.braintreegateway.PayPalAccount":
						PayPalAccount paypal = (PayPalAccount) paymentMethod;
						System.out.println("Braintree, getPaymentMethods, paypal: " + paypal);
						break;
					case "com.braintreegateway.ApplePayCard":
						ApplePayCard applepay = (ApplePayCard) paymentMethod;
						System.out.println("Braintree, getPaymentMethods, applepay: " + applepay);
						break;
					case "com.braintreegateway.AndroidPayCard":
						AndroidPayCard androidpay = (AndroidPayCard) paymentMethod;
						System.out.println("Braintree, getPaymentMethods, androidpay: " + androidpay);
						break;			
				}
				
			}		
			
		} catch (Exception ex){
			ex.printStackTrace();
		}
		return resultList;
	}
	public static String getPaymentMethodNonce(String paymentMethodToken){
		Result<PaymentMethodNonce> result = gateway.paymentMethodNonce().create(paymentMethodToken);
		String nonce = result.getTarget().getNonce();
		return nonce;
	}
	public static Boolean deletePaymentMethod(String customerId, BrainTree_PaymentMethod brainTree_PaymentMethod){
		List<? extends PaymentMethod> paymentMethodList = null;	
		Customer customer = gateway.customer().find(customerId);
		paymentMethodList = customer.getPaymentMethods(); // array of BrainTree PaymentMethod instances
		BrainTree_CreditCard braintree_CreditCard = brainTree_PaymentMethod.getBraintreeCreditCard();
		for(PaymentMethod paymentMethod:paymentMethodList){
			String paymentMethodType = paymentMethod.getClass().toString(); // com.braintree.CreditCard
			switch(paymentMethodType.substring(paymentMethodType.indexOf("com."))){
				case "com.braintreegateway.CreditCard":
					CreditCard creditcard = (CreditCard) paymentMethod;
					if(creditcard.getMaskedNumber().equals(braintree_CreditCard.getCardMaskedNumber())){
						String token = paymentMethod.getToken();
						Result<? extends PaymentMethod> result = gateway.paymentMethod().delete(token);
						if(result.isSuccess()){
							return true;
						}
					}
					break;
				case "com.braintreegateway.PayPalAccount":
					PayPalAccount paypal = (PayPalAccount) paymentMethod;
					break;
				case "com.braintreegateway.ApplePayCard":
					ApplePayCard applepay = (ApplePayCard) paymentMethod;
					break;
				case "com.braintreegateway.AndroidPayCard":
					AndroidPayCard androidpay = (AndroidPayCard) paymentMethod;
					break;	
			}
		}
		return false;
	}
}
	