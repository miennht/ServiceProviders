package com.fms.crud;

import java.math.BigDecimal;
import java.math.MathContext;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Statement;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.Product;
import com.fms.dto.Promotion;

public class ProductCRUD {
	
	public ProductCRUD(){
		
	}
	
	public static boolean isProductDuplicate(String userID, String productCat, String productType, String productTypeSup) throws Exception {
		boolean isProductDuplicate = false;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			Statement stm = dbConn.createStatement();
			String query1 = "SELECT * FROM CMC_ARTS_ARTIST arts, CMC_PDPD_PRODUCT pdpd WHERE arts.USUS_ID = " + "'" + userID + "'" 
								+ " AND arts.PDPD_CK = pdpd.PDPD_CK"
								+ " AND pdpd.PDPD_CAT = " + "'" + productCat + "'"
			                    + " AND pdpd.PDPD_TYPE = " + "'" + productType + "'"
			                    + " AND pdpd.PDPD_TYPE_SUP = " + "'" + productTypeSup + "'";
			ResultSet rs = stm.executeQuery(query1);
			while (rs.next()){
				isProductDuplicate = true;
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
		return isProductDuplicate;
	}

	public static int createProduct(Date promEffDt, Date promTermDt, BigDecimal promPercentage, BigDecimal promFlatAmt,
									String productCat, String productType, String productTypeSup, int productPhotoId, 
									String productDesc, BigDecimal productPrice, int productPromotionCk, BigDecimal productPriceFinal,
									String modifyUser, String userID, int productCk)
											throws SQLException, Exception{
		int primRec = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PDPD_INSERT(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setDate("promEffDt", promEffDt);
			statement.setDate("promTermDt", promTermDt);
			statement.setBigDecimal("promPercentage", promPercentage);
			statement.setBigDecimal("promFlatAmt", promFlatAmt);
			statement.setString("productCat", productCat);
			statement.setString("productType", productType);
			statement.setString("productTypeSup", productTypeSup);
			statement.setInt("productPhotoId", productPhotoId);
			statement.setString("productDesc", productDesc);
			statement.setBigDecimal("productPrice", productPrice);
			statement.setInt("promotionCk", productPromotionCk);
			statement.setBigDecimal("productPriceFinal", productPriceFinal);
			statement.setString("modifyUser", modifyUser);
			statement.setString("userID", userID);
			statement.setInt("productCk", productCk);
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
	
	public static ArrayList<Product> readActiveProducts(String userID) throws SQLException, Exception{
		ArrayList<Product> productList = new ArrayList<Product>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PDPD_READ_ACTIVE_PRODUCTS(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID", userID);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Product product = new Product();
				product.setProductCk(rs.getInt("PDPD_CK"));
				product.setProductCat(rs.getString("PDPD_CAT"));
				product.setProductType(rs.getString("PDPD_TYPE"));
				product.setProductTypeSup(rs.getString("PDPD_TYPE_SUP"));
				product.setProductPhotoId(rs.getInt("ATXR_CK"));
				product.setProductDesc(rs.getString("PDPD_DESC"));
				product.setProductPrice(rs.getBigDecimal("PDPD_PRICE"));
				product.setPromotionCk(rs.getInt("PROM_CK"));
				product.setProductPriceFinal(rs.getBigDecimal("PDPD_PRICE_FINAL"));
				//product.setProductPromotion(readProductPromotion(rs.getInt("PDPD_CK")));
				productList.add(product);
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
		System.out.println("Inside ProductCRUD.readProducts, productList = " + productList);
		return productList;
	}
	
	public static Product readProductDetails (int productCk) throws SQLException, Exception{
		Product product = new Product();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PDPD_READ_PRODUCT(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("productCk", productCk);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	product.setProductCk(rs.getInt("PDPD_CK"));
				product.setProductCat(rs.getString("PDPD_CAT"));
				product.setProductType(rs.getString("PDPD_TYPE"));
				product.setProductTypeSup(rs.getString("PDPD_TYPE_SUP"));
				product.setProductPhotoId(rs.getInt("ATXR_CK"));
				product.setProductDesc(rs.getString("PDPD_DESC"));
				product.setProductPrice(rs.getBigDecimal("PDPD_PRICE"));
				product.setPromotionCk(rs.getInt("PROM_CK"));
				product.setProductPriceFinal(rs.getBigDecimal("PDPD_PRICE_FINAL"));
				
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
		System.out.println("Inside ProductCRUD.readProductDetails, product = " + product);
		return product;
	}
	/*
	private static Promotion readProductPromotion (int productCk) throws SQLException, Exception{
		Promotion promotion = new Promotion();
		Product product = readOneProduct(productCk);
		promotion = PromotionCRUD.readPromotion(product.getPromotionCk());
		System.out.println("Inside ProductCRUD.readProductPromotion, promotion = " + promotion);
		return promotion;
	}
	*/
	public static ArrayList<Integer> deleteProducts (String userID) throws SQLException, Exception{
		ArrayList<Integer> productCksList = new ArrayList<Integer>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PDPD_DELETE_PRODUCTS(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID", userID);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	
				productCksList.add(rs.getInt("PDPD_CK"));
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
		return productCksList;
	}
	
	public static int deactivateProduct (int productCk) throws SQLException, Exception{
		int deletedId = -100;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PDPD_DEACTIVATE_PRODUCT(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("productCk", productCk);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	
				deletedId = rs.getInt("PDPD_CK");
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
		return deletedId;
	}
}
