package com.fms.crud;


import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.math.MathContext;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.BrainTree_CreditCard;
import com.fms.dto.Order;
import com.fms.dto.OrderDetails;
import com.fms.dto.Product;
import com.fms.utility.Utilities;
import com.microsoft.sqlserver.jdbc.SQLServerCallableStatement;
import com.microsoft.sqlserver.jdbc.SQLServerDataTable;

public class OrderCRUD {
	private static final int ORDER_DETAIL_QUANTITY = 1;
	private static final String ORDER_DETAIL_COMMENTS = "comments";
	public OrderCRUD(){
		
	}
	//Mien 06/28/2018: This method is not being used.
	public static int createOrderInputs (int 		productCk,
										int 		productQuantity,
										BigDecimal 	productPrice,
										String 		orderDetailComments) throws SQLException{
		int insertedRec = 0;
		Connection dbConn = null;
		
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ORDT_INPUT_INSERT(?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("productCk", productCk);
			statement.setInt("productQuantity", productQuantity);
			statement.setBigDecimal("productPrice", productPrice);
			statement.setString("orderDetailComments", orderDetailComments);
			statement.registerOutParameter("insertedRec", java.sql.Types.INTEGER); 
			statement.execute();   
			insertedRec = statement.getInt("insertedRec");
		} catch (SQLException sqlex){
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return insertedRec;	
	}
	//Mien 06/28/2018: This method passes an ArrayList<Product> to the SP. In order to pass an Arraylist to a SP, it is neccessary to convert it to
	//java.sql.array using connection.createArrayOf. Unfortunately the connection.createArrayOf isn't supported by this JDBC
	//I installed a newer JDBC and I was able to pass the ArrayList to the SP using SQLServerDataTable and .setStructured
	public static int createOrderWithDetails(
											String		userId,
											int 		customerCk,
											Timestamp	orderPlacedDt,
											String 		orderPlacedAddress,
											BigDecimal 	orderTotalAmt,
											String 		orderStatus,
											Timestamp	orderPaidDt,
											Timestamp	orderDeliveredDt,
											String 		orderComments,
											String 		modifyOrderUser,
											ArrayList<Product> selectedProducts,
											
											String 		cardType, 
											String		cardNumber, 
											String		cardExpiredMonth, 
											String		cardExpiredYear, 
											String 		cardCvv, 
											String		cardCountry, 
											String 		cardZipCode, 
											String		cardUniqueIdentifier,
											
											String 		paymentMethod,
											BigDecimal 	paymentAmount,
											String 		otherDetails,
											String		brainTreeTransactionId,
											Timestamp	brainTreeTransactionCreatedDt,
											Boolean		brainTreeIsRefunded) throws SQLException{
		int insertedRec = 0;
		int returnCode = 0;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			SQLServerDataTable orderDetailsInput = new SQLServerDataTable();   
			orderDetailsInput.addColumnMetadata("ProductCk", java.sql.Types.INTEGER);
			orderDetailsInput.addColumnMetadata("OrderDetailQuantity", java.sql.Types.INTEGER);
			orderDetailsInput.addColumnMetadata("OrderDetailPrice", java.sql.Types.DECIMAL);
			orderDetailsInput.addColumnMetadata("OrderDetailComment", java.sql.Types.NVARCHAR);
			System.out.println("Inside OrderCRUD, createOrderWithDetails, sourceDataTable.getColumnMetadata(): " + orderDetailsInput.getColumnMetadata());
			for ( int i = 0; i < selectedProducts.size(); i++){
				Product p = selectedProducts.get(i);
				System.out.println ("Inside OrderCRUD, createOrderWithDetails, product p: " + p);

				System.out.println ("Inside OrderCRUD, createOrderWithDetails, product p.getProductCk(): " + p.getProductCk());
				System.out.println ("Inside OrderCRUD, createOrderWithDetails, product p.getProductPriceFinal(): " + p.getProductPriceFinal());
				orderDetailsInput.addRow(p.getProductCk()
										,ORDER_DETAIL_QUANTITY
										,p.getProductPriceFinal()!=null?p.getProductPriceFinal():new BigDecimal(0, MathContext.DECIMAL64)
										,ORDER_DETAIL_COMMENTS);
				System.out.println("Inside OrderCRUD, createOrderWithDetails, sourceDataTable.getIterator(): " + orderDetailsInput.getIterator());
			}
			System.out.println("Inside OrderCRUD, createOrderWithDetails, sourceDataTable: " + orderDetailsInput);
			
			String sql = "{call FMS_PROC_ORDR_INSERT(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
			System.out.println("Inside OrderCRUD, createOrderWithDetails, sql: " + sql);
			
			SQLServerCallableStatement statement = (SQLServerCallableStatement) dbConn.prepareCall(sql);	 		
			statement.setString("userId", userId);	
			statement.setInt("customerCk", customerCk);			
			statement.setTimestamp("orderPlacedDt", orderPlacedDt);
			statement.setString("orderPlacedAddress", orderPlacedAddress);
			statement.setBigDecimal("orderTotalAmt", orderTotalAmt);
			statement.setString("orderStatus", orderStatus);
			statement.setTimestamp("orderPaidDt", orderPaidDt);
			statement.setTimestamp("orderDeliveredDt", orderDeliveredDt);//used to be setDateTime
			statement.setString("orderComments", orderComments);
			statement.setString("modifyOrderUser", modifyOrderUser);
			statement.setStructured("orderDetailInput", "dbo.OrderDetailInput", orderDetailsInput);
			
			statement.setString("cardType", cardType);
			statement.setString("cardNumber", cardNumber);
			statement.setString("cardExpiredDt", cardExpiredMonth+"-" +cardExpiredYear );
			statement.setString("cardCvv", cardCvv);
			statement.setString("cardCountry", cardCountry);
			statement.setString("cardZipCode", cardZipCode);
			statement.setString("cardUniqueIdentifier", cardUniqueIdentifier);
			
			statement.setString("paymentMethod", paymentMethod);
			statement.setBigDecimal("paymentAmount", paymentAmount);
			statement.setString("otherDetails", otherDetails);
			statement.setString("brainTreeTransactionId", brainTreeTransactionId);
			statement.setTimestamp("brainTreeTransactionCreatedDt", brainTreeTransactionCreatedDt);
			statement.setBoolean("brainTreeIsRefunded", brainTreeIsRefunded);
			
			statement.registerOutParameter("insertedOrderRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 
			
			System.out.println("Inside OrderCRUD, createOrderWithDetails, statement: " + statement);
			System.out.println((statement.toString()));
			
			statement.execute();   
			insertedRec = statement.getInt("insertedOrderRec");
			returnCode = statement.getInt("returnCode");
			
			System.out.println("Inside OrderCRUD, createOrderWithDetails, insertedRec: " + insertedRec);
			System.out.println("Inside OrderCRUD, createOrderWithDetails, returnCode: " + returnCode);
		} catch (SQLException sqlex){
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return insertedRec - returnCode;// When there is an error, the insertedRec = 0 and returnCode > 0. Therefore, this will return a negative error number
										// When the SP is successful, the insertedRec = orderCK and returnCode = 0
	}
	//Mien 06/28/2018: This method is just to save one order and one order detail record. We want to save one order with multiple detailed records
	public static int createOrder(	int 		customerCk,
									Date 		orderPlacedDt,
									String 		orderPlacedAddress,
									BigDecimal 	orderTotalAmt,
									String 		orderStatus,
									Date 		orderPaidDt,
									Date 		orderDeliveredDt,
									String 		orderComments,
									String 		modifyOrderUser,
									int 		artistCk,
									int 		orderQuantity,
									String 		orderDetailComments,
									String 		paymentMethod,
									int 		cardCk,
									String		cardInfo,
									BigDecimal 	paymentAmout,
									String 		otherDetails) 
									throws SQLException, Exception{
		int insertedRec = 0;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ORDR_INSERT(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("customerCk", customerCk);
			statement.setDate("orderPlacedDt", orderPlacedDt);
			statement.setString("orderPlacedAddress", orderPlacedAddress);
			statement.setBigDecimal("orderTotalAmt", orderTotalAmt);
			statement.setString("orderStatus", orderStatus);
			statement.setDate("orderPaidDt", orderPaidDt);
			statement.setDate("orderDeliveredDt", orderDeliveredDt);
			statement.setString("orderComments", orderComments);
			statement.setString("modifyOrderUser", modifyOrderUser);
			statement.setInt("artistCk", artistCk);
			statement.setInt("orderQuantity", orderQuantity);
			statement.setString("orderDetailComments", orderDetailComments);
			statement.setString("paymentMethod", paymentMethod);
			statement.setInt("cardCk", cardCk);
			statement.setString("cardInfo", cardInfo);
			statement.setBigDecimal("paymentAmout", paymentAmout);
			statement.setString("otherDetails", otherDetails);
			statement.registerOutParameter("insertedOrderRec", java.sql.Types.INTEGER); 
			statement.execute();   
			insertedRec = statement.getInt("insertedOrderRec");
		} catch (SQLException sqlex){
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return insertedRec;
	}
	
	public static ArrayList<Order> readComingOrders(String userID) throws SQLException, Exception{
		ArrayList<Order> orderList = new ArrayList<Order>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ORDR_READ_COMINGORDERS(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID", userID);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Order order = new Order();
				order.setOrderCk(rs.getInt("ORDR_CK"));
				order.setCustomerCk(rs.getInt("CUST_CK"));
				order.setOrderPlacedDt(rs.getTimestamp("ORDR_PLACED_DT"));
				order.setOrderPlacedAddress(rs.getString("ORDR_PLACED_ADDRESS"));
				order.setOrderTotalAmt(rs.getBigDecimal("ORDR_TOTAL"));
				order.setOrderStatus(rs.getString("ORDR_STATUS"));
				order.setOrderDeliveredDt(rs.getTimestamp("ORDR_DELIVERED_DT"));
				order.setOrderPaidDt(rs.getTimestamp("ORDR_PAID_DT"));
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
	
	public static ArrayList<Order> readPastOrders(String userID) throws SQLException, Exception{
		ArrayList<Order> orderList = new ArrayList<Order>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ORDR_READ_PASTORDERS(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userID", userID);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Order order = new Order();
				order.setOrderCk(rs.getInt("ORDR_CK"));
				order.setCustomerCk(rs.getInt("CUST_CK"));
				order.setOrderPlacedDt(rs.getTimestamp("ORDR_PLACED_DT"));
				order.setOrderPlacedAddress(rs.getString("ORDR_PLACED_ADDRESS"));
				order.setOrderTotalAmt(rs.getBigDecimal("ORDR_TOTAL"));
				order.setOrderStatus(rs.getString("ORDR_STATUS"));
				order.setOrderDeliveredDt(rs.getTimestamp("ORDR_DELIVERED_DT"));
				order.setOrderPaidDt(rs.getTimestamp("ORDR_PAID_DT"));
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
	
	public static ArrayList<OrderDetails> readOrderDetails(int orderCk) throws SQLException, Exception{
		ArrayList<OrderDetails> orderDetailsList = new ArrayList<OrderDetails>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ORDT_READ_ORDER_DETAILS(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("OrderCk", orderCk);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	OrderDetails orderDetails = new OrderDetails();
				orderDetails.setOrderCk(rs.getInt("ORDR_CK"));
				orderDetails.setOrderDetailsCk(rs.getInt("ORDT_CK"));
				orderDetails.setProductCk(rs.getInt("PDPD_CK"));
				orderDetails.setOrderDetailsQuantity(rs.getInt("ORDT_QUANTITY"));
				orderDetails.setOrderDetailsFee(rs.getBigDecimal("ORDT_FEE"));
				orderDetails.setOrderDetailsTotal(rs.getBigDecimal("ORDT_TOTAL"));
				orderDetails.setOrderDetailsComments(rs.getString("ORDT_COMMENTS"));
				orderDetailsList.add(orderDetails);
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
		return orderDetailsList;
	}
	public static int updateOrderWithTractionId(String 	brainTreeTransactionId, 
												BigDecimal 	orderPaymentAmount, 
												String 		orderStatus,
												Timestamp	orderActualDeliveredDt,
												String		orderComments) throws SQLException, Exception{
		int updatedRec = 0;
		int returnCode = 0;
		System.out.println("Inside OrderCRUD, brainTreeTransactionId: " + brainTreeTransactionId);
		System.out.println("Inside OrderCRUD, orderPaymentAmount: " + orderPaymentAmount);
		System.out.println("Inside OrderCRUD, orderStatus: " + orderStatus);
		System.out.println("Inside OrderCRUD, orderActualDeliveredDt: " + orderActualDeliveredDt);
		System.out.println("Inside OrderCRUD, orderComments: " + orderComments);
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ORDR_UPDATE(?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("brainTreeTransactionId", brainTreeTransactionId);
			statement.setBigDecimal("orderPaymentAmount", orderPaymentAmount);
			statement.setString("orderStatus", orderStatus);
			statement.setTimestamp("orderActualDeliveredDt", orderActualDeliveredDt);
			statement.setString("orderComments", orderComments);
			statement.registerOutParameter("updatedOrderRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 
			statement.execute();   
			updatedRec = statement.getInt("updatedOrderRec");
			returnCode = statement.getInt("returnCode");
		} catch (SQLException sqlex){
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		System.out.println("updatedRec: " + updatedRec);
		return updatedRec - returnCode;
	}
	
	public static ArrayList<Order> updateOrderWithTractionId_ReturnUpdatedRec(String 	brainTreeTransactionId, 
																BigDecimal 	orderPaymentAmt, 
																String 		orderStatus,
																String		orderComments) throws SQLException, Exception{
		ArrayList<Order> orderList = new ArrayList<Order>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ORDR_UPDATE_RETURN_UPDATED_ENTITY(?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("brainTreeTransactionId", brainTreeTransactionId);
			statement.setBigDecimal("orderPaymentAmount", orderPaymentAmt);
			statement.setString("orderStatus", orderStatus);
			statement.setString("orderComments", orderComments);
			statement.registerOutParameter("updatedOrderRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 

			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	
				Order order = new Order();
				order.setOrderCk(rs.getInt("OrderId"));
				order.setOrderActualDeliveredDt(rs.getTimestamp("ActualDeliveredDate"));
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
	
	public static int updateOrderStatus(String customerId, String orderId, String orderStatus, String orderComments) 
			throws SQLException, Exception{
		int updatedRec = 0;
		int returnCode = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ORDR_UPDATE_STATUS(?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("orderId", orderId);
			statement.setString("customerId", customerId);
			statement.setString("orderStatus", orderStatus);
			statement.setString("orderComments", orderComments);
			statement.registerOutParameter("updatedOrderRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 
			statement.execute();   
			updatedRec = statement.getInt("updatedOrderRec");
			returnCode = statement.getInt("returnCode");
		} catch (SQLException sqlex){
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		System.out.println("updatedRec: " + updatedRec);
		return updatedRec - returnCode;
	}
}
