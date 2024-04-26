package com.fms.crud;

import java.math.BigDecimal;
import java.math.MathContext;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.Payment;
import com.fms.dto.Product;
import com.microsoft.sqlserver.jdbc.SQLServerCallableStatement;
import com.microsoft.sqlserver.jdbc.SQLServerDataTable;

public class PaymentCRUD {
	public PaymentCRUD(){
		
	}
	public static ArrayList<Payment> readPayments(int customerCk, int orderCk, String paymentBrainTreeTranStatus) throws SQLException, Exception{
		ArrayList<Payment> paymentList = new ArrayList<Payment>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PYMT_READ_PAYMENTS(?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("customerCk", customerCk);
			statement.setInt("orderCk", orderCk);
			statement.setString("paymentBrainTreeTranStatus", paymentBrainTreeTranStatus);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Payment payment = new Payment();
				payment.setPaymentCk(rs.getInt("PYMT_CK"));
				payment.setCustomerCk(rs.getInt("CUST_CK"));
				payment.setOrderCk(rs.getInt("ORDR_CK"));
				payment.setCardCk(rs.getInt("CARD_CK"));
				payment.setBrainTreePaymentMethod(rs.getString("PYMT_BRAINTREE_METHOD"));
				payment.setBrainTreePaymentAmount(rs.getBigDecimal("PYMT_BRAINTREE_AMOUNT"));
				payment.setBrainTreeTransactionId(rs.getString("PYMT_BRAINTREE_TRANSACTION_ID"));
				payment.setBrainTreeTransactionStatus(rs.getString("PYMT_BRAINTREE_TRANSACTION_STATUS"));
				payment.setBrainTreeIsRefunded(rs.getBoolean("PYMT_BRAINTREE_ISREFUNDED"));
				payment.setOtherDetails(rs.getString("PYMT_OTHER_DETAILS"));
				paymentList.add(payment);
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
		return paymentList;
	}
	public static ArrayList<Payment> readPaymentsByDateRangeTranStatusAndUserId(
								String 				userId,
								Timestamp			dateFrom,
								Timestamp			dateTo,
								ArrayList<String> 	paymentStatus) throws SQLException{
		ArrayList<Payment> paymentList 			= new ArrayList<Payment>();
		Connection dbConn 						= null;
		SQLServerDataTable paymentStatusTable 	= new SQLServerDataTable(); 
		try{
			dbConn = DBConnection.getConnection();	
			paymentStatusTable.addColumnMetadata("PaymentStatus", java.sql.Types.NVARCHAR);
			for (int i = 0; i < paymentStatus.size(); i++){
				paymentStatusTable.addRow(paymentStatus.get(i));
			}
			String sql = "{call FMS_PROC_PYMT_READ_PAYMENTS_BY_DATERANGE_TRANSTATUS_USERID(?,?,?,?)}";
			SQLServerCallableStatement statement = (SQLServerCallableStatement) dbConn.prepareCall(sql);	 		
			statement.setString("userId", userId);
			statement.setTimestamp("dateFrom", dateFrom);
			statement.setTimestamp("dateTo", dateTo);
			statement.setStructured("paymentStatus", "dbo.PaymentStatusTable", paymentStatusTable);

			ResultSet rs = statement.executeQuery();

			while (rs.next()==true)
			{	
				Payment payment = new Payment();
				payment.setPaymentCk(rs.getInt("PYMT_CK"));
				payment.setCustomerCk(rs.getInt("CUST_CK"));
				payment.setOrderCk(rs.getInt("ORDR_CK"));
				payment.setCardCk(rs.getInt("CARD_CK"));
				payment.setBrainTreePaymentMethod(rs.getString("PYMT_BRAINTREE_METHOD"));
				payment.setBrainTreePaymentAmount(rs.getBigDecimal("PYMT_BRAINTREE_AMOUNT"));
				payment.setBrainTreeTransactionId(rs.getString("PYMT_BRAINTREE_TRANSACTION_ID"));
				payment.setBrainTreeTransactionStatus(rs.getString("PYMT_BRAINTREE_TRANSACTION_STATUS"));
				payment.setBrainTreeTransactionCreatedDt(rs.getTimestamp("PYMT_BRAINTREE_TRANSACTION_CREATED_DT"));
				payment.setBrainTreeIsRefunded(rs.getBoolean("PYMT_BRAINTREE_ISREFUNDED"));
				payment.setOtherDetails(rs.getString("PYMT_OTHER_DETAILS"));
				
				paymentList.add(payment);
			}
		} catch (SQLException ex) {
			throw ex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null)
			dbConn.close();
		}
		return paymentList;
	}
	public static ArrayList<Payment> readPaymentsByTranStatusAndUserId(String userId, String paymentBrainTreeTranStatus, Boolean isRefunded) throws SQLException, Exception{
		ArrayList<Payment> paymentList = new ArrayList<Payment>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PYMT_READ_PAYMENTS_BY_TRANSTATUS_USERID(?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("userId", userId);
			statement.setString("paymentBrainTreeTranStatus", paymentBrainTreeTranStatus);
			statement.setBoolean("isRefunded", isRefunded);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Payment payment = new Payment();
				payment.setPaymentCk(rs.getInt("PYMT_CK"));
				payment.setCustomerCk(rs.getInt("CUST_CK"));
				payment.setOrderCk(rs.getInt("ORDR_CK"));
				payment.setCardCk(rs.getInt("CARD_CK"));
				payment.setBrainTreePaymentMethod(rs.getString("PYMT_BRAINTREE_METHOD"));
				payment.setBrainTreePaymentAmount(rs.getBigDecimal("PYMT_BRAINTREE_AMOUNT"));
				payment.setBrainTreeTransactionId(rs.getString("PYMT_BRAINTREE_TRANSACTION_ID"));
				payment.setBrainTreeTransactionStatus(rs.getString("PYMT_BRAINTREE_TRANSACTION_STATUS"));
				payment.setBrainTreeIsRefunded(rs.getBoolean("PYMT_BRAINTREE_ISREFUNDED"));
				payment.setOtherDetails(rs.getString("PYMT_OTHER_DETAILS"));
				paymentList.add(payment);
			}
		} catch (SQLException ex) {
				throw ex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return paymentList;
	}
	/* 
	 * This method is invoked in CollectingFundWS
	 */
	public static ArrayList<Payment> readPayments(String transactionStatus) throws SQLException, Exception{
		ArrayList<Payment> paymentList = new ArrayList<Payment>();
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PYMT_READ_PAYMENTS_BY_TRANSACTION_STATUS(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setString("transactionStatus", transactionStatus);	
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Payment payment = new Payment();
				payment.setPaymentCk(rs.getInt("PYMT_CK"));
				payment.setCustomerCk(rs.getInt("CUST_CK"));
				payment.setOrderCk(rs.getInt("ORDR_CK"));
				payment.setCardCk(rs.getInt("CARD_CK"));
				payment.setBrainTreePaymentMethod(rs.getString("PYMT_BRAINTREE_METHOD"));
				payment.setBrainTreePaymentAmount(rs.getBigDecimal("PYMT_BRAINTREE_AMOUNT"));
				payment.setBrainTreeTransactionId(rs.getString("PYMT_BRAINTREE_TRANSACTION_ID"));
				payment.setBrainTreeTransactionStatus(rs.getString("PYMT_BRAINTREE_TRANSACTION_STATUS"));
				payment.setBrainTreeIsRefunded(rs.getBoolean("PYMT_BRAINTREE_ISREFUNDED"));
				payment.setOtherDetails(rs.getString("PYMT_OTHER_DETAILS"));
				paymentList.add(payment);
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
		return paymentList;
	}
	
	public static int createPayment(int			orderCk,
									String 		userId,
									int 		customerCk,
									String 		paymentMethod,
									String		orderStatus,
									
									String 		cardType, 
									String		cardNumber, 
									String		cardExpiredMonth, 
									String		cardExpiredYear, 
									String 		cardCvv, 
									String		cardCountry, 
									String 		cardZipCode, 
									String		cardUniqueIdentifier,
									
									BigDecimal 	paymentAmount,
									String 		otherDetails,
									String		brainTreeTransactionId,
									String		modifyPaymentUser) throws SQLException{
		int insertedRec = 0;
		int returnCode = 0;
		Connection dbConn = null;
		try{
		
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PYMT_INSERT(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);
			statement.setInt("orderCk", orderCk);
			statement.setString("userId", userId);
			statement.setInt("customerCk", customerCk);			
			statement.setString("paymentMethod", paymentMethod);
			statement.setString("orderStatus", orderStatus);
			
			statement.setString("cardType", cardType);
			statement.setString("cardNumber", cardNumber);
			statement.setString("cardExpiredDt", cardExpiredMonth);
			statement.setString("cardCvv", cardCvv);
			statement.setString("cardCountry", cardCountry);
			statement.setString("cardZipCode", cardZipCode);
			statement.setString("cardUniqueIdentifier", cardUniqueIdentifier);
			
			statement.setBigDecimal("paymentAmount", paymentAmount);
			statement.setString("otherDetails", otherDetails);
			statement.setString("brainTreeTransactionId", brainTreeTransactionId);
			statement.setString("modifyPaymentUser", modifyPaymentUser);
			statement.registerOutParameter("insertedPaymentRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 
			statement.execute();   
			insertedRec = statement.getInt("insertedPaymentRec");
			returnCode = statement.getInt("returnCode");
			
		} catch (SQLException sqlex){
			throw sqlex;
		} catch (Exception ex){
			throw ex;
		} finally{
			if (dbConn!=null){
			dbConn.close();
			}
		}
		return insertedRec - returnCode;
	}
	/** This method is invoked in the BrainTreeWS - refundTransaction method to update the current payment which is refunded to isRefunded = 1 (true)
	 **/
	public static int updatePayment(int 		paymentCk,
									int 		customerCk, 
									int 		orderCk,
									int 		cardCk,
									String 		paymentMethod,
									BigDecimal 	paymentAmount,
									String 		paymentOtherDetails,
									String 		brainTreeTransactionId,
									String 		brainTreeTransactionStatus,
									Boolean 	brainTreeIsRefunded,
									String 		modifyPaymentUser) throws SQLException{
		int insertedRec = 0;
		int returnCode = 0;
		Connection dbConn = null;
		try{
		
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PYMT_UPDATE(?,?,?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);
			statement.setInt("paymentCk", paymentCk);	
			statement.setInt("customerCk", customerCk);	
			statement.setInt("orderCk", orderCk);
			statement.setInt("cardCk", cardCk);	
			statement.setString("paymentMethod", paymentMethod);
			statement.setBigDecimal("paymentAmount", paymentAmount);
			statement.setString("paymentOtherDetails", paymentOtherDetails);
			statement.setString("brainTreeTransactionId", brainTreeTransactionId);
			statement.setString("brainTreeTransactionStatus", brainTreeTransactionStatus);
			statement.setBoolean("brainTreeIsRefunded", brainTreeIsRefunded);
			statement.setString("modifyPaymentUser", modifyPaymentUser);
			statement.registerOutParameter("updatedPaymentRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 
			statement.execute();   
			insertedRec = statement.getInt("updatedPaymentRec");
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
		
		return insertedRec - returnCode;
	}
}
