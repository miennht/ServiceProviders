package com.fms.crud;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.Stripe_PaymentMethod;

public class Stripe_PaymentMethodCRUD {
	public Stripe_PaymentMethodCRUD(){
		
	}
	public static int createPaymentMethod(int custCk, String stripeAccountId, String stripeAccountType, String stripeAccountCapabilities_CardPayments, String stripeAccountCapabilities_Transfers,
			String paymentOption, String bankAccountType, String bankName, String routingNo, String accountNo, String modifyUser)throws SQLException, Exception{
		int returnRec = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			String sql = "{call FMS_PROC_PMMT_INSERT(?,?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("custCk", custCk);
			statement.setString("stripeAccountId", stripeAccountId);
			statement.setString("stripeAccountType", stripeAccountType);
			statement.setString("stripeAccountCapabilities_CardPayments", stripeAccountCapabilities_CardPayments);
			statement.setString("stripeAccountCapabilities_Transfers", stripeAccountCapabilities_Transfers);
			statement.setString("paymentOption", paymentOption);
			statement.setString("bankAccountType", bankAccountType);
			statement.setString("bankName", bankName);
			statement.setString("routingNo", routingNo);
			statement.setString("accountNo", accountNo);
			statement.setString("modifyUser", modifyUser);
			statement.registerOutParameter("insertedRec", java.sql.Types.INTEGER); 
			statement.execute();   
			returnRec = statement.getInt("insertedRec");
		} catch (SQLException ex){		
			throw ex;
		} catch (Exception e) {
			throw e;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return returnRec;
	}
	public static int updatePaymentMethod(int custCk, String stripeAccountId, String stripeAccountType, String stripeAccountCapabilities_CardPayments, String stripeAccountCapabilities_Transfers,
			String paymentOption, String bankAccountType, String bankName, String routingNo, String accountNo, String modifyUser)throws SQLException, Exception{
		int returnRec = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			String sql = "{call FMS_PROC_PMMT_UPDATE(?,?,?,?,?,?,?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("custCk", custCk);
			statement.setString("stripeAccountId", stripeAccountId);
			statement.setString("stripeAccountType", stripeAccountType);
			statement.setString("stripeAccountCapabilities_CardPayments", stripeAccountCapabilities_CardPayments);
			statement.setString("stripeAccountCapabilities_Transfers", stripeAccountCapabilities_Transfers);
			statement.setString("paymentOption", paymentOption);
			statement.setString("bankAccountType", bankAccountType);
			statement.setString("bankName", bankName);
			statement.setString("routingNo", routingNo);
			statement.setString("accountNo", accountNo);
			statement.setString("modifyUser", modifyUser);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	
				System.out.println("Customer Ck: " + rs.getInt("ck"));
				returnRec = rs.getInt("ck");
			} 
		} catch (SQLException ex){		
			throw ex;
		} catch (Exception e) {
			throw e;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return returnRec;
	}
	public static boolean isPaymentMethodExist(int customerCk) throws SQLException, Exception {
		boolean isPaymentMethodDuplicate = false;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();

			Statement stm = dbConn.createStatement();
			String query = "SELECT * FROM CMC_PMMT_PAYMENT_METHOD WHERE CUST_CK = " + "'" + customerCk + "'";
			ResultSet rs = stm.executeQuery(query);
			while (rs.next()){
				isPaymentMethodDuplicate = true;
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
		return isPaymentMethodDuplicate;
	}
	public static ArrayList<Stripe_PaymentMethod> readPaymentMethods(int customerCk) throws SQLException, Exception{
		ArrayList<Stripe_PaymentMethod> paymentMethodList = new ArrayList<Stripe_PaymentMethod>();
		Connection dbConn = null;
		try{			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_PMMT_READ_BY_CUSTOMERCK(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("customerCk", customerCk);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Stripe_PaymentMethod paymentMethod = new Stripe_PaymentMethod();
				paymentMethod.setPaymentMethodCk(rs.getInt("PMMT_CK"));
				paymentMethod.setCustomerCk(rs.getInt("CUST_CK"));
				paymentMethod.setStripeAccountId(rs.getString("PMMT_STRIPE_ACCOUNT_ID"));
				paymentMethod.setStripeAccountType(rs.getString("PMMT_STRIPE_ACCOUNT_TYPE"));
				paymentMethod.setStripeAccountCapabilities_CardPayments(rs.getBoolean("PMMT_STRIPE_ACCOUNT_CAPABILITIES_CARDPAYMENTS"));
				paymentMethod.setStripeAccountCapabilities_Transfers(rs.getBoolean("PMMT_STRIPE_ACCOUNT_CAPABILITIES_TRANSFERS"));
				paymentMethod.setPaymentOption(rs.getString("PMMT_PAYMENT_OPTION"));
				paymentMethod.setAccountType(rs.getString("PMMT_ACCOUNT_TYPE"));
				paymentMethod.setBankName(rs.getString("PMMT_BANK_NAME"));
				paymentMethod.setRoutingNo(rs.getString("PMMT_ROUTING_NO"));
				paymentMethod.setBankAccountNo(rs.getString("PMMT_ACCOUNT_NO"));
				
				paymentMethodList.add(paymentMethod);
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
		return paymentMethodList;
	}
}
