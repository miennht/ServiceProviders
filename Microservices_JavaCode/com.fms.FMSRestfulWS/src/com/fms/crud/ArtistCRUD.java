package com.fms.crud;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.Artist;
import com.fms.dto.Customer;
import com.fms.dto.Order;
import com.fms.dto.Product;
import com.fms.utility.Utilities;

public class ArtistCRUD {
	public ArtistCRUD(){
		
	}
	
	public static ArrayList<Artist> readArtists(String productCat, BigDecimal productStartPrice, BigDecimal productEndPrice) 
			throws SQLException, Exception{
		ArrayList<Artist> artistList = new ArrayList<Artist>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();

			String sql = "{call FMS_PROC_ARTS_READ_ARTISTS(?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("productCat", productCat);
			statement.setBigDecimal("productStartPrice", productStartPrice);
			statement.setBigDecimal("productEndPrice", productEndPrice);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Artist artist = new Artist();
				artist.setArtistCk(rs.getInt("ARTS_CK"));
				artist.setProduct(new Product(rs.getInt("PDPD_CK"),
												rs.getString("PDPD_CAT"),
												rs.getString("PDPD_TYPE"),
												rs.getString("PDPD_TYPE_SUP"),
												rs.getInt("PDPD_PHOTO"),
												rs.getString("PDPD_DESC"),
												rs.getBigDecimal("PDPD_PRICE"),
												rs.getInt("PROM_CK"),
												rs.getBigDecimal("PDPD_PRICE_FINAL")
												));
				artist.setCustomer(new Customer(rs.getInt("CUST_CK"),
												rs.getString("USUS_ID"),
												rs.getString("CUST_LAST_NAME"),
												rs.getString("CUST_FIRST_NAME"),
												rs.getString("CUST_TITLE"),
												rs.getString("CUST_SEX"),
												rs.getInt("CUST_PHOTO"),
												rs.getString("CUST_BIRTH_DT"),
												rs.getString("CUST_EMAIL"),
												rs.getString("CUST_MOBILE"),
												rs.getString("CUST_ADD1"),
												rs.getString("CUST_ADD2"),
												rs.getString("CUST_CITY"),
												rs.getString("CUST_STATE"),
												rs.getString("CUST_ZIP"),
												rs.getString("CUST_COUNTY"),
												rs.getString("CUST_COUNTRY"),
												rs.getBigDecimal("CUST_LAT"),
												rs.getBigDecimal("CUST_LNG")
												));
				artistList.add(artist);
			}
			
		} catch (Exception ex){
			throw ex;
		}finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return artistList;
	}
	public static ArrayList<Artist> readArtists(String userId) throws SQLException, Exception{
		ArrayList<Artist> artistList = new ArrayList<Artist>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ARTS_READ_ARTISTS_BY_USERID(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userId", userId);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Artist artist = new Artist();
				artist.setArtistCk(rs.getInt("ARTS_CK"));
				artist.setProduct(new Product(rs.getInt("PDPD_CK"),
												rs.getString("PDPD_CAT"),
												rs.getString("PDPD_TYPE"),
												rs.getString("PDPD_TYPE_SUP"),
												rs.getInt("ATXR_CK"),
												rs.getString("PDPD_DESC"),
												rs.getBigDecimal("PDPD_PRICE"),
												rs.getInt("PROM_CK"),
												rs.getBigDecimal("PDPD_PRICE_FINAL")
												));
				artist.setCustomer(new Customer(rs.getInt("CUST_CK"),
												rs.getString("USUS_ID"),
												rs.getString("CUST_LAST_NAME"),
												rs.getString("CUST_FIRST_NAME"),
												rs.getString("CUST_TITLE"),
												rs.getString("CUST_SEX"),
												rs.getInt("ATXR_CK"),
												rs.getString("CUST_BIRTH_DT"),
												rs.getString("CUST_EMAIL"),
												rs.getString("CUST_MOBILE"),
												rs.getString("CUST_ADD1"),
												rs.getString("CUST_ADD2"),
												rs.getString("CUST_CITY"),
												rs.getString("CUST_STATE"),
												rs.getString("CUST_ZIP"),
												rs.getString("CUST_COUNTY"),
												rs.getString("CUST_COUNTRY"),
												rs.getBigDecimal("CUST_LAT"),
												rs.getBigDecimal("CUST_LNG")
												));
				artistList.add(artist);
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
		return artistList;
	}
	public static ArrayList<Artist> readArtists(int productCk) throws SQLException, Exception{
		ArrayList<Artist> artistList = new ArrayList<Artist>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ARTS_READ_ARTISTS_BY_PRODUCTCK(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("productCk", productCk);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Artist artist = new Artist();
				artist.setArtistCk(rs.getInt("ARTS_CK"));
				artist.setProduct(new Product(rs.getInt("PDPD_CK"),
												rs.getString("PDPD_CAT"),
												rs.getString("PDPD_TYPE"),
												rs.getString("PDPD_TYPE_SUP"),
												rs.getInt("ATXR_CK"),
												rs.getString("PDPD_DESC"),
												rs.getBigDecimal("PDPD_PRICE"),
												rs.getInt("PROM_CK"),
												rs.getBigDecimal("PDPD_PRICE_FINAL")
												));
				artist.setCustomer(new Customer(rs.getInt("CUST_CK"),
												rs.getString("USUS_ID"),
												rs.getString("CUST_LAST_NAME"),
												rs.getString("CUST_FIRST_NAME"),
												rs.getString("CUST_TITLE"),
												rs.getString("CUST_SEX"),
												rs.getInt("ATXR_CK"),
												rs.getString("CUST_BIRTH_DT"),
												rs.getString("CUST_EMAIL"),
												rs.getString("CUST_MOBILE"),
												rs.getString("CUST_ADD1"),
												rs.getString("CUST_ADD2"),
												rs.getString("CUST_CITY"),
												rs.getString("CUST_STATE"),
												rs.getString("CUST_ZIP"),
												rs.getString("CUST_COUNTY"),
												rs.getString("CUST_COUNTRY"),
												rs.getBigDecimal("CUST_LAT"),
												rs.getBigDecimal("CUST_LNG")
												));
				artistList.add(artist);
			}

		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return artistList;
	}
	public static ArrayList<Artist> readArtistsWithinRadius(String productCat, BigDecimal productStartPrice, BigDecimal productEndPrice,
			BigDecimal lat, BigDecimal lng, BigDecimal distance) 
			throws SQLException, Exception{
		ArrayList<Artist> artistList = new ArrayList<Artist>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();

			String sql = "{call FMS_PROC_ARTS_READ_ARTISTS_WITH_RADIUS(?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("productCat", productCat);
			statement.setBigDecimal("productStartPrice", productStartPrice);
			statement.setBigDecimal("productEndPrice", productEndPrice);
			statement.setBigDecimal("lat", lat);
			statement.setBigDecimal("lng", lng);
			statement.setBigDecimal("distance", distance);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Artist artist = new Artist();
				artist.setArtistCk(rs.getInt("ARTS_CK"));
				artist.setProduct(new Product(rs.getInt("PDPD_CK"),
												rs.getString("PDPD_CAT"),
												rs.getString("PDPD_TYPE"),
												rs.getString("PDPD_TYPE_SUP"),
												rs.getInt("PDPD_PHOTO"),
												rs.getString("PDPD_DESC"),
												rs.getBigDecimal("PDPD_PRICE"),
												rs.getInt("PROM_CK"),
												rs.getBigDecimal("PDPD_PRICE_FINAL")
												));
				artist.setCustomer(new Customer(rs.getInt("CUST_CK"),
												rs.getString("USUS_ID"),
												rs.getString("CUST_LAST_NAME"),
												rs.getString("CUST_FIRST_NAME"),
												rs.getString("CUST_TITLE"),
												rs.getString("CUST_SEX"),
												rs.getInt("CUST_PHOTO"),
												rs.getString("CUST_BIRTH_DT"),
												rs.getString("CUST_EMAIL"),
												rs.getString("CUST_MOBILE"),
												rs.getString("CUST_ADD1"),
												rs.getString("CUST_ADD2"),
												rs.getString("CUST_CITY"),
												rs.getString("CUST_STATE"),
												rs.getString("CUST_ZIP"),
												rs.getString("CUST_COUNTY"),
												rs.getString("CUST_COUNTRY"),
												rs.getBigDecimal("CUST_LAT"),
												rs.getBigDecimal("CUST_LNG")
												));
				artistList.add(artist);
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
		return artistList;
	}

	public static ArrayList<Artist> readArtistsWithinBounds(String productCat, BigDecimal productStartPrice, BigDecimal productEndPrice,
			BigDecimal neLat, BigDecimal neLng, BigDecimal swLat, BigDecimal swLng) 
			throws SQLException, Exception{
		ArrayList<Artist> artistList = new ArrayList<Artist>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();

			String sql = "{call FMS_PROC_ARTS_READ_ARTISTS_WITH_BOUNDS(?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("productCat", productCat);
			statement.setBigDecimal("productStartPrice", productStartPrice);
			statement.setBigDecimal("productEndPrice", productEndPrice);
			statement.setBigDecimal("neLat", neLat);
			statement.setBigDecimal("neLng", neLng);
			statement.setBigDecimal("swLat", swLat);
			statement.setBigDecimal("swLng", swLng);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Artist artist = new Artist();
				artist.setArtistCk(rs.getInt("ARTS_CK"));
				artist.setProduct(new Product(rs.getInt("PDPD_CK"),
												rs.getString("PDPD_CAT"),
												rs.getString("PDPD_TYPE"),
												rs.getString("PDPD_TYPE_SUP"),
												rs.getInt("PDPD_PHOTO"),
												rs.getString("PDPD_DESC"),
												rs.getBigDecimal("PDPD_PRICE"),
												rs.getInt("PROM_CK"),
												rs.getBigDecimal("PDPD_PRICE_FINAL")
												));
				artist.setCustomer(new Customer(rs.getInt("CUST_CK"),
												rs.getString("USUS_ID"),
												rs.getString("CUST_LAST_NAME"),
												rs.getString("CUST_FIRST_NAME"),
												rs.getString("CUST_TITLE"),
												rs.getString("CUST_SEX"),
												rs.getInt("CUST_PHOTO"),
												rs.getString("CUST_BIRTH_DT"),
												rs.getString("CUST_EMAIL"),
												rs.getString("CUST_MOBILE"),
												rs.getString("CUST_ADD1"),
												rs.getString("CUST_ADD2"),
												rs.getString("CUST_CITY"),
												rs.getString("CUST_STATE"),
												rs.getString("CUST_ZIP"),
												rs.getString("CUST_COUNTY"),
												rs.getString("CUST_COUNTRY"),
												rs.getBigDecimal("CUST_LAT"),
												rs.getBigDecimal("CUST_LNG")
												));
				artistList.add(artist);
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
		return artistList;
	}
	public ArrayList<Order> readOrdersForArtist(String userId) throws SQLException{
		ArrayList<Order> orderList = new ArrayList<Order>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ARTS_READ_ORDER(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userId", userId);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Order order = new Order();
				order.setOrderCk(rs.getInt("ORDR_CK"));
				order.setCustomerCk(rs.getInt("CUST_CK"));
				order.setOrderPlacedDt(rs.getDate("ORDR_PLACED_DT"));
				order.setOrderPlacedAddress(rs.getString("ORDR_PLACED_ADDRESS"));
				order.setOrderTotalAmt(rs.getBigDecimal("ORDR_TOTAL"));
				order.setOrderStatus(rs.getString("ORDR_STATUS"));
				order.setOrderDeliveredDt(rs.getDate("ORDR_DELIVERED_DT"));
				order.setOrderPaidDt(rs.getDate("ORDR_PAID_DT"));
				order.setOrderComments(rs.getString("ORDR_COMMENTS"));
				orderList.add(order);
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
		return orderList;
	}
	
	public static ArrayList<Order> readComingOrdersForArtist(String userId) throws SQLException{
		ArrayList<Order> orderList = new ArrayList<Order>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();

			String sql = "{call FMS_PROC_ARTS_READ_COMINGORDERS(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userId", userId);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Order order = new Order();
				order.setOrderCk(rs.getInt("ORDR_CK"));
				order.setCustomerCk(rs.getInt("CUST_CK"));
				order.setOrderPlacedDt(rs.getTimestamp("ORDR_PLACED_DT")==null?Utilities.toUnknownFuture():rs.getTimestamp("ORDR_PLACED_DT"));
				order.setOrderPlacedAddress(rs.getString("ORDR_PLACED_ADDRESS")==null?"":rs.getString("ORDR_PLACED_ADDRESS"));
				order.setOrderTotalAmt(rs.getBigDecimal("ORDR_TOTAL"));
				order.setOrderStatus(rs.getString("ORDR_STATUS")==null?"":rs.getString("ORDR_STATUS"));
				order.setOrderDeliveredDt(rs.getTimestamp("ORDR_DELIVERED_DT")==null?Utilities.toUnknownFuture():rs.getTimestamp("ORDR_DELIVERED_DT"));
				order.setOrderPaidDt(rs.getTimestamp("ORDR_PAID_DT")==null?Utilities.toUnknownFuture():rs.getTimestamp("ORDR_PAID_DT"));
				order.setOrderComments(rs.getString("ORDR_COMMENTS")==null?"":rs.getString("ORDR_COMMENTS"));
				orderList.add(order);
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
		return orderList;
	}
	
	public static ArrayList<Order> readPastOrdersForArtist(String userId) throws SQLException{
		ArrayList<Order> orderList = new ArrayList<Order>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ARTS_READ_PASTORDERS(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userId", userId);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Order order = new Order();
				order.setOrderCk(rs.getInt("ORDR_CK"));
				order.setCustomerCk(rs.getInt("CUST_CK"));
				order.setOrderPlacedDt(rs.getTimestamp("ORDR_PLACED_DT")==null?Utilities.toUnknownFuture():rs.getTimestamp("ORDR_PLACED_DT"));
				order.setOrderPlacedAddress(rs.getString("ORDR_PLACED_ADDRESS")==null?"":rs.getString("ORDR_PLACED_ADDRESS"));
				order.setOrderTotalAmt(rs.getBigDecimal("ORDR_TOTAL"));
				order.setOrderStatus(rs.getString("ORDR_STATUS")==null?"":rs.getString("ORDR_STATUS"));
				order.setOrderDeliveredDt(rs.getTimestamp("ORDR_DELIVERED_DT")==null?Utilities.toUnknownFuture():rs.getTimestamp("ORDR_DELIVERED_DT"));
				order.setOrderPaidDt(rs.getTimestamp("ORDR_PAID_DT")==null?Utilities.toUnknownFuture():rs.getTimestamp("ORDR_PAID_DT"));
				order.setOrderComments(rs.getString("ORDR_COMMENTS")==null?"":rs.getString("ORDR_COMMENTS"));
				orderList.add(order);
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
		return orderList;
	}
}
