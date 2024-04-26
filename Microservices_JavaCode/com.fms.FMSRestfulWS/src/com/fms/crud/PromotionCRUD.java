package com.fms.crud;

import java.math.BigDecimal;
import java.math.MathContext;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.Product;
import com.fms.dto.Promotion;
import com.microsoft.sqlserver.jdbc.SQLServerCallableStatement;
import com.microsoft.sqlserver.jdbc.SQLServerDataTable;

public class PromotionCRUD {
	public PromotionCRUD(){}
	public static Promotion readPromotion(int promotionCk) throws SQLException, Exception{
		Promotion promotion = new Promotion();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PROM_READ_PROMOTION(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("promotionCk", promotionCk);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)				
			{	promotion.setPromotionCk(rs.getInt("PROM_CK"));
				promotion.setPromotionEffDt(rs.getDate("PROM_EFF_DT"));
				promotion.setPromotionTermDt(rs.getDate("PROM_TERM_DT"));
				promotion.setPromotionPercentage(rs.getBigDecimal("PROM_PERCENTAGE"));
				promotion.setPromotionFlatAmt(rs.getBigDecimal("PROM_FLAT_AMT"));
			}
		} catch (SQLException ex) {
			throw ex;
		} catch (Exception e) {
			throw e;
		}finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		System.out.println("Inside PromotionCRUD.readPromotion, promotionCk: " + promotionCk + " promotion: " + promotion);
		return promotion;
	}
	public static ArrayList<Promotion> readPromotion_ByPromotionCks(ArrayList<Integer> promotionCkList) throws SQLException, Exception{
		ArrayList<Promotion> promotionList = new ArrayList<Promotion>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
					
			SQLServerDataTable sourceDataTable = new SQLServerDataTable();   
			sourceDataTable.addColumnMetadata("PromotionCk", java.sql.Types.INTEGER);	
			for ( int i = 0; i < promotionCkList.size(); i++){
				int promotionCk = promotionCkList.get(i);
				sourceDataTable.addRow(promotionCk);			
			}		
			String sql = "{call FMS_PROC_PROM_READ_PROMOTION_BY_PROMOTION_CKLIST(?)}";
			SQLServerCallableStatement statement = (SQLServerCallableStatement) dbConn.prepareCall(sql);	 
			statement.setStructured(1, "dbo.PromotionCkInput", sourceDataTable);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)				
			{	
				Promotion promotion = new Promotion();
				promotion.setPromotionCk(rs.getInt("PROM_CK"));
				promotion.setPromotionEffDt(rs.getDate("PROM_EFF_DT"));
				promotion.setPromotionTermDt(rs.getDate("PROM_TERM_DT"));
				promotion.setPromotionPercentage(rs.getBigDecimal("PROM_PERCENTAGE"));
				promotion.setPromotionFlatAmt(rs.getBigDecimal("PROM_FLAT_AMT"));
				promotionList.add(promotion);
			}
		} catch (SQLException ex) {
			throw ex;
		} catch (Exception e) {
			throw e;
		}finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		System.out.println("Inside PromotionCRUD.readPromotion, promotionList: " + promotionList);
		return promotionList;
	}
}
