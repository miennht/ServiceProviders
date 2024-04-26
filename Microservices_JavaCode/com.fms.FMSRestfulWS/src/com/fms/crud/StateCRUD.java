package com.fms.crud;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.State;

public class StateCRUD {
	public ArrayList<State> getAllStates() throws Exception{
		ArrayList<State> states = new ArrayList<State>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			Statement stm = dbConn.createStatement();
			String query = "Select * from CER_STAT_STATE";
			ResultSet rs = stm.executeQuery(query);
			while (rs.next()==true){
				State state = new State();
				state.setID(rs.getInt("STAT_ID"));
				state.setName(rs.getString("STAT_NAME"));
				state.setCountryID(rs.getInt("CTRY_ID"));
				states.add(state);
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
		return states;
	}
	
	public ArrayList<State> getAllStatesForCountry(int countryID) throws Exception{
		ArrayList<State> states = new ArrayList<State>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			Statement stm = dbConn.createStatement();
			String query = "Select * from CER_STAT_STATE where CTRY_ID = '" + countryID + "'";
			ResultSet rs = stm.executeQuery(query);
			while (rs.next()==true){
				State state = new State();
				state.setID(rs.getInt("STAT_ID"));
				state.setName(rs.getString("STAT_NAME"));
				state.setCountryID(rs.getInt("CTRY_ID"));
				states.add(state);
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
		return states;
	}
}
