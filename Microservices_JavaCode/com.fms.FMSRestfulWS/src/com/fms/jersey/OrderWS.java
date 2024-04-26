package com.fms.jersey;

import java.math.BigDecimal;
import java.math.MathContext;
import java.net.CookieStore;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;

import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.fms.crud.OrderCRUD;
import com.fms.dto.BrainTree_CreditCard;
import com.fms.dto.Order;
import com.fms.dto.OrderDetails;
import com.fms.dto.Product;
import com.fms.utility.FMSThreadContextConfigutation;
import com.fms.utility.Utilities;
import com.google.gson.Gson;

@Path("/order")
public class OrderWS {
	private static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(OrderWS.class);
	@GET
	@Path("/createorderinput")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/order/createorderinput?productCk=23&productQuantity=1&productPrice=100&orderDetailComments=comments
    public String newOrderInput(
			    		@QueryParam("productCk")			int 		productCk,
			    		@QueryParam("productQuantity")		int 		productQuantity,
			    		@QueryParam("productPrice")			BigDecimal 	productPrice,
			    		@QueryParam("orderDetailComments")	String 		orderDetailComments){
		String respond = null;
		int returnCode = createOrderInputs(productCk, productQuantity, productPrice, orderDetailComments);
		if (returnCode >= 0) {
			respond = Utilities.constructJSON("orderinput", true, returnCode);
		} else if (returnCode == -10) {
			respond = Utilities.constructJSON("orderinput", false, "Error occured, please contact Administration!");
		}
		return respond;
	}

	@POST
	@Path("/createorderwithdetails/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/order/createorderwithdetails?customerCk=21&orderPlacedDt=2018-06-20&orderPlacedAddress=ORDER_ADDRESS&orderTotalAmt=100&orderStatus=ORDER_STATUS&orderPaidDt=2099-12-31&orderDeliveredDt=2099-12-31&orderComments=ORDER_COMMENTS&modifyOrderUser=c10@mail.com&selectedProducts={"productCk":8}&selectedProducts={"productCk":9}&paymentMethod=VISA&cardCk=23&paymentAmout=0&otherDetails=ORDER_OTHER_DETAILS	
    public String newOrderWithDetails(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
		String 			respond 				= null;	
		int 			returnCode 				= 0;
	    JSONObject 		jsonObj;
	    JSONArray 		jsonArrayProduct 		= null;
	    List<Product> 	list 					= null;
	    JSONObject 		cardInfo 				= null;
	    String			userId					= null;
	    int 			customerCk 				= 0;
	    String 			orderPlacedDt;
	    Timestamp 		tsOrderPlacedDate 		= null;
	    String 			orderPlacedAddress 		= null;
	    BigDecimal 		orderTotalAmt 			= null;
	    String 			orderStatus 			= null;
	    String 			orderPaidDt;
	    Timestamp 		tsOrderPaidDt 			= null;
	    String 			orderDeliveredDt;
	    Timestamp 		tsOrderDeliveredDt 		= null;
	    
	    String 			orderComments 			= null;
	    String 			modifyOrderUser 		= null;
	    String 			paymentMethod 			= null;
	    
	    BigDecimal 		paymentAmount 			= null;
	    String 			otherDetails 			= null;
	    String			brainTreeTransactionId 	= null;
	    String			brainTreeTransactionCreatedDt 	= null;
	    Timestamp 		tsBrainTreeTransactionCreatedDt = null;
	    Boolean			brainTreeIsRefunded		= null;
		System.out.println("Inside OrderWS, newOrderWithDetails, postData: " + postData);
		try {
			jsonObj 			= new JSONObject(postData);
			jsonArrayProduct	= jsonObj.getJSONArray("selectedList");
			userId				= jsonObj.getString("userId");
			customerCk 			= jsonObj.getInt("customerCk");
			
			orderPlacedDt 		= jsonObj.getString("orderPlacedDt");
			orderPlacedDt 		= orderPlacedDt.replace("+", " ");
			System.out.println("Inside OrderWS, newOrderWithDetails, orderPlacedDt: " + orderPlacedDt);
			
			orderPlacedAddress 	= jsonObj.getString("orderPlacedAddress");
			orderPlacedAddress  = orderPlacedAddress.replace("+", " ");
			System.out.println("Inside OrderWS, newOrderWithDetails, orderPlacedAddress: " + orderPlacedAddress);
			
			orderTotalAmt 		= new BigDecimal(jsonObj.getDouble("orderTotalAmt"), MathContext.DECIMAL64);
			orderStatus 		= jsonObj.getString("orderStatus");
			
			orderPaidDt 		= jsonObj.getString("orderPaidDt");
			orderPaidDt 		= orderPaidDt.replace("+", " ");
			
			orderDeliveredDt 	= jsonObj.getString("orderDeliveredDt");
			orderDeliveredDt 	= orderDeliveredDt.replace("+", " ");
			
			orderComments 		= jsonObj.getString("orderComments");
			orderComments       = orderComments.replace("+", " ");
			
			modifyOrderUser 	= jsonObj.getString("modifyOrderUser");
			paymentMethod 		= jsonObj.getString("paymentMethod");

			cardInfo 			= jsonObj.getJSONObject("cardInfo");
			paymentAmount 		= new BigDecimal(jsonObj.getDouble("paymentAmount"), MathContext.DECIMAL64);
			
			otherDetails 		= jsonObj.getString("otherDetails");
			otherDetails 		= otherDetails.replace("+", " ");
			
			brainTreeTransactionId = jsonObj.getString("brainTreeTransactionId");

			brainTreeTransactionCreatedDt = jsonObj.getString("brainTreeTransactionCreatedDt");
			brainTreeTransactionCreatedDt 	= brainTreeTransactionCreatedDt.replace("+", " ");
			
			brainTreeIsRefunded = jsonObj.getBoolean("brainTreeIsRefunded");
			
			java.util.Date javaOrderPlacedDt; 
			if(!orderPlacedDt.equals("")){
				javaOrderPlacedDt 	= Utilities.JAVA_SDF_WITH_TIME.parse(orderPlacedDt);
			} else 
				javaOrderPlacedDt 	= Utilities.toUnknownFuture();
			tsOrderPlacedDate 		= new Timestamp(javaOrderPlacedDt.getTime());
			
			java.util.Date javaOrderPaidDt;
			if(!orderPaidDt.equals("")){
				javaOrderPaidDt		= Utilities.JAVA_SDF_WITH_TIME.parse(orderPaidDt);
			} else 
				javaOrderPaidDt 	= Utilities.toUnknownFuture();
			tsOrderPaidDt 			= new Timestamp(javaOrderPaidDt.getTime());
			
			java.util.Date javaOrderDeliveredDt;
			if (!orderDeliveredDt.equals("")){		
				javaOrderDeliveredDt	= Utilities.JAVA_SDF_WITH_TIME.parse(orderDeliveredDt);
			} else 
				javaOrderDeliveredDt 	= Utilities.toUnknownFuture();
			tsOrderDeliveredDt 			= new Timestamp(javaOrderDeliveredDt.getTime());

			//Mien note 11/02/2022: brainTreeTransactionCreatedDt is in form of sql timestamp
			tsBrainTreeTransactionCreatedDt 		= Timestamp.valueOf(brainTreeTransactionCreatedDt);
			
			list = Product.fromJsonToJava(jsonArrayProduct.toString().replace("+", " "));
			System.out.println("Inside OrderWS, newOrderWithDetails, list: " + list);
			
			returnCode = createOrderWithDetails(userId, customerCk, tsOrderPlacedDate, orderPlacedAddress, orderTotalAmt,
										orderStatus, tsOrderPaidDt, tsOrderDeliveredDt, orderComments, modifyOrderUser,
										(ArrayList<Product>) list, 
										cardInfo, 
										paymentMethod, paymentAmount, otherDetails, brainTreeTransactionId, tsBrainTreeTransactionCreatedDt, brainTreeIsRefunded);
			
			if (returnCode > 0) {
				respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, returnCode);
			}else if (returnCode == -1) {
				respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You placed this order before.");
			}else if (returnCode == -2) {
				respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You entered more than the allowed number of characters");
			}else if (returnCode == -3){
				respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Order refer to a product or artist which doesn't exist, or there is an issue with customer's credentials, please contact Administrator!");
			}
			else if (returnCode == -10) {
				respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!");
			}
		} catch (Exception e) {
			e.printStackTrace();
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when processing order input data");
			
		}
		//MIEN NOTE 9/4/2021: request.getRemoteUser() always returns null. There is some configuration required if you want all JEE security features. Check tomcat.apache.org/tomcat-7.0-doc/realm-howto.html

		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, String.valueOf(customerCk), String.valueOf(returnCode), null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();
		return respond;
	}
	/*
	@GET
	@Path("/createorder")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/order/createorder?customerCk=607&orderPlacedDt=2017-10-09&orderPlacedAddress=orderPlacedAddress&orderTotalAmt=25&orderStatus=Processing&orderPaidDt=&orderDeliveredDt=&orderComments=Comments&modifyOrderUser=Mien&artistCk=285&orderQuantity=1&orderDetailComments=Detail Comments&paymentMethod=VISA&cardCk=23&paymentAmout=&otherDetails=	
	//@Consumes(MediaType.APPLICATION_JSON)
    public String newOrder(
			    		@QueryParam("customerCk") 			int 		customerCk,
			    		@QueryParam("orderPlacedDt") 		Date 		orderPlacedDt,
			    		@QueryParam("orderPlacedAddress")	String 		orderPlacedAddress,
			    		@QueryParam("orderTotalAmt")		BigDecimal 	orderTotalAmt,
			    		@QueryParam("orderStatus")			String 		orderStatus,
			    		@QueryParam("orderPaidDt")			Date 		orderPaidDt,
			    		@QueryParam("orderDeliveredDt")		Date 		orderDeliveredDt,
			    		@QueryParam("orderComments")		String 		orderComments,
			    		@QueryParam("modifyOrderUser")		String 		modifyOrderUser,
			    		@QueryParam("artistCk")				int 		artistCk,
			    		@QueryParam("orderQuantity")		int 		orderQuantity,
			    		@QueryParam("orderDetailComments")	String 		orderDetailComments,
			    		@QueryParam("paymentMethod")		String 		paymentMethod,
			    		@QueryParam("cardCk")				int 		cardCk,
			    		@QueryParam("cardInfo")				String 		cardInfo,
			    		@QueryParam("paymentAmout")			BigDecimal 	paymentAmout,
			    		@QueryParam("otherDetails")			String 		otherDetails) {
		String respond = null;
		int returnCode = createOrder(customerCk, orderPlacedDt, orderPlacedAddress, orderTotalAmt,
									orderStatus, orderPaidDt, orderDeliveredDt, orderComments, modifyOrderUser,
									artistCk, orderQuantity, orderDetailComments, paymentMethod,
									cardCk, cardInfo, paymentAmout, otherDetails);
		if (returnCode > 0) {
			respond = Utility.constructJSON("register", true, returnCode);
		}else if (returnCode == -1) {
			respond = Utility.constructJSON("register", false, "You placed this order before.");
		}else if (returnCode == -2) {
			respond = Utility.constructJSON("register", false, "You entered more than the allowed number of characters");
		}else if (returnCode == -3){
			respond = Utility.constructJSON("register", false, "Order refer to a product or artist which don't exist, please contact Administrator!");
		}
		else if (returnCode == -10) {
			respond = Utility.constructJSON("register", false, "Error occured, please contact Administrator!");
		}
		return respond;
	}
	*/
	
	@GET
	@Path("/getcomingorders")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/order/getorders?userid=a6@mail.com
    public String getComingOrders(@QueryParam("userid")	String	userID) {
		String orders = null;
		try{
			ArrayList<Order> orderList = readComingOrdersList(userID);
			if(!orderList.isEmpty()){
				Gson gson = new Gson();
				orders = gson.toJson(orderList);
			}
			else 
				orders = Utilities.constructJSON("getComingOrders", false, "No orders is placed.");
		} catch (Exception ex){
			ex.printStackTrace();
			orders = Utilities.constructJSON("getComingOrders", false, "Loading orders error, please contact Administrator.");
		}
		return orders;

	}
	@GET
	@Path("/getpastorders")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/order/getorders?userid=a6@mail.com
    public String getPastOrders(@QueryParam("userid")	String	userID) {
		String orders = null;
		try{
			ArrayList<Order> orderList = readPastOrdersList(userID);
			if(!orderList.isEmpty()){
				Gson gson = new Gson();
				orders = gson.toJson(orderList);
			}
			else
				orders = Utilities.constructJSON("getPastOrders", false, "No orders in the past.");
		} catch (Exception ex){
			orders = Utilities.constructJSON("getPastOrders", false, "Loading historical orders error, please contact Administrator.");
			ex.printStackTrace();
		}
		return orders;

	}
	@GET
	@Path("/getorderdetails")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/order/getorderdetails?orderck=2071
    public String getOrderDetails(@QueryParam("orderck")	int	orderCk) {
		String orderDetails = null;
		try{
			ArrayList<OrderDetails> orderDetailsList = readOrderDetails(orderCk);
			Gson gson = new Gson();
			orderDetails = gson.toJson(orderDetailsList);
		} catch (Exception ex){
			ex.printStackTrace();
		}
		return orderDetails;
	}
	
	@POST
	@Path("/updateorderwithtransactionid/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/order/createorderwithdetails?customerCk=21&orderPlacedDt=2018-06-20&orderPlacedAddress=ORDER_ADDRESS&orderTotalAmt=100&orderStatus=ORDER_STATUS&orderPaidDt=2099-12-31&orderDeliveredDt=2099-12-31&orderComments=ORDER_COMMENTS&modifyOrderUser=c10@mail.com&selectedProducts={"productCk":8}&selectedProducts={"productCk":9}&paymentMethod=VISA&cardCk=23&paymentAmout=0&otherDetails=ORDER_OTHER_DETAILS	
    public String updateOrderWithTransactionId(@Context HttpServletRequest request, @PathParam("PostData") String postData){
		String 			respond = null;	
		int 			returnCode = 0;	
	    JSONObject 		jsonObj;
	    String			userId= null;
	    String			brainTreeTransactionId = null;
	    BigDecimal 		orderPaymentAmt = null;
	    String 			orderStatus = null;
	    String 			orderComments = null;
		
		try {
			jsonObj 				= new JSONObject(postData);
			userId					= jsonObj.getString("userId");
			brainTreeTransactionId 	= jsonObj.getString("brainTreeTransactionId");
			orderPaymentAmt 		= new BigDecimal(jsonObj.getString("paymentAmount"), MathContext.DECIMAL64);
			orderStatus 			= jsonObj.getString("orderStatus");
			orderComments 			= jsonObj.getString("orderComments");
			//MIEN NOTE 2/6/2021: The orderActualDeliveredDt is transfered from client, which must be stored in the memory for a while (from the time the client is installed)
			//Therefore, this value is not exact "RIGHT NOW" timestamp. NEED TO FIX.
			//MIEN NOTE 2/7/2021: FIXED, instead of carrying the current timestamp in the variable to the service, update it directly in the SP
			
			returnCode = updateOrderWithTractionId(brainTreeTransactionId, orderPaymentAmt, orderStatus, orderComments);
			if (returnCode >= 0) {
				respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, returnCode);
			}
			else if (returnCode == -10) {
				respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!");
			}
			
		} catch (JSONException e1) {
			e1.printStackTrace();
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when processing input data");
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, null, null, brainTreeTransactionId);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();
		return respond;
	}
	
	@POST
	@Path("/updateorderwithtransactionid_returnupdatedrec/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/order/createorderwithdetails?customerCk=21&orderPlacedDt=2018-06-20&orderPlacedAddress=ORDER_ADDRESS&orderTotalAmt=100&orderStatus=ORDER_STATUS&orderPaidDt=2099-12-31&orderDeliveredDt=2099-12-31&orderComments=ORDER_COMMENTS&modifyOrderUser=c10@mail.com&selectedProducts={"productCk":8}&selectedProducts={"productCk":9}&paymentMethod=VISA&cardCk=23&paymentAmout=0&otherDetails=ORDER_OTHER_DETAILS	
    public String updateOrderWithTransactionId_ReturnUpdatedRec(@Context HttpServletRequest request, @PathParam("PostData") String postData){
		ArrayList<Order> 	orderList 		= null;
		String 				orders 	  		= null;
		String 		respond 				= null;	
	    JSONObject 	jsonObj;
	    String		userId					= null;
	    String		brainTreeTransactionId 	= null;
	    BigDecimal 	orderPaymentAmt 		= null;
	    String 		orderStatus 			= null;
	    String 		orderComments 			= null;
    
		try {
			jsonObj 				= new JSONObject(postData);
			userId					= jsonObj.getString("userId");
			brainTreeTransactionId 	= jsonObj.getString("brainTreeTransactionId");
			orderPaymentAmt 		= new BigDecimal(jsonObj.getString("paymentAmount"), MathContext.DECIMAL64);
			orderStatus 			= jsonObj.getString("orderStatus");
			orderComments 			= jsonObj.getString("orderComments");
			//MIEN NOTE 2/6/2021: The orderActualDeliveredDt is transfered from client, which must be stored in the memory for a while (from the time the client is installed)
			//Therefore, this value is not exact "RIGHT NOW" timestamp. NEED TO FIX.
			//MIEN NOTE 2/7/2021: FIXED, instead of carrying the current timestamp in the variable to the service, update it directly from the server side
			
		} catch (JSONException e1) {
			e1.printStackTrace();
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured when processing input data");
			return respond;
		}		
		
		try{
			//MIEN NOTE 3/1/2021: The order object returned here contains only OrderCk and ActualDeliveredDt
			orderList = updateOrderWithTractionId_ReturnUpdatedRec(brainTreeTransactionId, orderPaymentAmt, orderStatus, orderComments);
			
			if(!orderList.isEmpty()){
				Gson gson 	= new Gson();
				orders 		= gson.toJson(orderList);
				respond 	= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, orders);
			}
			else {
				respond 	= Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!");
			}
			
		} catch (Exception ex){
			ex.printStackTrace();
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													userId, String.valueOf(!orderList.isEmpty()?orderList.get(0):""), String.valueOf(orders!=null?orders:""), brainTreeTransactionId);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();
		return respond;
	}
	//MIEN NOTE 10/16/2021: This method is used in UpdateOrderAsync_Status_NOTINUSE
	@POST
	@Path("/cancelorder/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/order/createorderwithdetails?customerCk=21&orderPlacedDt=2018-06-20&orderPlacedAddress=ORDER_ADDRESS&orderTotalAmt=100&orderStatus=ORDER_STATUS&orderPaidDt=2099-12-31&orderDeliveredDt=2099-12-31&orderComments=ORDER_COMMENTS&modifyOrderUser=c10@mail.com&selectedProducts={"productCk":8}&selectedProducts={"productCk":9}&paymentMethod=VISA&cardCk=23&paymentAmout=0&otherDetails=ORDER_OTHER_DETAILS	
    public String cancelOrder(@Context HttpServletRequest request, @PathParam("PostData") String postData){
		String 		response 	= null;
		JSONObject 	jsonObj 	= null;
	    
	    String 		orderId 	= null;
	    String 		customerId 	= null;
	    String 		orderStatus = null;
	    String 		orderComments = null;
		postData 	= postData.replace("{{", "{");
		postData 	= postData.replace("}}", "}");
		try{
			jsonObj 	= new JSONObject(postData);
			customerId 	= jsonObj.getString("customer_id");
			orderId 	= jsonObj.getString("order_id");
			orderStatus = jsonObj.getString("order_status");
			orderComments = jsonObj.getString("order_comments");
		} catch (JSONException e1) {
			e1.printStackTrace();
		}
		
		int returnCode = 0;	
		returnCode = updateOrderStatus(customerId, orderId, orderStatus, orderComments);
		if (returnCode >= 0) {
			response = Utilities.constructJSON("cancelOrder", true, returnCode);
		}
		else if (returnCode == -10) {
			response = Utilities.constructJSON("cancelOrder", false, "Error occured, please contact Administration!");
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													request.getRemoteUser(), customerId, orderId, null);
		logger.info(response);
		FMSThreadContextConfigutation.clearLogParams();
		return response;
	}
		
	private static int createOrderInputs (int 	productCk, 
											int 		productQuantity, 
											BigDecimal 	productPrice, 
											String 		orderDetailComments){
		int result = -10;
		try{
			//Note: OrderDetailInput is a user-defined table type, the SCOPE_IDENTITY() doesn't work, so the insertedRec = 0 meaning insert successfully
			int insertedRec = OrderCRUD.createOrderInputs(productCk, productQuantity, productPrice, orderDetailComments);
			if (insertedRec >= 0){
			result = insertedRec;
			}
		}catch (Exception e){
			result = -10;
		}
		return result;
	}
	public static int createOrderWithDetails(
							String 		userId,
							int 		customerCk,
							Timestamp 	orderPlacedDt,
							String 		orderPlacedAddress,
							BigDecimal 	orderTotalAmt,
							String 		orderStatus,
							Timestamp	orderPaidDt,
							Timestamp	orderDeliveredDt,
							String 		orderComments,
							String 		modifyOrderUser,
							ArrayList<Product> selectedProducts,
							JSONObject 	cardInfo,
							String 		paymentMethod,
							BigDecimal 	paymentAmount,
							String 		otherDetails,
							String		brainTreeTransactionId,
							Timestamp	brainTreeTransactionCreatedDt,
							Boolean		brainTreeIsRefunded){
		int result = -10;
		String cardType = null;
		String cardNumber = null;
		String cardExpiredMonth = null;
		String cardExpiredYear = null;
		String cardCvv = null;
		String cardCountry = null;
		String cardZipCode = null;
		String cardUniqueIdentifier = null;
		
		try {
			cardType 			= cardInfo.getString("card_type");
			cardNumber 			= cardInfo.getString("card_masked_number");
			cardExpiredMonth 	= cardInfo.getString("card_expiration_month");
			cardExpiredYear 	= cardInfo.getString("card_expiration_year");
			cardCvv 			= "";
			cardCountry 		= cardInfo.getString("card_country_issurance");
			cardZipCode 		= "";
			cardUniqueIdentifier = cardInfo.getString("card_unique_identifier");
		} catch (JSONException e) {
			e.printStackTrace();
		}
		
		try {
			int insertedRec = OrderCRUD.createOrderWithDetails(userId, customerCk, orderPlacedDt, orderPlacedAddress, orderTotalAmt,
													orderStatus, orderPaidDt, orderDeliveredDt, orderComments, modifyOrderUser,
													selectedProducts, 
													cardType, cardNumber, cardExpiredMonth, cardExpiredYear, cardCvv, cardCountry, cardZipCode, cardUniqueIdentifier,
													paymentMethod, paymentAmount, otherDetails, brainTreeTransactionId, brainTreeTransactionCreatedDt, brainTreeIsRefunded);
			// When insertion is successful, system will return the number of inserted records. Else, system will return a sql error code
			if (insertedRec > 0 ){
				result = insertedRec;
			} else if (insertedRec == - 2627){
				result = -1;
			} else if (insertedRec == - 8152) {
				result = -2;
			} else if (insertedRec == - 547){
				result = -3;
			}
		}catch (SQLException sqle){
			//Primary key violation
			if (sqle.getErrorCode() == 2627) {
				result = -1;
			} 
			//Data length violation
			else if (sqle.getErrorCode() == 8152) {
				result = -2;
			} 
			//Foreign key constraint violation
			else if (sqle.getErrorCode() == 547){				
				result = -3;
			}
		}
		return result;
	}
	
	public ArrayList<Order> readComingOrdersList(String userID) throws SQLException, Exception{
		ArrayList<Order> list = new ArrayList<Order>();
		if (Utilities.isNotNull(userID)){
			try{
				list = OrderCRUD.readComingOrders(userID);
				if (!list.equals(null)){
					return list;
				}
				else list = null;
			}catch (SQLException sqle){
				list = null;
				throw sqle;
			}catch (Exception e){
				list = null;
				throw e;
			}
		}
		return list;
	}
	
	private ArrayList<Order> readPastOrdersList(String userID) throws SQLException, Exception{
		ArrayList<Order> list = new ArrayList<Order>();
		if (Utilities.isNotNull(userID)){
			try{
				list = OrderCRUD.readPastOrders(userID);
			}catch (SQLException sqle){
				list = null;
				throw sqle;
			}catch (Exception e){
				list = null;
				throw e;
			}
		}
		return list;
	}
	
	private static ArrayList<OrderDetails> readOrderDetails(int orderCk) throws SQLException, Exception{
		ArrayList<OrderDetails> list = new ArrayList<OrderDetails>();
		if (orderCk >= 0){
			try{
				list = OrderCRUD.readOrderDetails(orderCk);
			}catch (SQLException sqle){
				list = null;
				throw sqle;
			}catch (Exception e){
				list = null;
				throw e;
			}
		}
		return list;
	}
	
	private static int updateOrderWithTractionId(String 	brainTreeTransactionId, 
												BigDecimal 	orderPaymentAmt, 
												String 		orderStatus,
												String		orderComments){
		
		int result = -10;
		try {
				int updatedRec = OrderCRUD.updateOrderWithTractionId(brainTreeTransactionId, 
																	orderPaymentAmt, 
																	orderStatus, 
																	null, //ActualDeliveredDt is null
																	orderComments);
				if (updatedRec>=0 ){
					result = updatedRec;
				}
		}catch (SQLException sqle) {
			sqle.printStackTrace();
		}catch (Exception e){
			e.printStackTrace();
		}
		return result;
	}
	private static ArrayList<Order> updateOrderWithTractionId_ReturnUpdatedRec(String 		brainTreeTransactionId, 
																				BigDecimal 	orderPaymentAmt, 
																				String 		orderStatus,
																				String		orderComments){
		ArrayList<Order> list = new ArrayList<Order>();
		try{
			list = OrderCRUD.updateOrderWithTractionId_ReturnUpdatedRec(brainTreeTransactionId, orderPaymentAmt, orderStatus, orderComments);
		} catch (Exception sqle){
			list = null;
			sqle.printStackTrace();
		}
		
		return list;
	}
	private static int updateOrderStatus(String customerId, String orderId, String orderStatus, String orderComments){
		int result = -10;
		int updatedRec;
		try {
			updatedRec = OrderCRUD.updateOrderStatus(customerId, orderId, orderStatus, orderComments);
			if(updatedRec >= 0){
				result = updatedRec;
			}
		} catch (SQLException sqle) {
			//Primary key violation
			if (sqle.getErrorCode() == 2627) {
				result = -1;
			} 
			//Data length violation
			else if (sqle.getErrorCode() == 8152) {
				result = -2;
			} 
			//Foreign key constraint violation
			else if (sqle.getErrorCode() == 547){
				result = -3;
			}
		} catch (Exception e) {
			result = -10;
		}
		
		return result;
	}
}
