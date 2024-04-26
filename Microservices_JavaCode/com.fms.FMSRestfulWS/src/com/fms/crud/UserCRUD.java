package com.fms.crud;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.User;

public class UserCRUD {
	
	public UserCRUD(){
		
	}
	
	public static boolean checkLogin(String userName, String password) throws Exception {
		boolean isUserAvailable = false;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();

			Statement stm = dbConn.createStatement();
			String query = "SELECT * FROM CER_USUS_USER WHERE USUS_ID = '" + userName
                    + "' AND USUS_PASSWORD = " + "'" + password + "'";
			ResultSet rs = stm.executeQuery(query);
			while (rs.next()){
				isUserAvailable = true;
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
		return isUserAvailable;
	}
	
	public static int insertUser(String userName, String password, String phone, String category, String userDescription) throws SQLException, Exception{
		int insertedRec = 0;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();

			String sql = "{call FMS_PROC_INSERT_USER(?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);
			statement.setString(1, userName);
			statement.setString(2, password);
			statement.setString(3, phone);
			statement.setString(4, category);
			statement.setString(5, userDescription);
			statement.registerOutParameter(6, java.sql.Types.INTEGER);
			statement.execute();
			insertedRec = statement.getInt(6);
		}catch (SQLException sqle) {
			throw sqle;
		}catch (Exception e) {
			throw e;
		}finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return insertedRec;
	}
	
	public static User readUser(String userID) throws SQLException, Exception{
		User user = null;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_USUS_READ_USER(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID", userID);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)				
			{	user = new User();
				user.setUserCk(rs.getInt("USUS_CK"));
				user.setUserId(rs.getString("USUS_ID"));
				user.setPassword(rs.getString("USUS_PASSWORD"));
				user.setPhone(rs.getString("USUS_PHONE"));
				user.setCategory(rs.getString("USUS_CAT"));
				user.setDescription(rs.getString("USUS_DESC"));
			}
		}catch (SQLException sqle) {
			throw sqle;
		}catch (Exception e) {
			throw e;
		}finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return user;
	}
	
	public static ArrayList<Integer> updateUser(String userId, 
												String password, 
												String userPhone,
												String userCategory,
												String userDesc, 
												String modifyUser)
		throws SQLException, Exception{
		ArrayList<Integer> updatedUserCkList = new ArrayList<Integer>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();

			String sql = "{call FMS_PROC_USUS_UPDATE(?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userId",userId);
			statement.setString("password",password);
			statement.setString("userPhone",userPhone);
			statement.setString("userCategory",userCategory);
			statement.setString("userDesc",userDesc);
			statement.setString("modifyUser",modifyUser);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	
				updatedUserCkList.add(rs.getInt("ck"));
			} 
			
		}catch (SQLException sqlex){
			throw sqlex;
		}catch (Exception ex){
			throw ex;
		}finally{
			if (dbConn!=null){
			dbConn.close();
			}
		}
		return updatedUserCkList;
	}
}
