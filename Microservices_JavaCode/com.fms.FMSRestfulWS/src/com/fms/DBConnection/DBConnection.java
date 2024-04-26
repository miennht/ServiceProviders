package com.fms.DBConnection;

import java.sql.Connection;
import java.sql.DriverManager;

import org.apache.logging.log4j.LogManager;

import com.fms.jersey.StripeWS;
import com.fms.utility.Utilities;

public class DBConnection {
	private static org.apache.logging.log4j.Logger logger = LogManager.getLogger(DBConnection.class);
	public DBConnection(){
		
	}
	//Use below for localhost
	
	public static Connection getConnection(){
		Connection conn = null;
		try{
			Class.forName(Utilities.dbClass);
			conn = DriverManager.getConnection(Utilities.url + Utilities.hostName + ";databasename=" + Utilities.dbName + ";selectedMethod=" + Utilities.selectedMethod + ";", Utilities.userName, Utilities.password);
		}catch (Exception e){
			e.printStackTrace();
			logger.error("Error in getConnection(): " + e.getMessage());
		}
		return conn;
	}
	
	//Use below for AWS	
	/*
	public static Connection getConnection() {
		Connection conn = null;
	    if (Utilities.hostName != null){
	    	try{
	    		Class.forName(Utilities.dbClass);
	    		logger.trace("Getting remote connection with connection string from environment variables.");
	    		conn = DriverManager.getConnection(Utilities.url + Utilities.hostName + ":" + Utilities.port + ";databasename=" + Utilities.dbName + ";selectedMethod=" + Utilities.selectedMethod + ";", Utilities.userName, Utilities.password);
	    		logger.info("Remote connection successful.");
	    	}catch (ClassNotFoundException e){ 
	    		e.printStackTrace();
	    		logger.warn(e.toString());
	    	}catch (Exception e){ 
	    		e.printStackTrace();
	    		logger.warn(e.toString());
	    	}
	    }
	    return conn;
	}
	*/
}
