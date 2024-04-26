package com.fms.crud;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.Country;

public class CountryCRUD {
	
	public ArrayList<Country> getAllCountries() throws Exception{
		ArrayList<Country> countries = new ArrayList<Country>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
				
			Statement stm = dbConn.createStatement(); 
			String query = "Select * from CER_CTRY_COUNTRY";
			ResultSet rs = stm.executeQuery(query);
			while(rs.next()==true){
				Country ctr = new Country();
				ctr.setID(rs.getInt("CTRY_ID"));
				ctr.setName(rs.getString("CTRY_NAME"));
				ctr.setSortName(rs.getString("CTRY_SORTNAME"));
				countries.add(ctr);
			}
		}catch (SQLException sqle){
			throw sqle;
		}catch (Exception e){
			throw e;
		}finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
			 
		return countries;
	}

}
