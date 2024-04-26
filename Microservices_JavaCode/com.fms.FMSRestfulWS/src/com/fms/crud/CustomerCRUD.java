package com.fms.crud;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;




import java.sql.Statement;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.Customer;

public class CustomerCRUD {
	public CustomerCRUD(){
		
	}
	
	public static boolean isCustomerDuplicate(String userId) throws Exception {
		boolean isCustomerDuplicate = false;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
		
			Statement stm = dbConn.createStatement();
			String query = "SELECT * FROM CMC_CUST_CUSTOMER WHERE USUS_ID = " + "'" + userId + "'";
			ResultSet rs = stm.executeQuery(query);
			while (rs.next()){
				isCustomerDuplicate = true;
			}
		}catch (SQLException sqle) {
			throw sqle;
		}catch (Exception e){
			throw e;
		}finally{
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return isCustomerDuplicate;
	}

	
	public static int insertCustomer(String userID, String lastName, String firstName, String title,
										 String sex, int photo, String birthDate, String email, String mobile, 
										 String address1, String address2, String city, String state, String zip, String county, String country, String modifyUser)
										 throws SQLException, Exception{
		int primRec = 0;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_CUST_INSERT(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID",userID);
			statement.setString("lastName",lastName);
			statement.setString("firstName",firstName);
			statement.setString("title",title);
			statement.setString("sex",sex);
			statement.setInt("photo",photo);
			statement.setString("birthDate",birthDate);
			statement.setString("email",email);
			statement.setString("mobile",mobile);
			statement.setString("address1",address1);
			statement.setString("address2",address2);
			statement.setString("city",city);
			statement.setString("state",state);
			statement.setString("zip",zip);
			statement.setString("county",county);
			statement.setString("country",country);
			statement.setString("modifiedUser",modifyUser);
			statement.registerOutParameter("insertedRec", java.sql.Types.INTEGER); 
			statement.execute();   
			primRec = statement.getInt("insertedRec");
			
		}catch (SQLException sqle) {
			throw sqle;
		}catch (Exception e) {
			throw e;
		}finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return primRec;
	}
	
	public static Customer readCustomer(String userId) throws SQLException, Exception {
		Customer customer = new Customer();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_CUST_READ(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID", userId);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	customer.setCustomerCk(rs.getInt("CUST_CK"));
				customer.setUserId(rs.getString("USUS_ID"));
				customer.setLastName(rs.getString("CUST_LAST_NAME"));
				customer.setFirstName(rs.getString("CUST_FIRST_NAME"));
				customer.setTitle(rs.getString("CUST_TITLE"));
				customer.setSex(rs.getString("CUST_SEX"));
				customer.setPhotoId(rs.getInt("ATXR_CK"));
				customer.setBirthday(rs.getString("CUST_BIRTH_DT"));
				customer.setEmail(rs.getString("CUST_EMAIL"));
				customer.setMobile(rs.getString("CUST_MOBILE"));
				customer.setAdd1(rs.getString("CUST_ADD1"));
				customer.setAdd2(rs.getString("CUST_ADD2"));
				customer.setCity(rs.getString("CUST_CITY"));
				customer.setState(rs.getString("CUST_STATE"));
				customer.setZip(rs.getString("CUST_ZIP"));
				customer.setCounty(rs.getString("CUST_COUNTY"));
				customer.setCountry(rs.getString("CUST_COUNTRY"));
				customer.setLat(rs.getBigDecimal("CUST_LAT"));
				customer.setLng(rs.getBigDecimal("CUST_LNG"));
			}
		}catch (SQLException sqle){
			throw sqle;
		}catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return customer;
	}
	
	public static Customer readCustomer(int custCk) throws SQLException, Exception {
		Customer customer = new Customer();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
	
			String sql = "{call FMS_PROC_CUST_READ_BY_CK(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("custCk", custCk);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	customer.setCustomerCk(rs.getInt("CUST_CK"));
				customer.setUserId(rs.getString("USUS_ID"));
				customer.setLastName(rs.getString("CUST_LAST_NAME"));
				customer.setFirstName(rs.getString("CUST_FIRST_NAME"));
				customer.setTitle(rs.getString("CUST_TITLE"));
				customer.setSex(rs.getString("CUST_SEX"));
				customer.setPhotoId(rs.getInt("ATXR_CK"));
				customer.setBirthday(rs.getString("CUST_BIRTH_DT"));
				customer.setEmail(rs.getString("CUST_EMAIL"));
				customer.setMobile(rs.getString("CUST_MOBILE"));
				customer.setAdd1(rs.getString("CUST_ADD1"));
				customer.setAdd2(rs.getString("CUST_ADD2"));
				customer.setCity(rs.getString("CUST_CITY"));
				customer.setState(rs.getString("CUST_STATE"));
				customer.setZip(rs.getString("CUST_ZIP"));
				customer.setCounty(rs.getString("CUST_COUNTY"));
				customer.setCountry(rs.getString("CUST_COUNTRY"));
				customer.setLat(rs.getBigDecimal("CUST_LAT"));
				customer.setLng(rs.getBigDecimal("CUST_LNG"));
			}
		}catch (SQLException sqle){
			throw sqle;
		}catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return customer;
	}
	
	public static ArrayList<Integer> updateCustomer(String userID, String lastName, String firstName, String title, String sex, 
													int photo, String birthday, String email, String mobile, 
													String address1, String address2, String city, String state, 
													String zip, String county, String country, 
													BigDecimal lat, BigDecimal lng, String modifyUser)
													throws SQLException, Exception{
		ArrayList<Integer> updatedCustomerCkList = new ArrayList<Integer>();
		Connection dbConn = null;
		System.out.println("Inside CustomerCRUD, updateCustomer, lat: " + lat);
		try{
			
			dbConn = DBConnection.getConnection();

			String sql = "{call FMS_PROC_CUST_UPDATE(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID",userID);
			statement.setString("lastName",lastName);
			statement.setString("firstName",firstName);
			statement.setString("title",title);
			statement.setString("sex",sex);
			statement.setInt("photo", photo);
			statement.setString("birthday",birthday);
			statement.setString("email",email);
			statement.setString("mobile",mobile);
			statement.setString("address1",address1);
			statement.setString("address2",address2);
			statement.setString("city",city);
			statement.setString("state",state);
			statement.setString("zip",zip);
			statement.setString("county",county);
			statement.setString("country",country);
			statement.setBigDecimal("lat",lat);
			statement.setBigDecimal("lng",lng);
			statement.setString("modifyUser",modifyUser);
			//statement.registerOutParameter("updatedRecords", java.sql.Types.ARRAY,"@custCks"); 
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	System.out.println("Customer Ck: " + rs.getInt("ck"));
				updatedCustomerCkList.add(rs.getInt("ck"));
			} 
			
		} catch (SQLException sqlex){
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return updatedCustomerCkList;

	}
	
	
	public static ArrayList<Integer> updateCustAdd(String userID,  
			 String address1, String address2, String city, String state, String zip, String county, String country, BigDecimal lat, BigDecimal lng, String modifyUser)
			 throws SQLException, Exception{
		ArrayList<Integer> updatedCustomerCkList = new ArrayList<Integer>();
		Connection dbConn = null;
		System.out.println("Inside CustomerCRUD, updateCustAdd, lat: " + lat);
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_CUST_UPDATE_ADD(?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID",userID);
			statement.setString("address1",address1);
			statement.setString("address2",address2);
			statement.setString("city",city);
			statement.setString("state",state);
			statement.setString("zip",zip);
			statement.setString("county",county);
			statement.setString("country",country);
			statement.setBigDecimal("lat",lat);
			statement.setBigDecimal("lng",lng);
			statement.setString("modifyUser",modifyUser);
			//statement.registerOutParameter("updatedRecords", java.sql.Types.ARRAY,"@custCks"); 
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	System.out.println("Inside CustomerCRUD, updateCustAdd, updatedCustomerCk: " + rs.getInt("ck"));
				updatedCustomerCkList.add(rs.getInt("ck"));
			} 
			
		} catch (SQLException sqlex){
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return updatedCustomerCkList;

	}
	public static int addCard(String userID, String cardType, String cardNo, 
			                  String expDate, String CVV, String country, String zip, String modifyUser)
							throws SQLException, Exception{
		int primRec = 0;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_INSERT_CARD(?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID",userID);
			statement.setString("cardType",cardType);
			statement.setString("cardNo",cardNo);
			statement.setString("expDate",expDate);
			statement.setString("CVV",CVV);
			statement.setString("country",country);
			statement.setString("zip",zip);
			statement.setString("modifyUser",modifyUser);
			statement.registerOutParameter("insertedRec", java.sql.Types.INTEGER); 
			statement.execute();   
			primRec = statement.getInt("insertedRec");
		} catch (SQLException sqlex){
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return primRec;
		
	}
	
	public static int addArtist(String userID, 
								String artistCat, 
								String artistType, 
								String artistIndividualInd,
								String artistDesc, 
								String artistPromId,
								String atrxSourceId,
								String modifyUser)
			throws SQLException, Exception{
		int primRec = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_INSERT_ARTIST(?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID",userID);
			statement.setString("artistCat",artistCat);
			statement.setString("artistType",artistType);
			statement.setString("artistIndividualInd",artistIndividualInd);
			statement.setString("artistDesc",artistDesc);
			statement.setString("artistPromId",artistPromId);
			statement.setString("atrxSourceId",atrxSourceId);
			statement.setString("modifyUser",modifyUser);
			statement.registerOutParameter("insertedRec", java.sql.Types.INTEGER); 
			statement.execute();   
			primRec = statement.getInt("insertedRec");
		} catch (SQLException sqlex){
			System.out.println("sqlex inside CustomerCRUD.addArtist: " + sqlex);
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return primRec;

	}
	
}

