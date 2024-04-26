package com.fms.jersey;

import java.math.BigDecimal;
import java.math.MathContext;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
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

import com.fms.crud.OrderCRUD;
import com.fms.crud.PaymentCRUD;
import com.fms.dto.BrainTree_CreditCard;
import com.fms.dto.Payment;
import com.fms.dto.Product;
import com.fms.utility.FMSThreadContextConfigutation;
import com.fms.utility.Utilities;
import com.google.gson.Gson;

@Path("/payment")
public class PaymentWS {
	private static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(PaymentWS.class);
	@GET
	@Path("/getpayments")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/payment/getpayments?customerid=9165&orderid=14432
    public String getPayment(@QueryParam("customerck")	int customerCk,
    						 @QueryParam("orderck") 	int orderCk,
    						 @QueryParam("paymentBrainTreeTranStatus") String paymentBrainTreeTranStatus) {
		String payments = null;
		ArrayList<Payment> paymentList = new ArrayList<>();	
		try{
			paymentList = readPayments(customerCk, orderCk, paymentBrainTreeTranStatus);
			Gson gson 	= new Gson();
			payments 	= gson.toJson(paymentList);
		} catch (Exception ex){
			ex.printStackTrace();
		}
		return payments;
	}
	@POST
	@Path("/getpaymentsbydatetranstatususerid/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)	
    public String getPaymentByDateRangeTranStatusAndUserId(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
	    JSONObject 		jsonObj;
	    String			userId				= null;
	    JSONArray 		jsonArrDateRange 	= null;
	    JSONArray 		jsonArrPaymentStatus= null;
	    ArrayList<String>	dateRangeList	= null;
	    ArrayList<String>	paymentStatusList= null;
	    ArrayList<Payment> paymentList 		= new ArrayList<>();	
		String			payments			= null;		
		try{
		    jsonObj 			= new JSONObject(postData);
		    userId				= jsonObj.getString("userId");
		    jsonArrDateRange	= jsonObj.getJSONArray("dateRange");
		    jsonArrPaymentStatus= jsonObj.getJSONArray("paymentStatus");
		    dateRangeList		= Utilities.fromJsonArrayToJavaArray(jsonArrDateRange);
		    paymentStatusList	= Utilities.fromJsonArrayToJavaArray(jsonArrPaymentStatus);
		    String dateFrom 	= dateRangeList.get(0);
		    String dateTo		= dateRangeList.get(1);
		    java.util.Date javaDtFrom;
			if(dateFrom!=null){
				javaDtFrom 	= Utilities.JAVA_SDF_WITHOUT_TIME.parse(dateFrom);} else 
				javaDtFrom 	= Utilities.toUnknownFuture();
			Timestamp tsDateFrom	= new Timestamp(javaDtFrom.getTime());
			
			java.util.Date javaDtTo;
			if(dateTo!=null){
				javaDtTo 	= Utilities.JAVA_SDF_WITHOUT_TIME.parse(dateTo);
			} else 
				javaDtTo 	= Utilities.toUnknownFuture();
			Timestamp tsDateTo 		= new Timestamp(javaDtTo.getTime());
		    
			paymentList = readPaymentsByDateRangeTranStatusAndUserId(userId, tsDateFrom, tsDateTo, paymentStatusList);
			
			Gson gson 	= new Gson();
			payments 	= gson.toJson(paymentList);
		} catch (Exception ex){
			ex.printStackTrace();
		}
		//respond = Utility.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, payments);
		return payments;
	}
	@POST
	@Path("/createpayment/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
    public String newPayment(@Context HttpServletRequest request, @PathParam("PostData") String postData){								
		String 		respond 	= null;	
	    JSONObject 	jsonObj		= null;
	    int 		returnCode 	= 0;
	    String		userId		= null;
	    int			orderCk 	= 0;
		int 		customerCk 	= 0;
		String		brainTreeTransactionId	  = null;			
		BigDecimal 	paymentAmount;
		String		orderStatus				  = null;
		String		paymentInstrumentType	  = null;
		String		otherDetails			  = null;
		String 		modifyPaymentUser 		  = null;
		JSONObject 	cardInfo				  = null;
		String 		cardType 				  = null;
		String 		cardNumber				  = null;
		String 		cardExpiredMonth          = null;
		String 		cardExpiredYear           = null;
		String 		cardCvv					  = null;
		String 		cardCountry 			  = null;
		String 		cardZipCode 			  = null;
		String 		cardUniqueIdentifier	  = null;

		try {
			jsonObj 					= new JSONObject(postData);
			userId						= jsonObj.getString("userId");
			orderCk 					= jsonObj.getInt("orderCk");
			customerCk 					= jsonObj.getInt("customerCk");
			brainTreeTransactionId 		= jsonObj.getString("transactionId");
			paymentAmount   			= new BigDecimal(jsonObj.getString("amount"), MathContext.DECIMAL64);
			orderStatus					= jsonObj.getString("status");
			paymentInstrumentType		= jsonObj.getString("paymentInstrumentType");
			otherDetails			  	= jsonObj.getString("otherDetails");
			modifyPaymentUser		  	= String.valueOf(jsonObj.getInt("customerCk"));
			cardInfo					= jsonObj.getJSONObject("cardInfo");
			cardType 					= cardInfo.getString("card_type");
			cardNumber 					= cardInfo.getString("card_masked_number");
			cardExpiredMonth 			= cardInfo.getString("card_expiration_month");
			cardExpiredYear 			= cardInfo.getString("card_expiration_year");
			cardCvv 					= "";
			cardCountry 				= cardInfo.getString("card_country_issurance");
			cardZipCode 				= "";
			cardUniqueIdentifier 		= cardInfo.getString("card_unique_identifier");			
			
			returnCode = createPayment(orderCk, userId, customerCk, paymentInstrumentType, orderStatus,
					cardType, cardNumber, cardExpiredMonth, cardExpiredYear, cardCvv, cardCountry, cardZipCode, cardUniqueIdentifier,
					paymentAmount, otherDetails, brainTreeTransactionId, modifyPaymentUser);	
			if (returnCode >= 0) {
				respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, returnCode);
			}else if (returnCode == -10) {
				respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!");
			}
		
		} catch (Exception e) {
			e.printStackTrace();
		}	
		
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
				userId, String.valueOf(customerCk), String.valueOf(orderCk), brainTreeTransactionId);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();

		return respond;
	}
	private static ArrayList<Payment> readPayments(int customerCk, int orderCk, String paymentBrainTreeTranStatus){	
		ArrayList<Payment> paymentList = new ArrayList<Payment>();
		try {
			if (!paymentBrainTreeTranStatus.trim().isEmpty() && paymentBrainTreeTranStatus!=null){
				paymentList = PaymentCRUD.readPayments(customerCk, orderCk, paymentBrainTreeTranStatus);			
			} else {
				paymentList = PaymentCRUD.readPayments(customerCk, orderCk, null);
			}		
		} catch (Exception e) {
			paymentList = null;
			e.printStackTrace();
		} 
		return paymentList;
	}
	private static ArrayList<Payment> readPaymentsByDateRangeTranStatusAndUserId(String userId, Timestamp dateFrom, Timestamp dateTo, ArrayList<String> paymentStatus){	
		ArrayList<Payment> paymentList = new ArrayList<Payment>();
		try {
			paymentList = PaymentCRUD.readPaymentsByDateRangeTranStatusAndUserId(userId, dateFrom, dateTo, paymentStatus);			
				
		} catch (Exception e) {
			paymentList = null;
			e.printStackTrace();
		} 
		return paymentList;
	}

	private static int createPayment(int		orderCk,
									String		userId,
									int 		customerCk,
									String 		paymentMethod,
									String 		orderStatus,
									
									String 		cardType, 
									String		cardNumber, 
									String		cardExpiredMonth, 
									String		cardExpiredYear, 
									String 		cardCvv, 
									String		cardCountry, 
									String 		cardZipCode, 
									String		cardUniqueIdentifier,
									
									BigDecimal 	paymentAmount,
									String 		otherDetails,
									String		brainTreeTransactionId,
									String		modifyPaymentUser){
		int result = -10;
		try {
			int insertedRec = PaymentCRUD.createPayment(orderCk, userId, customerCk, paymentMethod, orderStatus,
													cardType, cardNumber, cardExpiredMonth, cardExpiredYear, cardCvv, cardCountry, cardZipCode, cardUniqueIdentifier,
													paymentAmount, otherDetails, brainTreeTransactionId, modifyPaymentUser);
			if (insertedRec >= 0 ){
				result = insertedRec;
			} 
		}catch (SQLException sqle){
			sqle.printStackTrace();
		}
		return result;
	}
	
}
