package com.fms.crud;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;

import com.fms.DBConnection.DBConnection;

public class Stripe_PaymentRefundTransferReversalCRUD {
	public Stripe_PaymentRefundTransferReversalCRUD(){
		
	}
	public static int createPaymentRefundTransferReversal(String transferGroup, int paymentIndex, 
															String stripeTransferId, String stripeTransferReversalId, String stripeAccountId, 
															String stripeChargeId, String stripeRefundId,
															String stripePaymentId, String stripePaymentRefundId, 
															BigDecimal stripeAmount, String stripeCurrency, String stripeBalanceTransaction,
															String stripeRefundReversalStatus, String stripeRefundReversalDesc,
															String modifyUser)throws SQLException, Exception{
		int returnRec = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			String sql = "{call FMS_PROC_PRTR_INSERT(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	
			statement.setString("transferGroup", transferGroup);
			statement.setInt("paymentIndex", paymentIndex);
			statement.setString("stripeTransferId", stripeTransferId);
			statement.setString("stripeTransferReversalId", stripeTransferReversalId);
			statement.setString("stripeAccountId", stripeAccountId);
			statement.setString("stripeChargeId", stripeChargeId);
			statement.setString("stripeRefundId", stripeRefundId);
			statement.setString("stripePaymentId", stripePaymentId);
			statement.setString("stripePaymentRefundId", stripePaymentRefundId);
			statement.setBigDecimal("stripeAmount", stripeAmount);
			statement.setString("stripeCurrency", stripeCurrency);
			statement.setString("stripeBalanceTransaction", stripeBalanceTransaction);
			statement.setString("stripeRefundReversalStatus", stripeRefundReversalStatus);
			statement.setString("stripeRefundReversalDesc", stripeRefundReversalDesc);
			statement.setString("modifyUser", modifyUser);
			statement.registerOutParameter("insertedRec", java.sql.Types.INTEGER); 
			statement.execute();   
			returnRec = statement.getInt("insertedRec");
		} catch (SQLException ex) {
			throw ex;
		} catch (Exception ex){		
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return returnRec;
	}
}
