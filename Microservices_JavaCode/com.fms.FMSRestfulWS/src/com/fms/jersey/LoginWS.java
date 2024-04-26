package com.fms.jersey;

import java.sql.SQLException;
import java.util.ArrayList;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.apache.logging.log4j.LogManager;

import com.fms.crud.TokenCRUD;
import com.fms.crud.UserCRUD;
import com.fms.dto.Order;
import com.fms.dto.Token;
import com.fms.dto.User;
import com.fms.utility.FMSThreadContextConfigutation;
import com.fms.utility.Utilities;
import com.google.gson.Gson;

@Path("/login")
public class LoginWS {
	private static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(LoginWS.class);
	@GET
	@Path("/dologin")
	@Produces(MediaType.APPLICATION_JSON)	
	public String doLogin(@Context HttpServletRequest request, @QueryParam("username") String uname, @QueryParam("password") String pwd){
		String respond = "";

		if (checkCredential(uname, pwd)){
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), true);
		}else {
			respond = Utilities.constructJSON(Thread.currentThread().getStackTrace()[1].getMethodName(), false, "Incorrect username or password");
		} 
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();

		return respond;
	}
	
	@GET
	@Path("/getuser")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/login/getuser?username=A45@mail.com
	public String getUserInfo(@QueryParam("username") String uname){
		String user = null;
		try{
			User userTemp = getUser(uname);
			Gson gson = new Gson();
			user = gson.toJson(userTemp);
		} catch (Exception ex){
			System.out.println("System Error: " + ex);
		}
		return user;
	}
	@GET
	@Path("/updatepassword")
	@Produces(MediaType.APPLICATION_JSON)
	public String modifyPassword(@Context HttpServletRequest request, @QueryParam("username") 	String uname,
				   @QueryParam("password") 	String password,
				   @QueryParam("modifyuser")String modifyUser){
		String updatedUserCk = null;
		try{
			ArrayList<Integer> userCkList = updatePassword(uname, password, modifyUser);
			Gson gson = new Gson();
			updatedUserCk = gson.toJson(userCkList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(updatedUserCk);
		FMSThreadContextConfigutation.clearLogParams();
		return updatedUserCk;
	}
	@GET
	@Path("/updateuser")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/login/updateuser?username=A80&password=A80&phone=&catagory=C&desc=DESCRIPTION&modifyuser=DBA
	public String modifyUser(@Context HttpServletRequest request, @QueryParam("username") 	String uname,
				   @QueryParam("password") 	String password,
				   @QueryParam("phone") 	String phone,
				   @QueryParam("category") 	String category, 
				   @QueryParam("desc") 		String desc,
				   @QueryParam("modifyuser")String modifyUser){
		String updatedUserCk = null;
		try{
			ArrayList<Integer> userCkList = updateUser(uname, password, phone, category, desc, modifyUser);
			Gson gson = new Gson();
			updatedUserCk = gson.toJson(userCkList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													uname, uname, null, null);
		logger.info(updatedUserCk);
		FMSThreadContextConfigutation.clearLogParams();
		return updatedUserCk;
	}
	
	@GET
	@Path("/savetoken")
	@Produces(MediaType.APPLICATION_JSON)	
	//http://localhost:8080/com.fms.FMSRestfulWS/login/savehash?username=roseng0102@yahoo.com
	public String savehash(@QueryParam("userid") String userid){
		int hashCk = -1;
		String respond = "";
		//String token = Utility.TokenGenerator(userid);
		String token = Utilities.TokenGenerator_6digits();
		String hash = Utilities.hashToken(token); //Token hashing is unnecessary but I still implement it to be consistent with password hashing
		try {
			hashCk = insertToken(userid, hash, Utilities.NO_MINS_TOKEN_EXPIRED);
			if (hashCk > 0)
				respond = Utilities.constructJSON("savehash", true, token);//Mien Note 05/19/2020: Save the hash to the DB but keep the token for later use in GUI
			else
				respond = Utilities.constructJSON("savehash", false, "Error with saving token, please contact Administrator.");

		} catch (Exception e) {
			e.printStackTrace();
			respond = Utilities.constructJSON("savehash", false, "Error with saving token, please contact Administrator.");
		}
		return respond;
	}
	
	@GET
	@Path("/gettoken")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/login/gethash?userid=roseng0102@yahoo.com
	public String getTokenInfo(@QueryParam("userid") String userid){
		String token = null;
		try{
			Token tokenTmp = readToken(userid); //This returns the hash string of the token
			Gson gson = new Gson();
			token = gson.toJson(tokenTmp);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		return token;
	}
	@GET
	@Path("/deletetoken")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/login/deletehash?userid=roseng0102@yahoo.com
	public String deleteTokenForUser(@QueryParam("userid") String userid){
		String respond = null;
		try{
			int deletedRows = deleteToken(userid);
			if (deletedRows >=0)
				respond = Utilities.constructJSON("deletetoken", true, deletedRows);
		} catch (Exception ex){
			respond = Utilities.constructJSON("deletetoken", false, "System Error when deleting existing token for the user");
		}
		return respond;
	}
	
	@GET
	@Path("/istokenvalid")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/login/istokenvalid?userid=roseng0102@yahoo.com&token=roseng0102@yahoo.com:b8d9e097-c206-409c-975a-0f2e25e20f65
	public String checktoken(@QueryParam("userid") String userid,
							@QueryParam("token") String token){
		String respond = null;
		Token storedToken = null;
		if(Utilities.isNotNull(userid) && Utilities.isNotNull(token)){
			try {
				storedToken = readToken(userid);//This returns the hash string of the token
			} catch (SQLException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}
			if (storedToken!=null){	
				String storedHash = storedToken.getTokenHash();
				Boolean storedTokenExpired = storedToken.getTokenIsExpired();	
				String generatedHash = Utilities.hashToken(token);
				if(!storedTokenExpired && storedHash.equals(generatedHash)){
					respond = Utilities.constructJSON("checktoken", true);
				}else
					respond = Utilities.constructJSON("checktoken", false);
			}else 
				respond = Utilities.constructJSON("checktoken", false, "No token found for the given user.");
		}
		return respond;
	}
	
	public static boolean checkCredential(String uname, String pwd){
		boolean status = false;
		if(Utilities.isNotNull(uname)&&Utilities.isNotNull(pwd)){
			//Hash the input password before comparing to the one in DB
			String hash = Utilities.hashToken(pwd);
			try{
				status = UserCRUD.checkLogin(uname, hash);
			}catch(Exception e){
				status = false;
			}
		}else {
			status = false;
		}

		return status;
	}
	
	private User getUser(String uname){
		User user = new User();
		if(Utilities.isNotNull(uname)){
			try{
				user = UserCRUD.readUser(uname);
			}catch(Exception e){
				user = null;
			}
		}else {
			user = null;
		}
		return user;
	}
	/*NOTE Mien 4/30/2022: It is designed to update the entire object, there is not a check in setter if the new value is different from the old value and not null
	This creates the performance issue if the object is big and is updated frequently. 
	However user object isn't big and isn't updated frequently so we can bear with this design
	Anyway, to improve, you can either
	1. Change getter and setter to check if the new value is valid OR
		private bool hasUpdates = false;
		...
		private string name;
		public string Name
		{
		  get { return name; }
		  set
		  {
		     if (!value.Equals(name) && !string.IsNullOrEmpty(value))
		     {
		       name = value;
		       hasUpdates = true;
		     }
		  }
		}
	2. Create a common method isUpdateNeeded
		private bool isUpdateNeeded(string property, string value, bool allowNulls = false)
		{
    		if ((allowNulls || !string.IsNullOrEmpty(value)) && !property.Equals(value)) { updated = true;  return true; }
    		return false;
		}
		Then, whenever I need to set the value of a property to something new, I have a single If Statement:
		if (isUpdateNeeded(obj.property, newValue))
			{ obj.property = newValue; }
			
	I had a single method to update the entire user object, update all user's properties, including password. 
	However, it always hashes password before it updates, which makes the password different every single time it updates the user object. 
	Therefore I create the updatePassword method separately below
	*/
	private ArrayList<Integer> updatePassword(String userId, String password, String modifyUser) throws Exception{
		ArrayList<Integer> updatedRecs = new ArrayList<Integer>();
		//Hash the password before updating
		String hash = Utilities.hashToken(password);
		//Get the current user using userId. 
		//Mien Note 04/30/2022: This is clumsy, I just don't want to create a separate method to update just the password, I want to utilize the updateUser function
		User user = getUser(userId);
		try {
			updatedRecs = UserCRUD.updateUser(userId, hash, user.getPhone(), user.getCategory(), user.getDescription(), modifyUser);
		}catch (SQLException sqle) {
			throw sqle;
		}catch (Exception e){
			throw e;
		}
		
		return updatedRecs;
	}
	private ArrayList<Integer> updateUser(String userId, 
			String password, 
			String userPhone, 
			String userCategory, 
			String userDesc,
			String modifyUser) throws SQLException, Exception{
		ArrayList<Integer> updatedRecs = new ArrayList<Integer>();
		//Hash the password before updating
		//Mien Note 04/30/2022: Hashing password makes the password different every single time it updates the user object. REMOVE
		//String hash = Utility.hashToken(password);
		try {
			updatedRecs = UserCRUD.updateUser(userId, password, userPhone, userCategory, userDesc, modifyUser);
		}catch (SQLException sqle) {
			updatedRecs = null;
			throw sqle;
		}catch (Exception e){
			updatedRecs = null;
			throw e;
		}
		
		return updatedRecs;
	}
	private int insertToken(String username, String hash, int noOfMinsTokenExpired) throws SQLException, Exception{
		int insertedRec = -10;
		try {
			//Before inserting a new token, delete all tokens for the given user
			int deletedRed = TokenCRUD.deleteToken(username);
			insertedRec = TokenCRUD.insertToken(username, hash, noOfMinsTokenExpired);
		}catch (SQLException sqle) {
			throw sqle;
		}catch (Exception e){
			throw e;
		}	
		return insertedRec;
	}
	private Token readToken(String userId) throws SQLException, Exception{
		Token token = new Token();
		if(Utilities.isNotNull(userId)){
			try{
				token = TokenCRUD.readToken(userId);
			}catch(Exception e){
				token = null;
			}
		}else {
			token = null;
		}
		return token;
	}
	
	private int deleteToken(String userId) throws SQLException, Exception{
		int deletedRows = 0;
		if(Utilities.isNotNull(userId)){
			try{
				deletedRows = TokenCRUD.deleteToken(userId);
			}catch(Exception e){
				throw e;
			}
		}
		return deletedRows;
	}
}

