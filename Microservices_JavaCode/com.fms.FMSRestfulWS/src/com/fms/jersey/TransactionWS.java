package com.fms.jersey;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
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
import com.fms.crud.TransactionCRUD;
import com.fms.crud.UserCRUD;
import com.fms.dto.Order;
import com.fms.dto.OrderDetails;
import com.fms.dto.Payment;
import com.fms.dto.Product;
import com.fms.dto.Transaction;
import com.fms.dto.TransactionSplit;
import com.fms.utility.FMSThreadContextConfigutation;
import com.fms.utility.Utilities;
import com.google.gson.Gson;

@Path("/transaction")
public class TransactionWS {
	private static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(TransactionWS.class);
	@POST
	@Path("/createtransaction/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/transaction/newTransaction?userCk=607&customerCk=2019-07-19
    public String newTransaction(@Context HttpServletRequest request, @PathParam("PostData") String postData){   								
		String 		respond 	= null;	
	    JSONObject 	jsonObj;
	    int 		returnCode 			= 0;
	    String		userId				= null;
	    int			orderCk 			= 0;
	    int 		userCk 				= 0;
		int 		customerCk 			= 0;
		int 		transactionTypeCk 	= 0;
		int 		accountCk 			= 0;
		String 		transactionDt 		= null;
		Timestamp	sqlTransactionDate 	= null;
		String 		transactionDes 		= null;
		String 		transactionData 	= null;
		Boolean 	transactionDeleted 	= null;
		String 		modifyTranUser 		= null;
		
		try {
			jsonObj 			= new JSONObject(postData);
			userId				= jsonObj.getString("userId");
			orderCk 			= jsonObj.getInt("orderCk");
			userCk 				= jsonObj.getInt("userCk");		
			customerCk 			= jsonObj.getInt("customerCk");
			transactionTypeCk 	= jsonObj.getInt("transactionTypeCk");
			accountCk 			= jsonObj.getInt("accountCk");
			transactionDt 		= jsonObj.getString("transactionDt");//transactionDt is NOT used
			transactionDes 		= jsonObj.getString("transactionDes");
			transactionData 	= jsonObj.getString("transactionData");
			transactionDeleted 	= jsonObj.getBoolean("transactionDeleted");

			sqlTransactionDate 	= new Timestamp(Utilities.CURRENT_JAVA_DT.getTime());
		} catch (JSONException e1) {
			e1.printStackTrace();
		}
		returnCode = createTransaction(orderCk,
									userCk, 
									customerCk,
									transactionTypeCk,
									accountCk,
									sqlTransactionDate,
									transactionDes,
									transactionData,
									transactionDeleted,
									modifyTranUser);
		System.out.println("Inside TransactionWS, newTransaction, returnCode: " + returnCode);
		if (returnCode > 0) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, returnCode);
		}else if (returnCode == -1) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You placed this transaction before.");
		}else if (returnCode == -2) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(),false, "You entered more than the allowed number of characters");
		}else if (returnCode == -3){
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Transaction refer to an account, or account type which doesn't exist, or there is an issue with customer's credentials, please contact Administrator!");
		}
		else if (returnCode == -10) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!");
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
												userId, String.valueOf(customerCk), String.valueOf(returnCode), null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();

		return respond;
	}
	
	@POST
	@Path("/createtransactionsplit/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public String newTransactionSplit(@Context HttpServletRequest request, @PathParam("PostData") String postData){
		String 		respond 				= null;	
		int 		returnCode 				= 0;
		JSONObject 	jsonObj					= null;
	    JSONArray 	jsonArrayTransactionSplits= null;
	    List<TransactionSplit> tranSplitsList= null;
	    String 		userId					= null;
		int			customerCk 				= 0;
	    /*
	    int			transactionSplitIndex	= 0;
	    int 		transactionCk 			= 0;
		int 		accountCk 				= 0;
		Date 		transactionSplitDt		= null;
		String 		transactionSplitName	= null;
		int 		transactionSplitQty		= 0;
		BigDecimal 	transactionSplitPrice	= null;
		BigDecimal 	transactionSplitNativeAmt=null;
		Boolean 	transactionSplitDeleted	= false;
		String 		modifyUser 				= null;
		*/
		try {
			jsonObj 					= new JSONObject(postData);
			userId						= jsonObj.getString("userId");
			customerCk 					= jsonObj.getInt("customerCk");
			jsonArrayTransactionSplits	= jsonObj.getJSONArray("transactionSplitList");
			String strJsonArrayTransactionSplits	= jsonArrayTransactionSplits.toString().replace("+"," ");
			tranSplitsList = TransactionSplit.fromJsonToJava(strJsonArrayTransactionSplits);
			
			Timestamp sqlTransactionSplitDt = new Timestamp(Utilities.CURRENT_JAVA_DT.getTime());
			System.out.println("Inside TransactionWS, newTransactionSplit, sqlTransactionSplitDt: " + sqlTransactionSplitDt);
			for (TransactionSplit tranSplit: tranSplitsList){
				returnCode = createTransactionSplit(tranSplit.getTransactionSplitIndex()//transactionSplitIndex		
												,tranSplit.getTransactionCk()//transactionCk				
												,tranSplit.getAccountCk()//accountCk					
												,sqlTransactionSplitDt//,transactionSplitDt			
												,tranSplit.getTransactionSplitName()//transactionSplitName		
												,tranSplit.getTransactionSplitQty()//transactionSplitQty		
												,tranSplit.getTransactionSplitPrice()//transactionSplitPrice		
												,tranSplit.getTransactionSplitNativeAmt()//transactionSplitNativeAmt	
												,tranSplit.getTransactionSplitDeleted()//transactionSplitDeleted	
												,tranSplit.getModifyUser());//modifyUser);
	
				System.out.println("Inside TransactionWS, newTransactionSplit, returnCode: " + returnCode);
				if (returnCode > 0) {
					respond = Utilities.constructJSON("newTransactionSplit", true, returnCode);
				} else if (returnCode == -1) {
					respond = Utilities.constructJSON("newTransactionSplit", false, "You placed this transaction split before.");
					return respond;
				} else if (returnCode == -2) {
					respond = Utilities.constructJSON("newTransactionSplit",false, "You entered more than the allowed number of characters");
					return respond;
				} else if (returnCode == -3){
					respond = Utilities.constructJSON("newTransactionSplit", false, "Transaction refer to an account, or account type which doesn't exist, or there is an issue with customer's credentials, please contact Administrator!");
					return respond;
				} else if (returnCode == -10) {
					respond = Utilities.constructJSON("newTransactionSplit", false, "Error occured, please contact Administration!");
					return respond;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
				userId, String.valueOf(customerCk), String.valueOf(returnCode), null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();
		return respond;
	}
	
	@GET
	@Path("/createtransactionsplit_OLD/")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/transaction/createtransactionsplit?transactionSplitIndex=3&transactionCk=1&accountCk=4&transactionSplitDt=2019-07-19&transactionSplitName=GeneralIncome&transactionSplitQty=1&transactionSplitPrice=-5&transactionSplitNativeAmt=-5&transactionSplitDeleted=false&modifyUser=Admin
    public String newTransactionSplit(@QueryParam("transactionSplitIndex") 	int transactionSplitIndex,
						    		@QueryParam("transactionCk")			int transactionCk,
						    		@QueryParam("accountCk")				int accountCk,
						    		@QueryParam("transactionSplitDt")		Date transactionSplitDt,
						    		@QueryParam("transactionSplitName")		String transactionSplitName,
						    		@QueryParam("transactionSplitQty")		int transactionSplitQty,
						    		@QueryParam("transactionSplitPrice")	BigDecimal transactionSplitPrice,
						    		@QueryParam("transactionSplitNativeAmt")BigDecimal transactionSplitNativeAmt,
						    		@QueryParam("transactionSplitDeleted")	Boolean transactionSplitDeleted,
						    		@QueryParam("modifyUser")				String modifyUser
						    		) throws SQLException{
		String respond = null;	
		int returnCode = 0;
		Timestamp sqlTransactionSplitDt = new Timestamp(Utilities.CURRENT_JAVA_DT.getTime());
		System.out.println("Inside TransactionWS, newTransactionSplit, sqlTransactionSplitDt: " + sqlTransactionSplitDt);
		returnCode = createTransactionSplit(transactionSplitIndex		
											,transactionCk				
											,accountCk					
											,sqlTransactionSplitDt//,transactionSplitDt			
											,transactionSplitName		
											,transactionSplitQty		
											,transactionSplitPrice		
											,transactionSplitNativeAmt	
											,transactionSplitDeleted	
											,modifyUser);

		System.out.println("Inside TransactionWS, newTransactionSplit, returnCode: " + returnCode);
		if (returnCode > 0) {
			respond = Utilities.constructJSON("newTransactionSplit", true, returnCode);
		}else if (returnCode == -1) {
			respond = Utilities.constructJSON("newTransactionSplit", false, "You placed this transaction split before.");
		}else if (returnCode == -2) {
			respond = Utilities.constructJSON("newTransactionSplit",false, "You entered more than the allowed number of characters");
		}else if (returnCode == -3){
			respond = Utilities.constructJSON("newTransactionSplit", false, "Transaction refer to an account, or account type which doesn't exist, or there is an issue with customer's credentials, please contact Administrator!");
		}
		else if (returnCode == -10) {
			respond = Utilities.constructJSON("newTransactionSplit", false, "Error occured, please contact Administration!");
		}
		
		return respond;
	}
	@POST
	@Path("/createrelation")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
    public String newRelation(){  								
		String 		respond = null;	
	    int 		returnCode = 0;
		try {
			returnCode = createRelation();
		} catch (Exception e) {
			e.printStackTrace();
		}
		if (returnCode >= 0) {
			respond = Utilities.constructJSON("newRelation", true, returnCode);
		} else if (returnCode == -10) {
			respond = Utilities.constructJSON("newRelation", false, "Error occured, please contact Administration!");
		}
		return respond;
	}
	@POST
	@Path("/createtransactionrelation/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/transaction/newTransaction?userCk=607&customerCk=2019-07-19
    public String newTransactionRelation(@PathParam("PostData") String postData){ 								
		String 		respond = null;	
	    JSONObject 	jsonObj;
	    int 		returnCode = 0;    
	    int			relationCk = 0;
		int 		transactionCk = 0;
		try {
			jsonObj 			= new JSONObject(postData);
			relationCk 			= jsonObj.getInt("relationCk");
			transactionCk 		= jsonObj.getInt("transactionCk");		
		
			returnCode = createTransactionRelation(relationCk, transactionCk);
		
			if (returnCode >= 0) {
				respond = Utilities.constructJSON("newTransactionRelation", true, returnCode);
			}else if (returnCode == -10) 
				respond = Utilities.constructJSON("newTransactionRelation", false, "No transaction relation created, please contact Administrator!");
			
		}catch (Exception e){
			respond = Utilities.constructJSON("newTransactionRelation", false, "Error occured, please contact Administration!");
		}
		
		return respond;
	}
	@GET
	@Path("/gettransactions")
	@Produces(MediaType.APPLICATION_JSON)
    public String getTransactions(@QueryParam("orderck")			int	orderCk,
						    		@QueryParam("customerck")		int	customerCk,
						    		@QueryParam("userck")			int	userCk,
						    		@QueryParam("transactiontype") 	int transactionType) {
		String transactions = null;
		try{
			ArrayList<Transaction> transactionList = readTransactions_ByTransactionType(orderCk, customerCk, /*userCk,*/ transactionType);
			if(!transactionList.isEmpty()){
				Gson gson 		= new Gson();
				transactions 	= gson.toJson(transactionList);
				transactions 	= Utilities.constructJSON("transaction", true, transactions);
			}
			else
				transactions = Utilities.constructJSON("transaction", false, "No transactions for the input order.");
		} catch (Exception ex){
			transactions = Utilities.constructJSON("transaction", false, "Loading transactions error, please contact Administrator.");
		}
		return transactions;
	}
	@GET
	@Path("/gettransactionsplits")
	@Produces(MediaType.APPLICATION_JSON)
    public String getTransactionSplits(@QueryParam("transactionck")		int	transactionCk) {
		String transactionSplits = null;
		try{
			ArrayList<TransactionSplit> transactionSplitList = readTransactionSplits(transactionCk);
			if(transactionSplitList!=null){
				Gson gson 			= new Gson();
				transactionSplits 	= gson.toJson(transactionSplitList);
				transactionSplits 	= Utilities.constructJSON("transactionsplit", true, transactionSplits);
			}
			else
				transactionSplits 	= Utilities.constructJSON("transactionsplit", false, "No transaction splits for the input transaction.");
		} catch (Exception ex){
			transactionSplits = Utilities.constructJSON("transactionsplit", false, "Loading transactions error, please contact Administrator.");
		}
		return transactionSplits;
	}
	@GET
	@Path("/gettransactionrelation")
	@Produces(MediaType.APPLICATION_JSON)
    public String getTransactionRelation(@QueryParam("transactionck")		int	transactionCk) {
		String relation = null;
		int relationCk = readTransactionRelation(transactionCk);
		if (relationCk>=0){
			relation 	= Utilities.constructJSON("gettransactionrelation", true, relationCk);
		} else{
			relation 	= Utilities.constructJSON("gettransactionrelation", false, "No relation for the input transaction.");
		}
		return relation;
	}
	
	@POST
	@Path("/gettransactionsplits_artistpayout/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)	
    public String getTranSplits_ArtistPayout(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
	    JSONObject 		jsonObj;
	    String			userId				= null;
	    JSONArray 		jsonArrDateRange 	= null;
	    JSONArray 		jsonArrPaymentStatus= null;
	    ArrayList<String>	dateRangeList	= null;
	    ArrayList<String>	paymentStatusList= null;
	    ArrayList<TransactionSplit> tranSplitsList = new ArrayList<>();	
		String			tranSplits			= null;		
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
				javaDtFrom 	= Utilities.JAVA_SDF_WITHOUT_TIME.parse(dateFrom);
			} else 
				javaDtFrom 	= Utilities.toUnknownFuture();
			Timestamp tsDateFrom	= new Timestamp(javaDtFrom.getTime());
			
			java.util.Date javaDtTo;
			if(dateTo!=null){
				javaDtTo 	= Utilities.JAVA_SDF_WITHOUT_TIME.parse(dateTo);
			} else 
				javaDtTo 	= Utilities.toUnknownFuture();
			Timestamp tsDateTo 		= new Timestamp(javaDtTo.getTime());
		    
			tranSplitsList = readTransactionSplits_ArtistPayout(userId, tsDateFrom, tsDateTo, paymentStatusList);
			
			Gson gson 	= new Gson();
			tranSplits 	= gson.toJson(tranSplitsList);
		} catch (Exception ex){
			ex.printStackTrace();
		}
		return tranSplits;
	}
	
	private static int createTransaction(int		orderCk,
										int 		userCk, 
										int 		customerCk,
										int 		transactionTypeCk,
										int 		accountCk,
										Timestamp	transactionDt,
										String 		transactionDes,
										String 		transactionData,
										Boolean		transactionDeleted,
										String		modifyTranUser){
		int result = -10;
		try {
			int insertedRec = TransactionCRUD.createTransaction(orderCk,
																userCk, 
																customerCk,
																transactionTypeCk,
																accountCk,
																transactionDt,
																transactionDes,
																transactionData,
																transactionDeleted,
																modifyTranUser);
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
		} catch (SQLException sqle){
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

	private static int createTransactionSplit(int 		transactionSplitIndex	
											,int 		transactionCk				
											,int 		accountCk					
											,Timestamp 	transactionSplitDt			
											,String 	transactionSplitName		
											,int 		transactionSplitQty		
											,BigDecimal transactionSplitPrice		
											,BigDecimal transactionSplitNativeAmt	
											,Boolean 	transactionSplitDeleted	
											,String 	modifyUser) throws SQLException{
		int result = -10;
		int insertedRec = TransactionCRUD.createTransactionSplit(transactionSplitIndex		
																		,transactionCk				
																		,accountCk					
																		,transactionSplitDt			
																		,transactionSplitName		
																		,transactionSplitQty		
																		,transactionSplitPrice		
																		,transactionSplitNativeAmt	
																		,transactionSplitDeleted	
																		,modifyUser);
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
		return result;
	}
	private static int createRelation() throws Exception{
		int result = -10;
		int insertedRec = TransactionCRUD.createRelation();
		if (insertedRec >= 0){
			result = insertedRec;
		}
		return result;
	}
	private static int createTransactionRelation(int relationCk, int transactionCk) throws SQLException{
		int result = -10;
		int insertedRec = TransactionCRUD.createTransactionRelation(relationCk, transactionCk);
		if (insertedRec >= 0){
			result = insertedRec;
		}
		return result;
	}
	private static ArrayList<Transaction> readTransactions_ByTransactionType(int orderCk, int customerCk, /*int userCk,*/ int transactionType){
		ArrayList<Transaction> list = new ArrayList<Transaction>();
		try{
			list = TransactionCRUD.readTransactions_ByTransactionType(orderCk, customerCk, /*userCk,*/ transactionType);
			if (!list.equals(null)){
				return list;
			}
			else list = null;
		}catch (SQLException sqle){
			list = null;
			sqle.printStackTrace();
		} catch (Exception e) {
			list = null;
			e.printStackTrace();
		}
		return list;
	}
	private static ArrayList<TransactionSplit> readTransactionSplits(int transactionCk){
		ArrayList<TransactionSplit> list = new ArrayList<TransactionSplit>();
		try{
			list = TransactionCRUD.readTransactionSplits(transactionCk);
		}catch (SQLException sqle){
			list = null;
			sqle.printStackTrace();
		} catch (Exception e) {
			list = null;
			e.printStackTrace();
		}
		return list;
	}
	private static int readTransactionRelation(int transactionCk){
		int relationCk = 0;
		try {
			relationCk = TransactionCRUD.readTransactionRelation(transactionCk);
		} catch (SQLException e) {
			
			e.printStackTrace();
		} catch (Exception e) {
			
			e.printStackTrace();
		}
		return relationCk;
	}
	private static ArrayList<TransactionSplit> readTransactionSplits_ArtistPayout(String userId, Timestamp dateFrom, Timestamp dateTo, ArrayList<String> paymentStatus){	
		ArrayList<TransactionSplit> tranSplitsList = new ArrayList<TransactionSplit>();
		try {
			tranSplitsList = TransactionCRUD.readTransactionSplits_ArtistPayout(userId, dateFrom, dateTo, paymentStatus);			
				
		} catch (Exception e) {
			tranSplitsList = null;
			e.printStackTrace();
		} 
		return tranSplitsList;
	}
}
