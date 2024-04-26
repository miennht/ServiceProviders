package com.fms.jersey;
import java.math.BigDecimal;
import java.math.MathContext;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.braintreegateway.Customer;
import com.braintreegateway.Transaction;
import com.braintreegateway.Transaction.Status;
import com.fms.crud.CustomerCRUD;
import com.fms.crud.PaymentCRUD;
import com.fms.dto.BrainTree_CreditCard;
import com.fms.dto.BrainTree_Transaction;
import com.fms.dto.BrainTree_PaymentMethod;
import com.fms.dto.Payment;
import com.fms.dto.User;
import com.fms.utility.BrainTree;
import com.fms.utility.FMSThreadContextConfigutation;
import com.fms.utility.Utilities;
import com.google.gson.Gson;
@Path("/braintree")
public class BrainTreeWS {
	private static final String NO_CUSTOMER_FOUND 				= "The selected customer does not exist.";
	private static final String NO_TRANSACTION_FOUND 			= "The selected transaction does not exist.";
	private static final String NOT_APPROPRIATE_STATUS_FOR_VOID = "Only Authorized or Submitted for Settlement transactions can be voided. "
																+ "The transaction status is ";
	private static final String NOT_APPROPRIATE_STATUS_FOR_REFUND = "Only Settled or Settling transactions can be refunded. "
																+ "The transaction status is ";
	private static final String WAS_REFUNDED 					= "The transaction was refunded before.";
	private static final String PAYMENT_BRAINTREE_TRAN_STATUS_SETTLED 			= "SETTLED";
	private static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(BrainTreeWS.class);
	@GET
	@Path("/client_token")//Mien Note 07/10/2020: This path needs to be same with what defined in braintree docs
	@Produces(MediaType.APPLICATION_JSON)
	public String getTokenWithCustomerId(@Context HttpServletRequest request, @QueryParam("customerId") String customerId){	
		String response = "";
		Boolean responseStatus = true;
		String	responseString = "";
		String token=generateToken(customerId);
		if (token!=null){		
			responseStatus = true;
			responseString = token;
		}
		else{
			responseStatus = false;
			responseString = "Get Token has error, please contact Admin"; 
		}
		response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), responseStatus, responseString);
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
				request.getRemoteUser(), customerId, null, null);
		logger.info(responseStatus);
		FMSThreadContextConfigutation.clearLogParams();
		
		return response;
		
	}
	//Receive a payment method nonce from your client
	//Send payment transaction to BrainTree
	//The processor authorized the transaction. 
	//Your customer may see a pending charge on his or her account. 
	//Refer to https://developers.braintreepayments.com/reference/general/statuses
	@POST
	@Path("/checkout/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/braintree/checkout/{%7B%22payment_amount%22%3A200.3000000000000%2C%22payment_method_nonce%22%3A%22tokencc_bf_8xbgn6_bsp93k_6d5cdr_vdvrcv_qz4%22%7D}
	public String checkout(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
		JSONObject 	jsonObj;
	    BigDecimal 	paymentAmount 		= null;
	    String 		paymentMethodNonce 	= null;
	    String 		customerId 			= null;
	    String		userId				= null;
		try{
			jsonObj 			= new JSONObject(postData);
			paymentAmount 		= new BigDecimal(jsonObj.getDouble("payment_amount"), MathContext.DECIMAL64);
			paymentMethodNonce 	= jsonObj.getString("payment_method_nonce");
			customerId 			= jsonObj.getString("payment_customer_id");
			userId				= jsonObj.getString("payment_user_id");
		} catch (JSONException e1) {
			e1.printStackTrace();
		}
	    // Use payment method nonce here
		JSONObject jsonReturn = createPaymentTransaction(paymentAmount, paymentMethodNonce, customerId);
		System.out.println("Inside checkout, jsonReturn: " + jsonReturn);

		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, customerId, null, null);
		logger.info(jsonReturn.toString());
		FMSThreadContextConfigutation.clearLogParams();
		return jsonReturn.toString();
	}
	//When it's ready to collect a fund, receive customerId, amount from your client
	//Send submitForSettlement to BrainTree
	@POST
	@Path("/submitforsettlement/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/braintree/checkout/{%7B%22payment_amount%22%3A200.3000000000000%2C%22payment_method_nonce%22%3A%22tokencc_bf_8xbgn6_bsp93k_6d5cdr_vdvrcv_qz4%22%7D}
	public String submitForSettlement(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
	    String 		response 			= null;
		JSONObject 	jsonObj;
	    BigDecimal 	orderTotalAmount 	= null;
	    String 		userId 				= null;
	    String 		customerId 			= null;
	    String 		orderId 			= null;

		try{
			jsonObj 			= new JSONObject(postData);
			userId 				= jsonObj.getString("user_id");
			customerId 			= jsonObj.getString("customer_id");
			orderId 			= jsonObj.getString("order_id");
			orderTotalAmount 	= new BigDecimal(jsonObj.getDouble("order_total_amount"), MathContext.DECIMAL64);
		} catch (JSONException e1) {
			e1.printStackTrace();
		}  
		JSONObject jsonReturn = submitForSettlement(orderTotalAmount, customerId, orderId);
		//Process the jsonReturn from the SubmitForSettlementMaster function
		String errMsg 			= null;
		String noCustomer 		= null;
		String transactionId 	= null;
		try {
			String braintreeInteractionStatus = jsonReturn.getString(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS).toString();
			//braintreeInteractionStatus = SUCCESS, jsonReturn holds the Transaction Id
			//braintreeInteractionStatus = ERROR, jsonReturn does not hold the Transaction Id but the BRAINTREE_TRANSACTION_ERROR_MSG message
			//braintreeInteractionStatus = NO_CUSTOMER, jsonReturn does not hold the Transaction Id but the BRAINTREE_TRANSACTION_INTERACTION_MSG of NO_CUSTOMER/NO_TRANSACTION message
			
			if (braintreeInteractionStatus.equals("SUCCESS")){//Mien Note 4/7/2021: PASSED
				transactionId = jsonReturn.get(BrainTree_Transaction.BRAINTREE_TRANSACTION_ID).toString();
				if (!(transactionId.equals(null)))
				{			
					response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, jsonReturn);
				}
			} else if (braintreeInteractionStatus.equals("ERROR")){
				errMsg = jsonReturn.get(BrainTree_Transaction.BRAINTREE_TRANSACTION_ERROR_MSG).toString();
				response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, errMsg);
			} else if (braintreeInteractionStatus.equals("NO_CUSTOMER")){//Mien Note 4/7/2021: PASSED
				noCustomer = jsonReturn.getString(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_MSG).toString();
				response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, noCustomer);
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, customerId, orderId, transactionId);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}
	
	@POST
	@Path("/void/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/braintree/void/{%7B%22payment_amount%22%3A200.3000000000000%2C%22payment_method_nonce%22%3A%22tokencc_bf_8xbgn6_bsp93k_6d5cdr_vdvrcv_qz4%22%7D}
	public String voidPayment(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
	    String 		response 			= null;
		JSONObject 	jsonObj 			= null;
		String		userId 				= null;
		BigDecimal 	orderTotalAmount 	= null;
	    String 		customerId 			= null;
	    String 		orderId 			= null;

		try{
			jsonObj 	= new JSONObject(postData);
			userId		= jsonObj.getString("user_id");
			customerId 	= jsonObj.getString("payment_customer_id");
			orderId 	= jsonObj.getString("order_id");
			orderTotalAmount = new BigDecimal(jsonObj.getDouble("order_total_amount"), MathContext.DECIMAL64);
		} catch (JSONException e1) {
			e1.printStackTrace();
		}  
		JSONObject jsonReturn = voidTransaction(orderTotalAmount, customerId, orderId);
		String braintreeInteractionStatus = null;
		String errMsg = null;
		String noCustomer = null;
		try {
			braintreeInteractionStatus = jsonReturn.getString(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS).toString();
			if (braintreeInteractionStatus=="SUCCESS"){
				//Void Transaction is successful
				if (!(jsonReturn.get(BrainTree_Transaction.BRAINTREE_TRANSACTION_ID).equals(null)))
				{			
					response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, jsonReturn);
				}
			} else if (braintreeInteractionStatus.equals("ERROR")){
				errMsg = jsonReturn.get(BrainTree_Transaction.BRAINTREE_TRANSACTION_ERROR_MSG).toString();
				response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, errMsg);
			} else if (braintreeInteractionStatus.equals("NOT_FOR_VOID")){//2/8/2021 MIEN: TEST CASE PASSED
				noCustomer = jsonReturn.getString(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_MSG).toString();
				response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, noCustomer);
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, customerId, orderId, null);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}
	@POST
	@Path("/refund/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	public String refundPayment(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
	    String 		response	= null;
		JSONObject 	jsonObj 	= null;
		String 		userId		= null;
	    String 		customerId 	= null;
	    String 		orderId 	= null;
		try{
			jsonObj 			= new JSONObject(postData);
			userId 				= jsonObj.getString("user_id");
			customerId 			= jsonObj.getString("customer_id");
			orderId 			= jsonObj.getString("order_id");
		} catch (JSONException e1) {
			e1.printStackTrace();
		}  
		JSONObject 	jsonReturn = refundTransaction(customerId, orderId);
		String 		braintreeInteractionStatus = null;
		String 		errMsg = null;
		String 		interactionMsg = null;
		try {
			braintreeInteractionStatus = jsonReturn.getString(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS).toString();
			if (braintreeInteractionStatus.equals("SUCCESS")){
				//Refund Transaction is successful
				if (!(jsonReturn.get(BrainTree_Transaction.BRAINTREE_TRANSACTION_ID).equals(null)))
				{			
					response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, jsonReturn);
				} 
			} else if (braintreeInteractionStatus.equals("ERROR")){
				errMsg 			= jsonReturn.get(BrainTree_Transaction.BRAINTREE_TRANSACTION_ERROR_MSG).toString();
				response 		= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, errMsg);
			} else if (braintreeInteractionStatus.equals("NOT_FOR_REFUND")){
				interactionMsg 	= jsonReturn.getString(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_MSG).toString();
				response 		= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, interactionMsg);
			}
		
		} catch (JSONException e) {
			e.printStackTrace();
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, customerId, orderId, null);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}
	@GET
	@Path("/getcustomer")
	@Produces(MediaType.APPLICATION_JSON)
	public String getCustomerFromGateway(@QueryParam("customerId") 		String customerId){
		String returnedCustomer = null;
		try{
			Customer customer = BrainTree.getCustomer(customerId);
			if (customer!=null){
				Gson gson 			= new Gson();
				String strCustomer 	= gson.toJson(customer);
				returnedCustomer 	= Utilities.constructJSON("getbraintreecustomer", true, strCustomer);
			}
			else returnedCustomer 	= Utilities.constructJSON("getbraintreecustomer", false, "This customer Id does not exist in the payment gateway");
		} catch (Exception ex){
			returnedCustomer 		= Utilities.constructJSON("getbraintreecustomer", false, "This customer Id does not exist in the payment gateway");
		}
		return returnedCustomer;
	} 
	@POST
	@Path("/savecustomer/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	public String updateCustomerToGateway(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
		JSONObject 	jsonObj 			= null;
		String 		userId				= null;
	    String 		customerCk 			= null;
	    String 		paymentMethodType	= null;
	    String 		paymentMethod 		= null;
	    String 		cardNumber			= null;
	    String		cardExpirationMonth	= null;
	    String		cardExpirationYear	= null;
	    String		cardCvv				= null;
	    String		cardCountry			= null;
	    String		cardZip				= null;
	    String		modifyUser			= null;
		try{
			jsonObj 			= new JSONObject(postData);
			userId 				= jsonObj.getString("userId");
			customerCk 			= jsonObj.getString("customerCk");
			paymentMethodType	= jsonObj.getString("paymentMethodType");
			paymentMethod 		= jsonObj.getString("paymentMethod");
			cardNumber			= jsonObj.getString("cardNumber");
			cardExpirationMonth	= jsonObj.getString("cardExpirationMonth");
			cardExpirationYear 	= jsonObj.getString("cardExpirationYear");
			cardCvv				= jsonObj.getString("cardCvv");
			cardCountry			= jsonObj.getString("cardCountry");
			cardZip				= jsonObj.getString("cardZip");
			modifyUser			= jsonObj.getString("modifyUser");
		} catch (JSONException e1) {
			e1.printStackTrace();
		}  
		JSONObject 	jsonReturn = updateCustomer(customerCk, paymentMethodType, paymentMethod, cardNumber, cardExpirationMonth, cardExpirationYear, cardCvv, cardCountry, cardZip);
				
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, customerCk, null, null);
		logger.info(jsonReturn);
		FMSThreadContextConfigutation.clearLogParams();
		return jsonReturn.toString();
	}
	@GET
	@Path("/getpaymentmethods")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/braintree/getpaymentmethods?customerck=9169
    public String getPaymentMethod(@QueryParam("customerck") int customerCk) {	
		String paymentMethodList = null;
		try {
			String braintreeCustomerId 	= BrainTree.getCustomer(String.valueOf(customerCk)).getId();
			ArrayList<BrainTree_PaymentMethod> paymentMethodArray = BrainTree.getPaymentMethods(braintreeCustomerId);
			Gson gson 			= new Gson();
			paymentMethodList 	= gson.toJson(paymentMethodArray);
		} catch (Exception ex){
			System.out.println("System Error: " + ex);
		}
		return paymentMethodList;
		
	}
	
	@POST
	@Path("/deletepaymentmethod/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	public String deletePaymentMethodFromCustomer(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
		String		response			= null;
		JSONObject 	jsonObj 			= null;
		String 		userId				= null;
	    int 		customerCk 			= 0;
	    JSONObject 	paymentMethod 		= null;
	    String		modifyUser			= null;
	    Boolean 	deleteResult		= false;
		try{
			jsonObj 			= new JSONObject(postData);
			userId 				= jsonObj.getString("userId");
			customerCk 			= jsonObj.getInt("customerCk");
			paymentMethod 		= jsonObj.getJSONObject("paymentMethod");
			JSONObject jsonCC 	= paymentMethod.getJSONObject("braintreeCreditCard");
			JSONArray jsonArrCC = new JSONArray();
			jsonArrCC.put(jsonCC);
			List<BrainTree_CreditCard> lst = BrainTree_CreditCard.fromJasonToJava(jsonArrCC.toString());
			BrainTree_PaymentMethod braintree_PaymentMethod = new BrainTree_PaymentMethod(paymentMethod.getInt("customerCk"), 
																						paymentMethod.getString("braintreePaymentMethodType"),
																						lst.get(0));
			deleteResult = deletePaymentMethod(String.valueOf(customerCk), braintree_PaymentMethod);
			if (deleteResult){
				response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true);
			} else {
				response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false);
			}
		
		} catch (JSONException e1) {
			e1.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}  
		
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, String.valueOf(customerCk), null, null);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
	
		return response;
	}
	
	private String generateToken(String customerId){
		String token 	= null;
		token 			= BrainTree.generateToken(customerId);
		return token;	
	}
	private static JSONObject updateCustomer(String customerId, String paymentMethodType, String paymentMethod, 
											String cardNumber, String cardExpirationMonth, String cardExpirationYear,
											String cardCvv, String cardCountry, String cardZip){
		JSONObject 	jsonReturn 	= new JSONObject();
		Customer 	customer 	= BrainTree.getCustomer(customerId);
		if (customer!=null)//Customer exists in Braintree, generate payment transaction for the existing customer with new payment method
			jsonReturn = BrainTree.updateCustomerWithCardInfo(customerId, paymentMethodType, paymentMethod, cardNumber, cardExpirationMonth, cardExpirationYear, cardCvv, cardCountry, cardZip);
		else //New customer with new payment method
			//jsonReturn = BrainTree.createCustomer(customerId, paymentMethod);
		System.out.println("Inside BrainTreeWS, updateCustomer, jsonReturn: " + jsonReturn);
		return jsonReturn;
	}

	private static JSONObject createPaymentTransaction(BigDecimal amount, String nonce, String customerId){
		JSONObject 	jsonReturn 	= new JSONObject();
		Customer 	customer 	= BrainTree.getCustomer(customerId);
		if (customer!=null)//Customer exists in Braintree, generate payment transaction for the existing customer with new payment method
			jsonReturn = BrainTree.generatePaymentTransactionExistingCustomer(amount, nonce, customerId);
		else //New customer with new payment method
			jsonReturn = BrainTree.generatePaymentTransactionNewCustomer(amount, nonce, customerId);
		System.out.println("Inside BrainTreeWS, createPaymentTransaction, jsonReturn: " + jsonReturn);
		return jsonReturn;
	}

	private static JSONObject submitForSettlement(BigDecimal orderTotalAmount, String customerId, String orderId){
		JSONObject jsonReturn = new JSONObject();
		//Retrieve the BrainTree transactionId that was stored in the payment
		ArrayList<Payment> paymentList = new ArrayList<Payment>();
		try {
			paymentList = PaymentCRUD.readPayments(Integer.valueOf(customerId), Integer.valueOf(orderId), null);
		} catch (NumberFormatException e1) {
			e1.printStackTrace();
		} catch (SQLException e1) {
			e1.printStackTrace();
		} catch (Exception e1) {
			e1.printStackTrace();
		}
		for(Payment payment: paymentList){
			String transactionId 				= payment.getBrainTreeTransactionId();//get the BrainTree TransactionId stored in the payment table
			//String transactionStatus = payment.getBrainTreeTransactionStatus();
			Transaction brainTreeTransaction 	= BrainTree.getTransaction(transactionId);
			Status brainTreeTransactionStatus 	= brainTreeTransaction.getStatus();
			String strBrainTreetransactionStatus= brainTreeTransactionStatus.toString();
			 //Check if the transaction is still AUTHORIZED.
			//Note 1/15/2021 Mien: Since the transaction status was store in our DB, it is not expired/changed while the relevant status in BrainTree might already changed.
			//This causes a mismatch, we need to use the transaction status in BrainTree rather than the local status
			if (!transactionId.equals(null) && (strBrainTreetransactionStatus.equals("AUTHORIZED"))){//Note Mien 01/15/2021: PASSED
				jsonReturn = BrainTree.submitForSettlementWithTransactionId(transactionId);
			} else if (!transactionId.equals(null) && (strBrainTreetransactionStatus.equals("AUTHORIZATION_EXPIRED"))){
				//All authorizations expire, though the timeframes differ by payment method. 
				//This is a common challenge for businesses that wait to collect funds until they are ready to ship their products, 
				//provide their services, or need to adjust a transaction's amount post-authorization. 
				//There are two ways to manage authorization workflow. In this case, we use VERIFY AND STORE
				//Refer to https://articles.braintreepayments.com/control-panel/transactions/managing-authorizations
				//NOTE Mien 1/16/2021: The new transaction will be created for the customer in BrainTree. The new Transaction Id has NOT saved to fms yet.
				//jsonReturn = createPaymentTransactionAndSubmitForSettlement(orderTotalAmount, customerId);	
				//NOT TESTED
				//NOTE Mien 3/19/2022: TEST FAILED because the new created Transaction Id was not associated with the original OrderCk. 
				//OrderCk is required later to update the order details. NEED TO FIX.
				Customer customer = BrainTree.getCustomer(customerId);
				if (customer!=null)//Customer exists in Braintree, generate payment transaction for the existing customer with new payment method
					jsonReturn = BrainTree.generatePaymentTransactionAndSubmitForSettlement(orderTotalAmount, customerId);
				else {
					try {
						jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS, "NO_CUSTOMER");
						jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_MSG, NO_CUSTOMER_FOUND);
					} catch (JSONException e) {
						e.printStackTrace();
					}
				}
			} else {//Note Mien 04/7/2021: PASSED
				try {
					jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS, "NO_CUSTOMER");
					jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_MSG, NO_TRANSACTION_FOUND);
				} catch (JSONException e) {
					e.printStackTrace();
				}
			}
		}
		System.out.println("Inside BrainTreeWS, submitForSettlement, jsonReturn: " + jsonReturn);
		return jsonReturn;
	}
	private static JSONObject voidTransaction(BigDecimal orderTotalAmount, String customerId, String orderId){
		//Retrieve the BrainTree transactionId that was stored in the payment
		JSONObject jsonReturn = new JSONObject();
		ArrayList<Payment> paymentList = new ArrayList<Payment>();
		try {
			paymentList = PaymentCRUD.readPayments(Integer.valueOf(customerId), Integer.valueOf(orderId), null);
		} catch (NumberFormatException e1) {
			e1.printStackTrace();
		} catch (SQLException e1) {
			e1.printStackTrace();
		} catch (Exception e1) {
			e1.printStackTrace();
		}
		for (Payment payment: paymentList){
			String transactionId = payment.getBrainTreeTransactionId();//get the BrainTree TransactionId stored in the payment table
			Transaction brainTreeTransaction = BrainTree.getTransaction(transactionId);
			Status brainTreeTransactionStatus = brainTreeTransaction.getStatus();
			String transactionStatus = brainTreeTransactionStatus.toString();
			if (!transactionId.equals(null) && 
					(transactionStatus.equals("AUTHORIZED") ||
					transactionStatus.equals("SUBMITTED_FOR_SETTLEMENT") ||				
					transactionStatus.equals("SETTLEMENT_PENDING"))
				){
				jsonReturn = BrainTree.voidTransaction(transactionId);//This will return BRAINTREE_TRANSACTION_INTERACTION_STATUS = "SUCCESS" or "ERROR"
			} else {
				try {
					jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS, "NOT_FOR_VOID");
					jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_MSG, NOT_APPROPRIATE_STATUS_FOR_VOID + transactionStatus);
				} catch (JSONException e) {
					e.printStackTrace();
				}
			}
		}
		return jsonReturn;
	}
	private static JSONObject refundTransaction(String customerId, String orderId){
		//Retrieve the BrainTree transactionId that was stored in the payment table
		JSONObject jsonReturn = new JSONObject();
		ArrayList<Payment> paymentList = new ArrayList<Payment>();
		try {
			//Mien Note 3/27/2021: Once the order was already refunded, there will be at least 2 payment records returned here, one for when the order was paid (Settled), another one for when the order was refunded (Submitted for Settlement)
			//The new Submitted For Settlement payment causes the confused message returned. It needs to limit the payment list to the "payment transaction" (Settled) only  
			//FIXED on 3/28/2021
			paymentList = PaymentCRUD.readPayments(Integer.valueOf(customerId), Integer.valueOf(orderId), PAYMENT_BRAINTREE_TRAN_STATUS_SETTLED);
			for (Payment payment: paymentList){
				String transactionId = payment.getBrainTreeTransactionId();//get the BrainTree TransactionId stored in the payment table
				//String transactionStatus = payment.getBrainTreeTransactionStatus();
				Transaction brainTreeRefundedTransaction	= BrainTree.getTransaction(transactionId);			
				String brainTreeRefundTransactionIds 		= BrainTree.getRefundTransactionIds(brainTreeRefundedTransaction);
				String brainTreeRefundedTransactionId 		= brainTreeRefundedTransaction.getRefundedTransactionId();
				Status brainTreeRefundedTransactionStatus	= brainTreeRefundedTransaction.getStatus();
				String refundedTransactionStatus 			= brainTreeRefundedTransactionStatus.toString();
				BigDecimal refundedPaymentAmount 			= brainTreeRefundedTransaction.getAmount();
				if (!transactionId.equals(null) && (refundedTransactionStatus.equals("SETTLED") ||	refundedTransactionStatus.equals("SETTLING"))){
					if (brainTreeRefundTransactionIds==null && brainTreeRefundedTransactionId==null){//The braintreeTransaction has NOT been refunded before, AND it is NOT a refund transaction itself. PASSED on 3/27/2021
						jsonReturn = BrainTree.refundTransaction(transactionId);
						System.out.println("Inside BrainTreeInvokeWS, refundTransaction, transaction is all qualified for a refund, jsonReturn: " + jsonReturn);
						//Update the current payment which is being refunded to isRefunded = true. The new created payment to refund the current payment has isRefunded = NULL
						//The new payment for the new order will have isRefunded = false
						PaymentCRUD.updatePayment(payment.getPaymentCk(), payment.getCustomerCk(), payment.getOrderCk(), payment.getCardCk(), 
													payment.getBrainTreePaymentMethod(), payment.getBrainTreePaymentAmount(), payment.getOtherDetails(), 
													payment.getBrainTreeTransactionId(), payment.getBrainTreeTransactionStatus(), 
													true, customerId);
					} else {//The braintreeTransaction WAS refunded before. PASSED on 3/28/2021
						jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS, "NOT_FOR_REFUND");
						jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_MSG, WAS_REFUNDED);
					}
				
				} else {//PASSED on 3/27/2021
					jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_STATUS, "NOT_FOR_REFUND");
					jsonReturn.put(BrainTree_Transaction.BRAINTREE_TRANSACTION_INTERACTION_MSG, NOT_APPROPRIATE_STATUS_FOR_REFUND + refundedTransactionStatus);
				}
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}catch (NumberFormatException e1) {
			e1.printStackTrace();
		} catch (SQLException e1) {
			e1.printStackTrace();
		} catch (Exception e1) {
			e1.printStackTrace();
		}
		return jsonReturn;
	}
	private static Boolean deletePaymentMethod(String customerId, BrainTree_PaymentMethod paymentMethod){
		Boolean returnResult = false;
		returnResult = BrainTree.deletePaymentMethod(customerId, paymentMethod);
		return returnResult;
	}
}
