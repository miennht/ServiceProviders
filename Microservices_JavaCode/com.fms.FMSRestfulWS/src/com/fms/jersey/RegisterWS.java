package com.fms.jersey;
/*
 * Modified: 11/26/2023: Changed method modifyCustomerAddress from PUT to POST
 */
import java.math.BigDecimal;
import java.math.MathContext;
import java.sql.SQLException;
import java.util.ArrayList;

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
import org.json.JSONException;
import org.json.JSONObject;

import com.fms.crud.CustomerCRUD;
import com.fms.crud.UserCRUD;
import com.fms.dto.Customer;
import com.fms.dto.User;
import com.fms.utility.FMSThreadContextConfigutation;
import com.fms.utility.Utilities;
import com.google.gson.Gson;

@Path("/customer")
public class RegisterWS {
	private static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(LoginWS.class);
	
	@GET
	@Path("/doregister")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/customer/doregister?username=mien&password=mien&phone=714234887&category=C&description=User Description
	public String doRegister(@Context HttpServletRequest request, @QueryParam("username") String uname, @QueryParam("password") String pwd, @QueryParam("phone") String phone, @QueryParam("category") String cat, @QueryParam("description") String desc){
		String respond = null;
		int returnCode = insertUser(uname, pwd, phone, cat, desc);
		if (returnCode > 0) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, returnCode);
		}else if (returnCode == -1) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You are already registered", returnCode);
		}else if (returnCode == -2) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You entered more than the allowed number of characters", returnCode);
		}else if (returnCode == -4) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!", returnCode);
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();
		return respond;
	}
	//Mien Note 11/17/2023: Change to POST method
	@POST
	@Path("/doregister/customerdetails/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	public String registerCustomer(@Context HttpServletRequest request, @PathParam("PostData") String postData) {
		String respond = null;
		JSONObject 	jsonObject;
		String 		uname = null;
        String 		lastName = null;
        String 		firstName = null;
        String 		title = null; 
        String 		sex = null;
        int 		photoId = 0;
        String 		birthDate = null;
        String 		email = null; 
        String 		mobile = null; 
        String 		address1 = null; 
        String 		address2 = null; 
        String 		city = null; 
        String 		state = null;
        String 		zip = null;
        String 		county = null;
        String 		country = null;
        BigDecimal 	lat = null;
        BigDecimal 	lng = null;
        String 		modifyUser = null;
		System.out.println("Inside RegisterWS, registerCustomer, postData: " + postData);

		try{
			jsonObject 	= new JSONObject(postData);
			uname =     jsonObject.getString("username").replace("+"," ");
			lastName =  jsonObject.getString("lastname").replace("+"," ");
			firstName = jsonObject.getString("firstname").replace("+"," ");
			title =     jsonObject.getString("title").replace("+"," ");
			sex =       jsonObject.getString("sex").replace("+"," ");
			birthDate = jsonObject.getString("birthdate").replace("+"," ");
			email =     jsonObject.getString("email").replace("+"," ");
			mobile =    jsonObject.getString("mobile").replace("+"," ");
			address1 =  jsonObject.getString("address1").replace("+"," "); 
			address2 =  jsonObject.getString("address2").replace("+"," "); 
			city =      jsonObject.getString("city").replace("+"," ");
			state =     jsonObject.getString("state").replace("+"," ");
			zip =       jsonObject.getString("zip").replace("+"," ");
			county =    jsonObject.getString("county").replace("+"," ");
			country =   jsonObject.getString("country").replace("+"," ");
			modifyUser= jsonObject.getString("modifyuser").replace("+"," ");
			photoId =   jsonObject.getInt("photoid");
			
		} catch (JSONException e1) {
			e1.printStackTrace();
		}
		int returnCode = insertCustomer(uname, firstName, lastName, title, sex, photoId, birthDate, email, mobile, address1, address2, city, state, zip, county, country, lat, lng, modifyUser);
		if (returnCode > 0) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, returnCode);
		}else if (returnCode == -1) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You are already registered");
		}else if (returnCode == -2) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You entered more than the allowed number of characters");
		}else if (returnCode == -3) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "UserID doesn't exist, please contact Administrator!");
		}else if (returnCode == -5){
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "UserID doesn't exist, please contact Administrator!");
		}
		else if (returnCode == -4) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!");
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
				uname, uname, null, null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();
		return respond;
	}
	//Mien Note 11172023: Change to POST method
	@GET
	@Path("/doregister/customerdetails")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/customer/doregister/customerdetails?username=mien&firstname=mien&lastname=nguyen&title=Ms&sex=F&photoid=25&birthdate=12/31/2016&email=mien@gmail.com&mobile=7142348887&address1=3300%20S%20Tamarac%20Dr&address2=M104&city=Denver&state=CO&zip=80231&county=Denver&country=USA&lat=39.6678689&lng=-104.7927772&modifyuser=DBA
	public String registerCustomer(@Context HttpServletRequest request,
								   @QueryParam("username") 	String uname,
								   @QueryParam("firstname") String firstName,
								   @QueryParam("lastname") 	String lastName,
								   @QueryParam("title") 	String title, 
								   @QueryParam("sex") 		String sex,
								   @QueryParam("photoid")	int photoId,
								   @QueryParam("birthdate") String birthDate,
								   @QueryParam("email") 	String email, 
								   @QueryParam("mobile") 	String mobile, 
								   @QueryParam("address1") 	String address1, 
								   @QueryParam("address2") 	String address2, 
								   @QueryParam("city") 		String city, 
								   @QueryParam("state") 	String state,
								   @QueryParam("zip")		String zip,
								   @QueryParam("county")	String county,
								   @QueryParam("country") 	String country,
								   @QueryParam("lat") 		BigDecimal lat,
								   @QueryParam("lng") 		BigDecimal lng,
								   @QueryParam("modifyuser")String modifyUser){
		String respond = null;
		int returnCode = insertCustomer(uname, firstName, lastName, title, sex, photoId, birthDate, email, mobile, address1, address2, city, state, zip, county, country, lat, lng, modifyUser);
		if (returnCode > 0) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, returnCode);
		}else if (returnCode == -1) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You are already registered");
		}else if (returnCode == -2) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You entered more than the allowed number of characters");
		}else if (returnCode == -3) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "UserID doesn't exist, please contact Administrator!");
		}else if (returnCode == -5){
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "UserID doesn't exist, please contact Administrator!");
		}
		else if (returnCode == -4) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!");
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();
		return respond;
	}
	
	@GET
	@Path("/doregister/getcustomer")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/customer/doregister/getcustomer?username=therapist8@mail.com
	public String getCustomer(@QueryParam("username") 	String uname){
		String customer = null;
		try{
			Customer tmpCust = readCustInfo(uname);
			Gson gson = new Gson();
			customer = gson.toJson(tmpCust);
		} catch (Exception ex){
			System.out.println("System Error: " + ex);
		}
		return customer;
	}
	@POST
	@Path("/doregister/getcustomer/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	public String getCustomer(@Context HttpServletRequest request, @PathParam("PostData") String postData){
		String 		customer= null;
		JSONObject 	jsonObject;
		String 		uname	= null;
        System.out.println("Inside RegisterWS, getCustomer, postData: " + postData);
		try{
			jsonObject	= new JSONObject(postData);
			uname 		=     jsonObject.getString("username").replace("+"," ");
			Customer tmpCust = readCustInfo(uname);
			Gson gson 	= new Gson();
			customer 	= gson.toJson(tmpCust);
			
		} catch (JSONException e1) {
			e1.printStackTrace();
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(customer);
		FMSThreadContextConfigutation.clearLogParams();
		return customer;
	}
	@GET
	@Path("/doregister/getcustomerbyck")
	@Produces(MediaType.APPLICATION_JSON)
	public String getCustomerByCk(@QueryParam("custck") 	int custCk){
		String customer = null;
		try{
			Customer tmpCust = readCustInfo(custCk);
			Gson gson = new Gson();
			customer = gson.toJson(tmpCust);
		} catch (Exception ex){
			System.out.println("System Error: " + ex);
		}
		System.out.println("getCustomerByCk: " + customer);
		return customer;
	}
	@POST
	@Path("/doregister/getcustomerbyck/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	public String getCustomerByCk(@Context HttpServletRequest request, @PathParam("PostData") String postData){
		String 		customer= null;
		JSONObject 	jsonObject;
		int 		custCk	= -1;
		String		uname	= null;
        System.out.println("Inside RegisterWS, getCustomer, postData: " + postData);
		try{
			jsonObject	= new JSONObject(postData);
			custCk 		=     jsonObject.getInt("custck");
			Customer tmpCust = readCustInfo(custCk);	
			Gson gson 	= new Gson();
			customer 	= gson.toJson(tmpCust);
			uname		= tmpCust.getUserId();		
		} catch (JSONException e1) {
			e1.printStackTrace();
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(customer);
		FMSThreadContextConfigutation.clearLogParams();
		return customer;
	}
	@POST
	@Path("/doregister/updatecustomer/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	public String modifyCustomer(@Context HttpServletRequest request, @PathParam("PostData") String postData){

		JSONObject 	jsonObject;
		String 		uname = null;
        String 		lastName = null;
        String 		firstName = null;
        String 		title = null; 
        String 		sex = null;
        int 		photoId = 0;
        String 		birthDate = null;
        String 		email = null; 
        String 		mobile = null; 
        String 		address1 = null; 
        String 		address2 = null; 
        String 		city = null; 
        String 		state = null;
        String 		zip = null;
        String 		county = null;
        String 		country = null;
        BigDecimal 	lat = null;
        BigDecimal 	lng = null;
        String 		modifyUser = null;
		System.out.println("Inside RegisterWS, modifyCustomer, postData: " + postData);

		try{
			jsonObject 	= new JSONObject(postData);
			uname =     jsonObject.getString("username").replace("+"," ");
			lastName =  jsonObject.getString("lastname").replace("+"," ");
			firstName = jsonObject.getString("firstname").replace("+"," ");
			title =     jsonObject.getString("title").replace("+"," ");
			sex =       jsonObject.getString("sex").replace("+"," ");	
			birthDate = jsonObject.getString("birthdate").replace("+"," ");
			email =     jsonObject.getString("email").replace("+"," ");
			mobile =    jsonObject.getString("mobile");
			address1 =  jsonObject.getString("address1").replace("+"," "); 
			address2 =  jsonObject.getString("address2").replace("+"," "); 
			city =      jsonObject.getString("city").replace("+"," ");
			state =     jsonObject.getString("state").replace("+"," ");
			zip =       jsonObject.getString("zip").replace("+"," ");
			county =    jsonObject.getString("county").replace("+"," ");
			country =   jsonObject.getString("country").replace("+"," ");
			if (!jsonObject.isNull("latitude")){
				lat = new BigDecimal(jsonObject.getDouble("latitude"), MathContext.DECIMAL64);
			}
			if (!jsonObject.isNull("longitude")){
				lng = new BigDecimal(jsonObject.getDouble("longitude"), MathContext.DECIMAL64);
			}
			modifyUser =jsonObject.getString("modifyuser").replace("+"," ");
			photoId =   jsonObject.getInt("photoid");

		} catch (JSONException e1) {
			e1.printStackTrace();
		}
		
		String updatedCustomerCk = null;
		try{
			ArrayList<Integer> customerCkList = updateCustomer(uname, lastName, firstName, title, sex, photoId, birthDate, email, mobile, address1, address2, city, state, zip, county, country, lat, lng, modifyUser);
			Gson gson = new Gson();
			updatedCustomerCk = gson.toJson(customerCkList);
		} catch (Exception ex){
			System.out.println("System Error: " + ex);
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(updatedCustomerCk);
		FMSThreadContextConfigutation.clearLogParams();
		return updatedCustomerCk;
	}
	@POST
	@Path("/doregister/customerdetails/modifycustomeraddress/{PostData}")
	@Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
	public String modifyCustomerAddress(@Context HttpServletRequest request, @PathParam("PostData") String postData){
		String updatedAddressCks = null;
		JSONObject 	jsonObject;
		String 		uname = null;
        String 		address1 = null; 
        String 		address2 = null; 
        String 		city = null; 
        String 		state = null;
        String 		zip = null;
        String 		county = null;
        String 		country = null;
        BigDecimal 	lat = null;
        BigDecimal 	lng = null;
        String 		modifyUser = null;
		System.out.println("Inside RegisterWS, modifyCustomerAddress, postData: " + postData);

		try{
			jsonObject 	= new JSONObject(postData);
			uname =     jsonObject.getString("username").replace("+"," ");;
			address1 =  jsonObject.getString("address1").replace("+"," "); 
			address2 =  jsonObject.getString("address2").replace("+"," "); 
			city =      jsonObject.getString("city").replace("+"," ");
			state =     jsonObject.getString("state").replace("+"," ");
			zip =       jsonObject.getString("zip").replace("+"," ");
			county =    jsonObject.getString("county").replace("+"," ");
			country =   jsonObject.getString("country").replace("+"," ");
			if (!jsonObject.isNull("lattitude")){
				lat = new BigDecimal(jsonObject.getDouble("lattitude"), MathContext.DECIMAL64);
			}
			if (!jsonObject.isNull("longitude")){
				lng = new BigDecimal(jsonObject.getDouble("longitude"), MathContext.DECIMAL64);
			}
			modifyUser =jsonObject.getString("modifyuser").replace("+"," ");
		
			ArrayList<Integer> customerCkList = updateCustomerAddress(uname, address1, address2, city, state, zip, county, country, lat, lng, modifyUser);
			Gson gson = new Gson();
			updatedAddressCks = gson.toJson(customerCkList);
		} catch (Exception ex){
			System.out.println("System Error: " + ex);
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(updatedAddressCks);
		FMSThreadContextConfigutation.clearLogParams();
		return updatedAddressCks;
		
	}
	//Mien note: Added equivalent POST method above
	@GET
	@Path("/doregister/customerdetails/modifycustomeraddress")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/customer/doregister/customerdetails/modifycustomeraddress?username=therapist8@mail.com&address1=3300%20S%20Tamarac%20Dr&address2=M104&city=Denver&state=CO&zip=80231&county=Denver&country=USA&lattitude=39.5420036&longitude=-104.862701&modifyuser=DBA
	public String modifyCustomerAddress(@Context HttpServletRequest request,
									   @QueryParam("username") 		String uname,
									   @QueryParam("address1") 		String address1, 
									   @QueryParam("address2") 		String address2, 
									   @QueryParam("city") 			String city, 
									   @QueryParam("state") 		String state,
									   @QueryParam("zip")			String zip,
									   @QueryParam("county")		String county,
									   @QueryParam("country") 		String country,
									   @QueryParam("lattitude") 	BigDecimal lat,
									   @QueryParam("longitude") 	BigDecimal lng,
									   @QueryParam("modifyuser")	String modifyUser){
		String updatedAddressCks = null;
		try{
			ArrayList<Integer> customerCkList = updateCustomerAddress(uname, address1, address2, city, state, zip, county, country, lat, lng, modifyUser);
			Gson gson = new Gson();
			updatedAddressCks = gson.toJson(customerCkList);
		} catch (Exception ex){
			System.out.println("System Error: " + ex);
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(updatedAddressCks);
		FMSThreadContextConfigutation.clearLogParams();
		return updatedAddressCks;
	}
	
	@GET
	@Path("/doregister/registercard")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/customer/doregister/registercard?username=mien&cardtype=1&cardno=0897708&expdate=12/31/2020&cvv=987&country=USA&zip=80013&modifyuser=DBA
	public String registerCard	  (@Context HttpServletRequest request,
								   @QueryParam("username") 	String uname,
								   @QueryParam("cardtype")  String cardType,
								   @QueryParam("cardno") 	String cardNo,
								   @QueryParam("expdate") 	String expDt, 
								   @QueryParam("cvv") 		String cvv,
								   @QueryParam("country")   String country, 
								   @QueryParam("zip") 		String zip, 
								   @QueryParam("modifyuser")	String modifyUser){
		String respond = null;
		int returnCode = addCard(uname, cardType, cardNo, expDt, cvv, country, zip, modifyUser);
		if (returnCode > 0) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, returnCode);
		}else if (returnCode == -1) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You are already registered");
		}else if (returnCode == -2) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(),false, "You entered more than the allowed number of characters");
		}else if (returnCode == -3) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "UserID doesn't exist, please contact Administrator!");
		}else if (returnCode == -5){
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "UserID doesn't exist, please contact Administrator!");
		}
		else if (returnCode == -4) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!");
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();
		return respond;
	}
	@GET
	@Path("/doregister/registerartist")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/customer/doregister/registerartist?username=mien&artistcat=NAIL&artisttype=FREN&artistindividualind=I&artistdesc=FrenchStyle&artistpromid=987&atrxsourceid=12/15/2016&modifyuser=DBA
	public String registerArtist  (@Context HttpServletRequest request,
								   @QueryParam("username") 		String uname,
								   @QueryParam("artistcat") 	String artistCat,
								   @QueryParam("artisttype")  	String artistType,
								   @QueryParam("artistindividualind") 	String artistIndividualInd,
								   @QueryParam("artistdesc") 	String artistDesc, 
								   @QueryParam("artistpromid") 	String artistPromId, 
								   @QueryParam("atrxsourceid") 	String atrxSourceId,
								   @QueryParam("modifyuser")	String modifyUser){
		String respond = null;
		int returnCode = addArtist(uname, artistCat, artistType, artistIndividualInd, artistDesc, artistPromId, atrxSourceId, modifyUser);
		if (returnCode > 0) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true, returnCode);
		}else if (returnCode == -1) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You are already registered");
		}else if (returnCode == -2) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "You entered more than the allowed number of characters");
		}else if (returnCode == -3) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "UserID doesn't exist, please contact Administrator!");
		}else if (returnCode == -4){
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "UserID doesn't exist, please contact Administrator!");
		}
		else if (returnCode == -5) {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Error occured, please contact Administration!");
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();
		return respond;
	}
	
	private int insertUser(String uname, String pwd, String phone, String cat, String desc){
		int result = -4;
		if (Utilities.isNotNull(uname)&&Utilities.isNotNull(pwd)) {
			//Hash the password before storing it to the DB
			String hash = Utilities.hashToken(pwd);
			try{
				int insertedRec = UserCRUD.insertUser(uname, hash, phone, cat, desc);
				//int insertedRec = UserCRUD.insertUser(uname, pwd, phone, cat, desc);
				if(insertedRec > 0){
					result = insertedRec;
				}
			}catch (SQLException sqle){
				//Primary key violation
				if (sqle.getErrorCode() == 2627) {
					result =  -1;
				} 
				//Data length violation
				else if (sqle.getErrorCode() == 8152) {
					result = -2;
				}

			}catch (Exception e){
				result = -4;
			}
		}
		
		return result;
	}
	
	private boolean isCustomerDuplicate(String userId){
		boolean status = false;
		if(Utilities.isNotNull(userId)){
			try{
				status = CustomerCRUD.isCustomerDuplicate(userId);
			}catch(Exception e){
				status = false;
			}
		}else {
			status = false;
		}

		return status;
	}
	private int insertCustomer(String userID, 
								String firstName, 
								String lastName, 
								String title, 
								String sex,
								int photoId,
								String birthDate, 
								String email, 
								String mobile, 
								String address1, 
								String address2, 
								String city, 
								String state,
								String zip, 
								String county, 
								String country, 
								BigDecimal lat,
								BigDecimal lng,
								String modifyUser){
		int result = -4;
		if (Utilities.isNotNull(userID)){
			if(!isCustomerDuplicate(userID)){
				try {
					int insertedRec = CustomerCRUD.insertCustomer(userID, lastName, firstName, title, sex, photoId, birthDate, email, mobile, address1, address2, city, state, zip, county, country, modifyUser);
					if (insertedRec >= 0 ){
						result = insertedRec;
					}
				}catch (SQLException sqle) {
					//Primary key violation
					if (sqle.getErrorCode() == 2627) {
						result = -1;
					} 
					//Data length violation
					else if (sqle.getErrorCode() == 8152) {
						result = -2;
					} 
					//UserID doesn't exist
					else if (sqle.getErrorCode() == 217){
						result = -3;
					}//Foreign key constraint violation
					else if (sqle.getErrorCode() == 547){
						result = -5;
					}
				}catch (Exception e){
					result = -4;
				}
			} else {
				try {
					ArrayList<Integer> updatedRecs = CustomerCRUD.updateCustomer(userID, lastName, firstName, title, sex, photoId, birthDate, email, mobile, address1, address2, city, state, zip, county, country, lat, lng, modifyUser);
					if (updatedRecs.size() >= 0 ){
						result = updatedRecs.size();
					}
				}catch (SQLException sqle) {
					//Primary key violation
					if (sqle.getErrorCode() == 2627) {
						result = -1;
					} 
					//Data length violation
					else if (sqle.getErrorCode() == 8152) {
						result = -2;
					} 
					//UserID doesn't exist
					else if (sqle.getErrorCode() == 217){
						result = -3;
					}//Foreign key constraint violation
					else if (sqle.getErrorCode() == 547){
						result = -5;
					}
				}catch (Exception e){
					result = -4;
				}
			}
		}
		return result;
	}

	private Customer readCustInfo(String uname){
		Customer cust = new Customer();
		cust = null;
		if (uname!=null){
			try {
				cust = CustomerCRUD.readCustomer(uname);
			} catch (SQLException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}	
		return cust;
	}
	private Customer readCustInfo(int custCk){
		Customer cust = new Customer();
		try {
			cust = CustomerCRUD.readCustomer(custCk);
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return cust;
	}
	public ArrayList<Integer> updateCustomer(String userID, 
												String lastName, 
												String firstName, 
												String title, 
												String sex,
												int photoId,
												String birthDate, 
												String email, 
												String mobile, 
												String address1, 
												String address2, 
												String city, 
												String state,
												String zip, 
												String county, 
												String country, 
												BigDecimal lat,
												BigDecimal lng,
												String modifyUser) throws SQLException, Exception{
		
		ArrayList<Integer> updatedRecs = new ArrayList<Integer>();
		try {
			updatedRecs = CustomerCRUD.updateCustomer(userID, lastName, firstName, title, sex, photoId, birthDate, email, mobile, address1, address2, city, state, zip, county, country, lat, lng, modifyUser);	
		}catch (SQLException sqle) {
			updatedRecs = null;
			throw sqle;
		}catch (Exception e){
			updatedRecs = null;
			throw e;
		}
		return updatedRecs;
	}
	
	private ArrayList<Integer> updateCustomerAddress(String userID, 
									String address1, 
									String address2, 
									String city, 
									String state,
									String zip, 
									String county, 
									String country, 
									BigDecimal lat,
									BigDecimal lng,
									String modifyUser) throws SQLException, Exception{
		
		ArrayList<Integer> updatedRecs = new ArrayList<Integer>();
		try {
			updatedRecs = CustomerCRUD.updateCustAdd(userID, address1, address2, city, state, zip, county, country, lat, lng, modifyUser);
		}catch (SQLException sqle) {
			updatedRecs = null;
			throw sqle;
		}catch (Exception e){
			updatedRecs = null;
			throw e;
		}
			
		return updatedRecs;
	}

	private int addCard(String userID, String cardType, String cardNo, 
            			String expDate, String CVV, String country, 
            			String zip, String modifyUser){
		int result = -4;
		if (Utilities.isNotNull(userID)){
			try {
				int insertedRec = CustomerCRUD.addCard(userID, cardType, cardNo, expDate, CVV, country, zip, modifyUser);
				if (insertedRec>0 ){
					result = insertedRec;
				}
			}catch (SQLException sqle) {
				//Primary key violation
				if (sqle.getErrorCode() == 2627) {
					result = -1;
				} 
				//Data length violation
				else if (sqle.getErrorCode() == 8152) {
					result = -2;
				} 
				//UserID doesn't exist
				else if (sqle.getErrorCode() == 217){
					result = -3;
				}
				//Foreign key constraint violation
				else if (sqle.getErrorCode() == 547){
					result = -5;
				}
			}catch (Exception e){
				result = -4;
			}
		}
		return result;
		
	}
	private int addArtist(String userID, 
						String artistCat,
						String artistType,
						String artistIndividualInd,
						String artistDesc,
						String artistPromId,
						String atrxSourceId,
						String modifyUser){
		int result = -5;
		if (Utilities.isNotNull(userID)){
			try {
				int insertedRec = CustomerCRUD.addArtist(userID, artistCat, artistType, artistIndividualInd, artistDesc, artistPromId, atrxSourceId, modifyUser);
				if (insertedRec>0 ){
					result = insertedRec;
				}
			}catch (SQLException sqle) {
				//Primary key violation
				if (sqle.getErrorCode() == 2627) {
					result = -1;
				} 
				//Data length violation
				else if (sqle.getErrorCode() == 8152) {
					result = -2;
				} 
				//UserID doesn't exist
				else if (sqle.getErrorCode() == 217){
					result = -3;
				}
				//Foreign key constraint violation
				else if (sqle.getErrorCode() == 547){
					result = -4;
				}
			}catch (Exception e){
				result = -5;
			}
		}
		return result;
	}

}
