package com.fms.crud;//Note: 02/23/2017 - Mien Nguyen - This package can be mergered to CRUD package

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.City;

public class CityCRUD {
	public ArrayList<City> getAllCities() throws Exception{
		ArrayList<City> cities = new ArrayList<City>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			Statement stm = dbConn.createStatement();
			String query = "Select * from CER_CITY_CITY";
			ResultSet rs = stm.executeQuery(query);
			while (rs.next()==true){
				City city = new City();
				city.setID(rs.getInt("CITY_ID"));
				city.setName(rs.getString("CITY_NAME"));
				city.setStateID(rs.getInt("STAT_ID"));
				cities.add(city);
			}
		}catch (SQLException sqle){
			throw sqle;
		}catch(Exception e){
			throw e;
		}finally {
			if(dbConn!=null){
				dbConn.close();
			}
		}
		return cities;
	}
	
	public ArrayList<City> getAllCitiesForState(int stateID) throws Exception{
		ArrayList<City> cities = new ArrayList<City>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			Statement stm = dbConn.createStatement();
			String query = "Select * from CER_CITY_CITY where STAT_ID = '" + stateID + "'";
			ResultSet rs = stm.executeQuery(query);
			while (rs.next()==true){
				City city = new City();
				city.setID(rs.getInt("CITY_ID"));
				city.setName(rs.getString("CITY_NAME"));
				city.setStateID(rs.getInt("STAT_ID"));
				cities.add(city);
			}
		}catch (SQLException sqle){
			throw sqle;
		}catch(Exception e){
			throw e;
		}finally {
			if(dbConn!=null){
				dbConn.close();
			}
		}
		return cities;
	}


}
