package com.fms.crud;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.Payment;
import com.fms.dto.Stripe_PaymentMethod;
import com.fms.dto.Stripe_PaymentTransfer;

public class Stripe_PaymentTransferCRUD {
	public Stripe_PaymentTransferCRUD(){
		
	}
	public static int createPaymentTransfer(String transferGroup, int paymentIndex, 
											String stripeTransferId, String stripeAccountId, 
											String stripePaymentId, String stripeChargeId, 
											BigDecimal stripeAmount, String stripeCurrency, String stripeBalanceTransaction, 
											String stripePaymentTransferStatus, String stripePaymentTransferDesc, String modifyUser) 
													throws SQLException, Exception{
		int returnRec = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			String sql = "{call FMS_PROC_PMTF_INSERT(?,?,?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	
			statement.setString("transferGroup", transferGroup);
			statement.setInt("paymentIndex", paymentIndex);
			statement.setString("stripeTransferId", stripeTransferId);
			statement.setString("stripeAccountId", stripeAccountId);
			statement.setString("stripePaymentId", stripePaymentId);
			statement.setString("stripeChargeId", stripeChargeId);
			statement.setBigDecimal("stripeAmount", stripeAmount);
			statement.setString("stripeCurrency", stripeCurrency);
			statement.setString("stripeBalanceTransaction", stripeBalanceTransaction);
			statement.setString("stripePaymentTransferStatus", stripePaymentTransferStatus);
			statement.setString("stripePaymentTransferDesc", stripePaymentTransferDesc);
			statement.setString("modifyUser", modifyUser);
			statement.registerOutParameter("insertedRec", java.sql.Types.INTEGER); 
			statement.execute();   
			returnRec = statement.getInt("insertedRec");
		} catch (SQLException ex){		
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
	public static ArrayList<Stripe_PaymentTransfer> readPaymentTransfer(int transferGroup, int paymentIndex)throws SQLException, Exception{
		ArrayList<Stripe_PaymentTransfer> stripeTransferList = new ArrayList<Stripe_PaymentTransfer>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			String sql = "{call FMS_PROC_PMTF_READ(?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	
			statement.setInt("transferGroup", transferGroup);
			statement.setInt("paymentIndex", paymentIndex);
			ResultSet rs = statement.executeQuery();   
			while (rs.next()==true)
			{	
				Stripe_PaymentTransfer stripe_PaymentTransfer = new Stripe_PaymentTransfer();
				stripe_PaymentTransfer.setPaymentTransferCk(rs.getInt("PMTF_CK"));
				stripe_PaymentTransfer.setTransferGroup(rs.getString("PMTF_TRANSFER_GROUP"));
				stripe_PaymentTransfer.setPaymentIndex(rs.getInt("PMTF_PAYMENT_INDEX"));
				stripe_PaymentTransfer.setStripeTransferId(rs.getString("PMTF_STRIPE_TRANSFER_ID"));
				stripe_PaymentTransfer.setStripeAccountId(rs.getString("PMMT_STRIPE_ACCOUNT_ID"));
				stripe_PaymentTransfer.setStripePaymentId(rs.getString("PMTF_STRIPE_PAYMENT_ID"));
				stripe_PaymentTransfer.setStripeChargeId(rs.getString("PMTF_STRIPE_CHARGE_ID"));
				
				stripeTransferList.add(stripe_PaymentTransfer);
			}
		} catch (SQLException ex){		
			throw ex;
		} catch (Exception ex){		
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return stripeTransferList;
	}
}
