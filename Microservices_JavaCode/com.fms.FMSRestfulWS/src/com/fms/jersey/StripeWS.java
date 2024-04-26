package com.fms.jersey;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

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
import org.json.JSONObject;

import com.fms.crud.Stripe_PaymentMethodCRUD;
import com.fms.crud.Stripe_PaymentTransferCRUD;
import com.fms.dto.Stripe_PaymentMethod;
import com.fms.dto.Stripe_PaymentTransfer;
import com.fms.utility.FMSThreadContextConfigutation;
import com.fms.utility.Stripe;
import com.fms.utility.Utilities;
import com.stripe.model.Account;
import com.stripe.model.AccountLink;


@Path("/stripe/v1")
public class StripeWS {
	org.apache.logging.log4j.Logger logger = LogManager.getLogger(StripeWS.class);
	
	@POST
	@Path("/accounts/createaccount/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public String newStripeAccount(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
		String 		response 		= null;	
	    JSONObject 	jsonObj			= null;
	    String		userId			= null;
		int 		customerCk 		= 0;
		String		customerEmail	= null;	
		try {
			jsonObj 		= new JSONObject(postData);
			userId			= jsonObj.getString("userId");
			customerCk 		= jsonObj.getInt("custCk");
			customerEmail	= jsonObj.getString("custEmail");
			//Account account = createAccount_Express(customerCk, "US", customerEmail);
			//String accountId= account.getId();
			String jsonAccount 			= createAccount_Express(customerCk, "US", customerEmail);
			JSONObject jsonAccountObj 	= new JSONObject(jsonAccount);
			String accountId 			= jsonAccountObj.getString("id");
			
			String accountType			= jsonAccountObj.getString("type");
			JSONObject accountCapabilities 	= jsonAccountObj.getJSONObject("capabilities");
			String accountCapabilities_CardPayments = accountCapabilities.getString("card_payments");
			String accountCapabilities_Transfers = accountCapabilities.getString("transfers");
			System.out.println("Inside StripeWS, accountCapabilities_CardPayments:" + accountCapabilities_CardPayments);
			System.out.println("Inside StripeWS, accountCapabilities_Transfers:" + accountCapabilities_Transfers);
			
			if (accountId	!=null){
				response 	= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, jsonAccount);
			}else {
				response 	= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when creating Stripe account, please contact Administration!");
			}
		} catch (Exception e) {
			response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when creating Stripe account, please contact Administrator!");
			e.printStackTrace();
		}	
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId,String.valueOf(customerCk), null, null);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}
	@POST
	@Path("/accounts/:id/createexternalaccounts/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public String newStripeExternalAccount(@Context HttpServletRequest request, @PathParam("PostData") String postData) {		
		String 		response 		= null;	
	    JSONObject 	jsonObj			= null;
	    String		userId			= null;
		int 		customerCk 		= 0;
		String		stripeAccountId = null;
		String		customerFullName= null;
		String		paymentOption	= null;			
		String		bankAccountType		= null;
		String		bankName		= null;
		String		routingNo		= null;
		String 		accountNo		= null;
		String 		modifyUser		= null;
		System.out.println("Inside newStripeExternalAccount");
		try {
			jsonObj 		= new JSONObject(postData);
			userId			= jsonObj.getString("userId");
			customerCk 		= jsonObj.getInt("custCk");//NOT USED YET
			stripeAccountId = jsonObj.getString("stripeAccountId");
			customerFullName= jsonObj.getString("custFullName");
			paymentOption	= jsonObj.getString("paymentOption");//NOT USED YET	
			bankAccountType	= jsonObj.getString("bankAccountType");//NOT USED YET
			bankName		= jsonObj.getString("bankName");
			routingNo		= jsonObj.getString("routingNo");
			accountNo		= jsonObj.getString("accountNo");
			modifyUser		= jsonObj.getString("modifyUser");//NOT USED YET
			
			String strBankAccount 	= createExternalAccount_BankAccount(stripeAccountId, customerFullName, bankName, routingNo, accountNo);
			JSONObject json 		= new JSONObject(strBankAccount);
			if(json.getBoolean("status")){
				String bankAccountId= json.getString("error_msg");
				response 			= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName() + " " + this.getClass() + " " + Thread.currentThread().getStackTrace()[1].getMethodName(), true, bankAccountId);
			}
			else{
				String stripeException 	= json.getString("error_msg");
				response 				= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, stripeException);
			}
		} catch (Exception e) {
			response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error when creating Stripe bank token, please contact Administrator!");
			e.printStackTrace();
		}	
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, String.valueOf(customerCk), null, null);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}
	/*
	//Mien note 09/26/2022: Stripe only allow updates for the metadata, account holder name, account holder type of a bank account belonging to a Custom account, 
	//and optionally sets it as the default for its currency. Other bank account details are not editable by design. 
	//This method throws an error of permission
	@POST
	@Path("/accounts/:id/updateexternalaccounts/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public String updateStripeExternalAccount(@Context HttpServletRequest request, @PathParam("PostData") String postData) {		
		String 		response 		= null;	
	    JSONObject 	jsonObj			= null;
	    String		userId			= null;
		int 		customerCk 		= 0;
		String		stripeAccountId = null;
		String		customerFullName= null;
		String		paymentOption	= null;			
		String		accountType		= null;
		String		bankName		= null;
		String		routingNo		= null;
		String 		accountNo		= null;
		String 		modifyUser		= null;
		try {
			jsonObj 		= new JSONObject(postData);
			userId			= jsonObj.getString("userId");
			customerCk 		= jsonObj.getInt("custCk");//NOT USED YET
			stripeAccountId = jsonObj.getString("stripeAccountId");
			customerFullName= jsonObj.getString("custFullName");
			paymentOption	= jsonObj.getString("paymentOption");//NOT USED YET	
			accountType		= jsonObj.getString("accountType");//NOT USED YET
			bankName		= jsonObj.getString("bankName");
			routingNo		= jsonObj.getString("routingNo");
			accountNo		= jsonObj.getString("accountNo");
			modifyUser		= jsonObj.getString("modifyUser");//NOT USED YET
			
			String strBankAccount 	= updateExternalAccount_BankAccount(stripeAccountId, customerFullName, bankName, routingNo, accountNo);
			JSONObject json 		= new JSONObject(strBankAccount);
			if(json.getBoolean("status")){
				String bankAccountId= json.getString("error_msg");
				response 			= Utility.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName() + " " + this.getClass() + " " + Thread.currentThread().getStackTrace()[1].getMethodName(), true, bankAccountId);
			}
			else{
				String stripeException 	= json.getString("error_msg");
				response 				= Utility.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, stripeException);
			}
		} catch (Exception e) {
			response = Utility.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error when creating Stripe bank token, please contact Administrator!");
			e.printStackTrace();
		}	
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, String.valueOf(customerCk), null, null);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}
	*/
	@POST
	@Path("/accounts/:id/deleteandcreateexternalaccounts/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public String deleteAndCreateStripeExternalAccount(@Context HttpServletRequest request, @PathParam("PostData") String postData) {		
		String 		response 		= null;	
	    JSONObject 	jsonObj			= null;
	    String		userId			= null;
		int 		customerCk 		= 0;
		String		stripeAccountId = null;
		String		customerFullName= null;
		String		paymentOption	= null;			
		String		accountType		= null;
		String		bankName		= null;
		String		routingNo		= null;
		String 		accountNo		= null;
		String 		modifyUser		= null;
		System.out.println("Inside deleteAndCreateStripeExternalAccount, postData: " + postData);
		
		try {
			jsonObj 		= new JSONObject(postData);
			userId			= jsonObj.getString("userId");
			customerCk 		= jsonObj.getInt("custCk");//NOT USED YET
			stripeAccountId = jsonObj.getString("stripeAccountId");
			customerFullName= jsonObj.getString("custFullName");
			paymentOption	= jsonObj.getString("paymentOption");//NOT USED YET	
			accountType		= jsonObj.getString("accountType");//NOT USED YET
			bankName		= jsonObj.getString("bankName");
			routingNo		= jsonObj.getString("routingNo");
			accountNo		= jsonObj.getString("accountNo");
			modifyUser		= jsonObj.getString("modifyUser");//NOT USED YET
			
			String strBankAccount 	= deleteAndCreateExternalAccount_BankAccount(stripeAccountId, customerFullName, bankName, routingNo, accountNo);
			JSONObject json 		= new JSONObject(strBankAccount);
			if(json.getBoolean("status")){
				String bankAccountId= json.getString("error_msg");
				response 			= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName() + " " + this.getClass() + " " + Thread.currentThread().getStackTrace()[1].getMethodName(), true, bankAccountId);
			}
			else{
				String stripeException 	= json.getString("error_msg");
				response 				= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, stripeException);
			}
		} catch (Exception e) {
			response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error when creating Stripe bank token, please contact Administrator!");
			e.printStackTrace();
		}	
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, String.valueOf(customerCk), null, null);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}
	
	@POST
	@Path("/account_links/createaccountlink/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public String newStripeAccountLink(@Context HttpServletRequest request, @PathParam("PostData") String postData) {	
		String 		response 		= null;	
		String		userId			= null;
		int			customerCk		= 0;
		String 		accountId 		= null;	
		String		refreshUrl		= null;
		String		returnUrl		= null;
		String		accountLinkType = null;
	    JSONObject 	jsonObj			= null;
		try {
			jsonObj 		= new JSONObject(postData);
			userId			= jsonObj.getString("userId");
			customerCk 		= jsonObj.getInt("custCk");
			accountId		= jsonObj.getString("accountId");
			refreshUrl		= jsonObj.getString("refreshUrl");	
			returnUrl		= jsonObj.getString("returnUrl");
			accountLinkType	= jsonObj.getString("accountLinkType");

			AccountLink accountLink = createAccountLink_Onboarding(accountId, refreshUrl, returnUrl, accountLinkType);
			String accountLinkUrl 	= accountLink.getUrl();
			if (accountLinkUrl		!=null){
				response 			= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, accountLinkUrl);
			}else {
				response 			= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when creating account_link, please contact Administration!");
			}		
		} catch (Exception e) {
			response 			= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when creating account_link, please contact Administration!");
			e.printStackTrace();
		}	
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(),  
													userId, String.valueOf(customerCk), null, null);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}

	@GET
	@Path("/accounts")
	@Produces(MediaType.APPLICATION_JSON)
    public String getAccount(@QueryParam("accountId")	String accountId) {
		String stripeAccount = null;
		try{
			stripeAccount = readAccount(accountId);
			
		} catch (Exception ex){
			ex.printStackTrace();
		}	
		return stripeAccount;
	}
	
	@POST
	@Path("/transfers/createtransfer/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public String newStripeTransfer(@Context HttpServletRequest request, @PathParam("PostData") String postData) {		
		String 		response 						= null;	
	    JSONObject 	jsonObj							= null;
	    //String		chargesTransfers				= null;
	    JSONArray	chargesTransfers				= null;
	    //HashMap<String, Object> mapChargesTransfers	= null;
	    String		userId							= null;
		int 		customerCk 						= 0;
		int			orderCk							= 0;
		String 		paymentMethodType 				= null;
		String		currency						= null;
		BigDecimal	chargeAmount					= null;
		String		sourceTransaction 				= null;
		int			chargeIndex						= 0;
		String 		transferGroup 					= null;//transferGroup is FMS transaction CK
		BigDecimal	artistFee 						= null;
		String		artistConnectAccountId 			= null;
		int			artistFeeIndex					= 0;
		Boolean     artistCardPaymentsCapability		= false;
		Boolean     artistTransfersCapability		= false;
		BigDecimal	generalIncome					= null;
		String		generalIncomeConnectAccountId 	= null;
		int			generalIncomeIndex				= 0;
		Boolean     generalIncomeCardPaymentsCapability= false;
		Boolean     generalIncomeTransfersCapability	= false;
		BigDecimal	tax								= null;
		String		taxConnectAccountId 			= null;
		int			taxIndex						= 0;
		Boolean     taxCardPaymentsCapability		= false;
		Boolean     taxTransfersCapability			= false;
		try {
			jsonObj 				= new JSONObject(postData);
			
			userId 					= jsonObj.getString("userId");
			customerCk 				= jsonObj.getInt("custCk");
			orderCk					= jsonObj.getInt("orderCk");
			paymentMethodType		= jsonObj.getString("paymentMethodType");
			currency				= jsonObj.getString("currency");
			//chargesTransfers		= jsonObj.getString("chargesTransfers");
			chargesTransfers		= jsonObj.getJSONArray("chargesTransfers");
			System.out.println("Inside StripeWS, newStripeTransfer, chargesTransfers: " + chargesTransfers);
			transferGroup 			= String.valueOf(jsonObj.getInt("transactionCk"));
			sourceTransaction   	= String.valueOf(jsonObj.getInt("transactionCk"));
			//JSONObject jsonChargesTransfers	= new JSONObject(chargesTransfers);		
			JSONObject jsonCharge 	= new JSONObject(chargesTransfers.get(0).toString());//jsonChargesTransfers.getJSONObject("charge");
			JSONObject jsonArtist 	= new JSONObject(chargesTransfers.get(1).toString());//jsonChargesTransfers.getJSONObject("artist");
			JSONObject jsonPlatform = new JSONObject(chargesTransfers.get(2).toString());//jsonChargesTransfers.getJSONObject("platform");
			JSONObject jsonTax 		= new JSONObject(chargesTransfers.get(3).toString());//jsonChargesTransfers.getJSONObject("tax");
			System.out.println("Inside StripeWS, newStripeTransfer, jsonCharge: " + jsonCharge);
			
			chargeAmount 			= new BigDecimal(jsonCharge.getDouble("amount"), MathContext.DECIMAL64).setScale(Utilities.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();								
			artistFee				= new BigDecimal(jsonArtist.getDouble("amount"), MathContext.DECIMAL64).setScale(Utilities.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
			generalIncome			= new BigDecimal(jsonPlatform.getDouble("amount"), MathContext.DECIMAL64).setScale(Utilities.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
			tax						= new BigDecimal(jsonTax.getDouble("amount"), MathContext.DECIMAL64).setScale(Utilities.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
			chargeIndex				= jsonCharge.getInt("index");
			artistFeeIndex			= jsonArtist.getInt("index");
			generalIncomeIndex		= jsonPlatform.getInt("index");
			taxIndex				= jsonTax.getInt("index");
			System.out.println("Inside StripeWS, newStripeTransfer, chargeAmount: " + chargeAmount);
			System.out.println("Inside StripeWS, newStripeTransfer, chargeIndex: " + chargeIndex);
			
			int artistCustomerCk	= jsonArtist.getInt("destination");
			System.out.println("Inside StripeWS, newStripeTransfer, artistCustomerCk: " + artistCustomerCk);
			ArrayList<Stripe_PaymentMethod> paymentMethodList = Stripe_PaymentMethodCRUD.readPaymentMethods(artistCustomerCk);
			if(!paymentMethodList.isEmpty()){
				artistConnectAccountId	= paymentMethodList.get(0).getStripeAccountId();
				//Mien note 12/22/2023: It's better to obtain Capabilities directly from Stripe stead of from FMS since the Stripe account might have been changed after it was saved in FMS.
				//artistCardPaymentCapability = paymentMethodList.get(0).getStripeAccountCapabilities_CardPayments();
				//artistTransferCapability = paymentMethodList.get(0).getStripeAccountCapabilities_Transfers();
				artistCardPaymentsCapability = readAccountCapabilities_CardPayments(artistConnectAccountId);
				artistTransfersCapability = readAccountCapabilities_Transfer(artistConnectAccountId);
				System.out.println("Inside StripeWS, newStripeTransfer, artistTransfersCapability: " + artistTransfersCapability);
			}
			
			int generalIncomeCustomerCk	= jsonPlatform.getInt("destination");
			System.out.println("Inside StripeWS, newStripeTransfer, generalIncomeCustomerCk: " + generalIncomeCustomerCk);
			ArrayList<Stripe_PaymentMethod> paymentMethodList1 = Stripe_PaymentMethodCRUD.readPaymentMethods(generalIncomeCustomerCk);
			if(!paymentMethodList1.isEmpty()){
				generalIncomeConnectAccountId	= paymentMethodList1.get(0).getStripeAccountId();
				//Mien note 12/22/2023: It's better to obtain Capabilities directly from Stripe stead of from FMS since the Stripe account might have been changed after it was saved in FMS.
				//generalIncomeCardPaymentCapability = paymentMethodList1.get(0).getStripeAccountCapabilities_CardPayments();
				//generalIncomeTransferCapability = paymentMethodList1.get(0).getStripeAccountCapabilities_Transfers();
				generalIncomeCardPaymentsCapability = readAccountCapabilities_CardPayments(generalIncomeConnectAccountId);
				generalIncomeTransfersCapability = readAccountCapabilities_Transfer(generalIncomeConnectAccountId);
				System.out.println("Inside StripeWS, newStripeTransfer, generalIncomeTransfersCapability: " + generalIncomeTransfersCapability);
			}
			
			int taxCustomerCk		= jsonTax.getInt("destination");
			ArrayList<Stripe_PaymentMethod> paymentMethodList2 = Stripe_PaymentMethodCRUD.readPaymentMethods(taxCustomerCk);
			if(!paymentMethodList2.isEmpty()){
				//Mien note 12/22/2023: It's better to obtain Capabilities directly from Stripe stead of from FMS since the Stripe account might have been changed after it was saved in FMS.
				taxConnectAccountId	= paymentMethodList2.get(0).getStripeAccountId();
				//taxCardPaymentCapability = paymentMethodList2.get(0).getStripeAccountCapabilities_CardPayments();
				//taxTransferCapability = paymentMethodList2.get(0).getStripeAccountCapabilities_Transfers();
				taxCardPaymentsCapability = readAccountCapabilities_CardPayments(taxConnectAccountId);
				taxTransfersCapability = readAccountCapabilities_Transfer(taxConnectAccountId);
				System.out.println("Inside StripeWS, newStripeTransfer, taxTransfersCapability: " + taxTransfersCapability);
			}
			//Mien note 10/06/2022: It needs to break the retVal in case artistConnectAccountId, generalIncomeConnectAccountId, taxConnectAccountId does not exist
			//Mien note 12/19/2023: Fixed
			if ((artistConnectAccountId.isEmpty()||!artistCardPaymentsCapability||!artistTransfersCapability)||
					(generalIncomeConnectAccountId.isEmpty()||!generalIncomeCardPaymentsCapability||!generalIncomeTransfersCapability)||
					(taxConnectAccountId.isEmpty()||!taxCardPaymentsCapability||!taxTransfersCapability)) {
				response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when transfering fund, missing an account ID, please contact Administration!");
			} else {
				HashMap<Boolean, String> returnVal = createChargesTransfer_SeparateChargesTransfers(paymentMethodType, currency, chargeAmount, sourceTransaction, chargeIndex, transferGroup, 
														artistFee, artistConnectAccountId, artistFeeIndex, 
														generalIncome, generalIncomeConnectAccountId, generalIncomeIndex,
														tax, taxConnectAccountId, taxIndex);
	
				if (returnVal.containsKey(true)){
					response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, "Transfers succeed.");
				}else { 
					response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when transfering fund, please contact Administration! " + returnVal.get(false));		 
				}
			}
				    
		} catch (Exception e) {
			response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when transfering fund, please contact Administration!");
			e.printStackTrace();
		}

		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
												userId, String.valueOf(customerCk), String.valueOf(orderCk), sourceTransaction);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		System.out.println("Inside StripeWS, newStripeTransfer, response: " + response);
		return response;
	}
	@POST
	@Path("/transfers/:id/createreversal/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
	@Consumes(MediaType.APPLICATION_JSON)
	public String newStripeReverseTransfer(@Context HttpServletRequest request, @PathParam("PostData") String postData) {		
		String 		response 						= null;	
	    JSONObject 	jsonObj							= null;
	    String		userId							= null;
	    int			customerCk						= 0;
	    int 		orderCk							= 0;
	    //String		reverseTransfers				= null;
	    JSONObject 	reverseTransfers				= null;
	    int			sourceTransactionId				= 0;
	    BigDecimal	chargeAmount					= null;
		String		chargeId 						= null;
		BigDecimal	generalIncome					= null;
		String		generalIncomeTransferId 		= null;
		BigDecimal	artistFee 						= null;
		String		artistFeeTransferId 				= null;
		BigDecimal	tax								= null;
		String		taxTransferId 					= null;
		System.out.println("Inside StripeWS, newStripeReverseTransfer, postData: " + postData);
		try {
			jsonObj 								= new JSONObject(postData);			
			//reverseTransfers						= jsonObj.getString("reverseTransfers");
			reverseTransfers						= jsonObj.getJSONObject("reverseTransfers");
			//JSONObject jsonReverseTransfers			= new JSONObject(reverseTransfers);		
			
			userId									= reverseTransfers.getString("userId");
			customerCk								= reverseTransfers.getInt("custCk");
			orderCk									= reverseTransfers.getInt("orderCk");
			JSONObject jsonGroupReverseTransfer 	= reverseTransfers.getJSONObject("transferGroup");
			JSONObject jsonPlatformReverseTransfer 	= reverseTransfers.getJSONObject("platform");
			JSONObject jsonArtistReverseTranfer 	= reverseTransfers.getJSONObject("artist");
			JSONObject jsonTaxReverseTransfer 		= reverseTransfers.getJSONObject("tax");
			
			chargeAmount 	= new BigDecimal(jsonGroupReverseTransfer.getDouble("amount"), MathContext.DECIMAL64).setScale(Utilities.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
			generalIncome 	= new BigDecimal(jsonPlatformReverseTransfer.getDouble("amount"), MathContext.DECIMAL64).setScale(Utilities.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();								
			artistFee		= new BigDecimal(jsonArtistReverseTranfer.getDouble("amount"), MathContext.DECIMAL64).setScale(Utilities.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
			tax				= new BigDecimal(jsonTaxReverseTransfer.getDouble("amount"), MathContext.DECIMAL64).setScale(Utilities.BIG_DECIMAL_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();

			JSONObject jsonGroupTransferId 			= jsonGroupReverseTransfer.getJSONObject("transferId");
			sourceTransactionId						= jsonGroupTransferId.getInt("invoiceTransactionCk");
			int groupTransfer						= jsonGroupTransferId.getInt("invoiceTransactionCk");
			int chargeIndex							= jsonGroupTransferId.getInt("index");	
			chargeId								= getChargeId(groupTransfer,
																	chargeIndex);
			
			JSONObject jsonArtistTransferId 		= jsonArtistReverseTranfer.getJSONObject("transferId");
			int artistFeeTransfer						= jsonArtistTransferId.getInt("invoiceTransactionCk");
			int artistFeeIndex						= jsonArtistTransferId.getInt("index");
			artistFeeTransferId						= getTransferId(artistFeeTransfer,
																	artistFeeIndex);
			System.out.println("Inside newStripeReverseTransfer, artistFeeTransferId: " + artistFeeTransferId);
			
			JSONObject jsonGeneralIncomeTransferId 	= jsonPlatformReverseTransfer.getJSONObject("transferId");
			int generalIncomeTransfer				= jsonGeneralIncomeTransferId.getInt("invoiceTransactionCk");
			int generalIncomeIndex					= jsonGeneralIncomeTransferId.getInt("index");
			generalIncomeTransferId					= getTransferId(generalIncomeTransfer,
																	generalIncomeIndex);
			
			JSONObject jsonTaxTransferId 			= jsonTaxReverseTransfer.getJSONObject("transferId");
			int taxTransfer							= jsonTaxTransferId.getInt("invoiceTransactionCk");
			int taxIndex							= jsonTaxTransferId.getInt("index");
			taxTransferId							= getTransferId(taxTransfer,
																	taxIndex);
			//Create a refund
			
			String refund = createRefund(groupTransfer, 
										chargeIndex, 
										chargeId);
			
			//Create 3 reverse transfers
			if(refund!=null){			
				Boolean returnVal1 = createTransferReversal(groupTransfer, chargeIndex, chargeId, refund,
															artistFeeTransferId, artistFee, artistFeeIndex,
															generalIncomeTransferId, generalIncome, generalIncomeIndex,
															taxTransferId, tax, taxIndex);
				
				if (returnVal1){
					response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, "Reverse Transfers succeed.");
				}else {
					response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when reversing transfer, please contact Administration!");
				}
			} else{
				response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when reversing transfer, please contact Administration!");
			}
		} catch (Exception e) {
			response = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when reversing transfer, please contact Administration! " + e);
			e.printStackTrace();
		}	
		
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(),
													userId, String.valueOf(customerCk), String.valueOf(orderCk), String.valueOf(sourceTransactionId));
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}
	
	private /*Account*/ String createAccount_Express(int customerCk, String country, String email){
		String	jsonAccount = null;
		Account account = null;
		Stripe 	stripe 	= new Stripe();
		//Check if the account NOT exists, then create a new account. Else, update the existing account. For now, it has to check if the account exist against FMS Payment Method table
		//Stripe doesn't allow a method to check if the account with email exists.
		//Boolean isPaymentMethodExist = false;
		try {
			ArrayList<Stripe_PaymentMethod> paymentMethodList = Stripe_PaymentMethodCRUD.readPaymentMethods(customerCk);
			if (paymentMethodList.isEmpty()){
				account = stripe.createAccount_Express(country, email);
			} else{
				Stripe_PaymentMethod paymentMethod = paymentMethodList.get(0);
                if (paymentMethod != null) {
                    String accountId = paymentMethod.getStripeAccountId();
                    account = stripe.updateAccount_Express(accountId,  country, email);
                }
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		jsonAccount = account.toJson();
		//return account;
		return jsonAccount;
	}
	private AccountLink createAccountLink_Onboarding(String accountId, String refreshUrl, String returnUrl, String accountLinkType){
		AccountLink accountLink = null;
		Stripe 	stripe 	= new Stripe();
		accountLink = stripe.createAccountLink_Onboarding(accountId);
		return accountLink;
	}
	private String createExternalAccount_BankAccount(String stripeAccountId, String customerFullName, String bankName, String routingNo, String accountNo){
		Stripe 	stripe 	= new Stripe();
		String strBankAccount = stripe.createExternalAccount_BankAccount(stripeAccountId, customerFullName, bankName, routingNo, accountNo);
		return strBankAccount;
	}
	/*
	private String updateExternalAccount_BankAccount(String stripeAccountId, String customerFullName, String bankName, String routingNo, String accountNo){
		Stripe 	stripe 	= new Stripe();
		String strBankAccount = stripe.updateExternalAccount_BankAccount(stripeAccountId, customerFullName, bankName, routingNo, accountNo);
		return strBankAccount;
	}
	*/
	private String deleteAndCreateExternalAccount_BankAccount(String stripeAccountId, String customerFullName, String bankName, String routingNo, String accountNo){
		Stripe 	stripe 	= new Stripe();
		String strBankAccount = stripe.deleteAndCreateExternalAccount_BankAccount(stripeAccountId, customerFullName, bankName, routingNo, accountNo);
		return strBankAccount;
	}
	
	private String readAccount(String stripeAccountId){
		Stripe stripe = new Stripe();
		String account = String.valueOf(stripe.readAccount(stripeAccountId));
		return account;
	}
	private Boolean readAccountCapabilities_CardPayments(String stripeAccountId) {
		Stripe stripe = new Stripe();
		String accountCapabilities_CardPayments_Status = stripe.readAccountCapabilities_CardPayments_Status(stripeAccountId);
		return (accountCapabilities_CardPayments_Status.equals("active"))?true:false;
	}
	private Boolean readAccountCapabilities_Transfer(String stripeAccountId) {
		Stripe stripe = new Stripe();
		String accountCapabilities_Transfers_Status = stripe.readAccountCapabilities_Transfers_Status(stripeAccountId);
		return (accountCapabilities_Transfers_Status.equals("active"))?true:false;
	}
	private HashMap<Boolean, String> createChargesTransfer_SeparateChargesTransfers(String 		paymentMethodType,
														String		currency,
														BigDecimal	chargeAmount,
														String		sourceTransaction,
														int 		chargeIndex,
														String 		transferGroup,
														BigDecimal	artistFee,
														String		artistConnectAccountId,
														int 		artistFeeIndex,
														BigDecimal	generalIncome,
														String		generalIncomeConnectAccountId,
														int 		generalIncomeIndex,
														BigDecimal	tax,
														String		taxConnectAccountId,
														int			taxIndex){
	
		Stripe stripe = new Stripe();
		return stripe.createChargesTransfer_SeparateChargesTransfers(paymentMethodType, currency, chargeAmount, sourceTransaction, chargeIndex, transferGroup, 
																artistFee, artistConnectAccountId, artistFeeIndex, 
																generalIncome, generalIncomeConnectAccountId, generalIncomeIndex,
																tax, taxConnectAccountId, taxIndex);
		
	}
	/*
	private String createRefund(String chargeId){
		Stripe stripe = new Stripe();
		return stripe.createRefund(chargeId).toString();
	}
	*/
	private String createRefund(int groupTransfer, int groupIndex, String chargeId){
		Stripe stripe = new Stripe();
		return stripe.createRefund(groupTransfer, groupIndex, chargeId);
	}
	/*
	private Boolean createTransferReversal(String artistTransferId, BigDecimal artistFee,
			String generalIncomeTransferId, BigDecimal generalIncome,
			String taxTransferId, BigDecimal tax){
		Stripe stripe = new Stripe();
		return stripe.createTransferReversal(artistTransferId, artistFee,
											generalIncomeTransferId, generalIncome, 
											taxTransferId, tax);
	}
	*/
	private Boolean createTransferReversal(int groupTransfer, int groupIndex, String chargeId, String refundId,
										String artistTransferId, BigDecimal artistFee, int artistFeeIndex,
										String generalIncomeTransferId, BigDecimal generalIncome, int generalIncomeIndex,
										String taxTransferId, BigDecimal tax, int taxIndex){
		Stripe stripe = new Stripe();
		return stripe.createTransferReversal(groupTransfer, groupIndex, chargeId, refundId,
											artistTransferId, artistFee, artistFeeIndex,
											generalIncomeTransferId, generalIncome, generalIncomeIndex,
											taxTransferId, tax, taxIndex);
	}

	private String getTransferId (int transferGroup, int index){
		String transferId = null;
		Stripe_PaymentTransfer stripe_PaymentTransfer = new Stripe_PaymentTransfer();
		try {
			stripe_PaymentTransfer = Stripe_PaymentTransferCRUD.readPaymentTransfer(transferGroup, index).get(0);
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		transferId = stripe_PaymentTransfer.getStripeTransferId();
		return transferId;
	}
	private String getChargeId (int transferGroup, int index){
		String chargeId = null;
		Stripe_PaymentTransfer stripe_PaymentTransfer = new Stripe_PaymentTransfer();
		try {
			stripe_PaymentTransfer = Stripe_PaymentTransferCRUD.readPaymentTransfer(transferGroup, index).get(0);
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		chargeId = stripe_PaymentTransfer.getStripeChargeId();
		return chargeId;
	}
}
