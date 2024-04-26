package com.fms.crud;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.Payment;
import com.fms.dto.Transaction;
import com.fms.dto.TransactionSplit;
import com.microsoft.sqlserver.jdbc.SQLServerCallableStatement;
import com.microsoft.sqlserver.jdbc.SQLServerDataTable;


public class TransactionCRUD {
	public TransactionCRUD(){
			
	}
	public static int createTransaction(int			orderCk,
										int 		userCk, 
										int 		customerCk,
										int 		transactionTypeCk,
										int 		accountCk,
										Timestamp	transactionDt,
										String 		transactionDes,
										String 		transactionData,
										Boolean		transactionDeleted,
										String		modifyTranUser
										) throws SQLException{
		int insertedRec = 0;
		int returnCode = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			String sql = "{call FMS_PROC_TRAN_INSERT(?,?,?,?,?,?,?,?,?,?,?,?)}";
			SQLServerCallableStatement statement = (SQLServerCallableStatement) dbConn.prepareCall(sql);	 
			statement.setInt("orderCk", orderCk);
			statement.setInt("userCk", userCk);	
			statement.setInt("customerCk", customerCk);	
			statement.setInt("transactionTypeCk", transactionTypeCk);
			statement.setInt("accountCk", accountCk);
			statement.setTimestamp("transactionDt", transactionDt);		
			statement.setString("transactionDes", transactionDes);
			statement.setString("transactionData", transactionData);
			statement.setBoolean("transactionDeleted", transactionDeleted);
			statement.setString("modifyTranUser", modifyTranUser);
			statement.registerOutParameter("insertedTranRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 
			statement.execute();   
			insertedRec = statement.getInt("insertedTranRec");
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
		if (insertedRec > 0){
			return insertedRec;
		} else
			return insertedRec - returnCode;// When there is an error, the insertedRec = 0 and returnCode > 0. Therefore, this will return a negative error number
	}
	
	public static int createTransactionSplit(int transactionSplitIndex	
			,int transactionCk				
			,int accountCk					
			,Timestamp transactionSplitDt			
			,String transactionSplitName		
			,int transactionSplitQty		
			,BigDecimal transactionSplitPrice		
			,BigDecimal transactionSplitNativeAmt	
			,Boolean transactionSplitDeleted	
			,String modifyUser					
			)throws SQLException{
		int insertedRec = 0;
		int returnCode = 0;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_TRSP_INSERT(?,?,?,?,?,?,?,?,?,?,?,?)}";
			SQLServerCallableStatement statement = (SQLServerCallableStatement) dbConn.prepareCall(sql);	 
			statement.setInt("transactionSplitIndex", transactionSplitIndex);	
			statement.setInt("transactionCk", transactionCk);	
			statement.setInt("accountCk", accountCk);
			statement.setTimestamp("transactionSplitDt", transactionSplitDt);		
			statement.setString("transactionSplitName", transactionSplitName);
			statement.setInt("transactionSplitQty", transactionSplitQty);
			statement.setBigDecimal("transactionSplitPrice", transactionSplitPrice);
			statement.setBigDecimal("transactionSplitNativeAmt", transactionSplitNativeAmt);
			statement.setBoolean("transactionSplitDeleted", transactionSplitDeleted);
			statement.setString("modifyUser", modifyUser);
			statement.registerOutParameter("insertedRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 
			statement.execute();   
			insertedRec = statement.getInt("insertedRec");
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
		
		if (insertedRec > 0){
			return insertedRec;
		} else
			return insertedRec - returnCode;// When there is an error, the insertedRec = 0 and returnCode > 0. Therefore, this will return a negative error number
	}
	public static int createRelation() throws Exception{
		int insertedRec = 0;
		int returnCode = 0;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();	
			
			String sql = "{call FMS_PROC_TRRL_INSERT(?,?)}";
			SQLServerCallableStatement statement = (SQLServerCallableStatement) dbConn.prepareCall(sql);	 
			statement.registerOutParameter("insertedTranRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 
			statement.execute();   
			insertedRec = statement.getInt("insertedTranRec");
			returnCode = statement.getInt("returnCode");
		} catch (SQLException ex){
			throw ex;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		
		if (insertedRec >= 0){
			return insertedRec;
		} else
			return insertedRec - returnCode;
	}
	public static int createTransactionRelation(int relationCk, int transactionCk) throws SQLException{
		int insertedRec = 0;
		int returnCode = 0;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();	

			String sql = "{call FMS_PROC_TRRX_INSERT(?,?,?,?)}";
			SQLServerCallableStatement statement = (SQLServerCallableStatement) dbConn.prepareCall(sql);	
			statement.setInt("relationCk", relationCk);
			statement.setInt("transactionCk", transactionCk);
			statement.registerOutParameter("insertedTranRec", java.sql.Types.INTEGER); 
			statement.registerOutParameter("returnCode", java.sql.Types.INTEGER); 
			statement.execute();   
			insertedRec = statement.getInt("insertedTranRec");
			returnCode = statement.getInt("returnCode");
		} catch (SQLException sqlEx){
			throw sqlEx;
		} catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		if (insertedRec >= 0)
			return insertedRec;
		else
			return insertedRec - returnCode;
	}
	
	public static ArrayList<Transaction> readTransactions(int orderCk, int customerCk, int userCk) throws SQLException, Exception{
		ArrayList<Transaction> transactionList = new ArrayList<>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_TRAN_READ(?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("orderCk", orderCk);
			statement.setInt("customerCk", customerCk);
			statement.setInt("userCk", userCk);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Transaction transaction = new Transaction();
				transaction.setTransactionCk(rs.getInt("TRAN_CK"));
				transaction.setOrderCk(rs.getInt("ORDR_CK"));
				transaction.setCustomerCk(rs.getInt("CUST_CK"));
				transaction.setTransactionTypeCk(rs.getInt("TRTP_CK"));
				transaction.setAccountCk(rs.getInt("ACCT_CK"));
				transaction.setTransactionDt(rs.getTimestamp("TRAN_DT"));
				transaction.setTransactionDesc(rs.getString("TRAN_DESC"));
				transaction.setTransactionData(rs.getString("TRAN_DATA"));
				transaction.setTransactionDeleted(rs.getBoolean("TRAN_DELETED"));
				
				transactionList.add(transaction);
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
		return transactionList;
	}
	public static ArrayList<Transaction> readTransactions_ByTransactionType(int orderCk, int customerCk, /*int userCk,*/ int transactionType) 
											throws SQLException, Exception{
		ArrayList<Transaction> transactionList = new ArrayList<>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_TRAN_READ_BY_TRANSACTIONTYPE(?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("orderCk", orderCk);
			statement.setInt("customerCk", customerCk);
			//statement.setInt("userCk", userCk);
			statement.setInt("transactionType", transactionType);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	Transaction transaction = new Transaction();
				transaction.setTransactionCk(rs.getInt("TRAN_CK"));
				transaction.setOrderCk(rs.getInt("ORDR_CK"));
				transaction.setCustomerCk(rs.getInt("CUST_CK"));
				transaction.setTransactionTypeCk(rs.getInt("TRTP_CK"));
				transaction.setAccountCk(rs.getInt("ACCT_CK"));
				transaction.setTransactionDt(rs.getTimestamp("TRAN_DT"));
				transaction.setTransactionDesc(rs.getString("TRAN_DESC"));
				transaction.setTransactionData(rs.getString("TRAN_DATA"));
				transaction.setTransactionDeleted(rs.getBoolean("TRAN_DELETED"));	
				transactionList.add(transaction);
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
		return transactionList;
	}
	public static int readTransactionRelation(int tranCk) throws SQLException, Exception{
		int relationCk = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_TRRX_READ(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("tranCk", tranCk);		
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	
				relationCk = rs.getInt("TRRL_CK");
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
		return relationCk;
	}
	public static ArrayList<TransactionSplit> readTransactionSplits(int tranCk) throws SQLException, Exception{
		ArrayList<TransactionSplit> transactionSplitList = new ArrayList<>();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_TRSP_READ(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("tranCk", tranCk);		
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	
				TransactionSplit transactionSplit = new TransactionSplit();
				transactionSplit.setTransactionSplitCk(rs.getInt("TRSP_CK"));
				transactionSplit.setTransactionSplitIndex(rs.getInt("TRSP_IDX"));	
				transactionSplit.setTransactionCk(rs.getInt("TRAN_CK"));
				transactionSplit.setAccountCk(rs.getInt("ACCT_CK"));
				transactionSplit.setTransactionSplitDt(rs.getDate("TRSP_DT"));		
				transactionSplit.setTransactionSplitName(rs.getString("TRSP_NAME"));
				transactionSplit.setTransactionSplitQty(rs.getInt("TRSP_QUANTITY"));
				transactionSplit.setTransactionSplitPrice(rs.getBigDecimal("TRSP_PRICE"));
				transactionSplit.setTransactionSplitAmt(rs.getBigDecimal("TRSP_AMOUNT"));
				transactionSplit.setTransactionSplitNativeAmt(rs.getBigDecimal("TRSP_AMOUNT_NATIVE"));
				transactionSplit.setTransactionSplitDeleted(rs.getBoolean("TRSP_DELETED"));
				transactionSplit.setModifyUser(rs.getString("SYS_LAST_UPD_USER"));
				transactionSplitList.add(transactionSplit);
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
		return transactionSplitList;
	}
	public static ArrayList<TransactionSplit> readTransactionSplits_ArtistPayout(String userId, 
														Timestamp dateFrom, 
														Timestamp dateTo, 
														ArrayList<String> paymentStatus) throws SQLException {
		ArrayList<TransactionSplit> transactionSplitList = new ArrayList<>();
		Connection dbConn 						= null;
		SQLServerDataTable paymentStatusTable 	= new SQLServerDataTable(); 
		try{
			dbConn = DBConnection.getConnection();	
			paymentStatusTable.addColumnMetadata("PaymentStatus", java.sql.Types.NVARCHAR);
			for (int i = 0; i < paymentStatus.size(); i++){
				paymentStatusTable.addRow(paymentStatus.get(i));
			}
			//a SQL function must be referenced with its schema name and must be part of the appropriate part of a SELECT statement. 
			//For scalar-valued functions this is something like SELECT dbo.MyLookupFunction(12). 
			//For a table-valued function, SELECT columnA, columnB, columnC FROM dbo.MyTableLookupFunction(12)
			String sql = "SELECT * FROM dbo.FMS_FUNC_TRSP_READ_ARTS_PAYOUT(?,?,?,?)";
			SQLServerCallableStatement statement = (SQLServerCallableStatement) dbConn.prepareCall(sql);	 		
			statement.setString(1, userId);
			statement.setTimestamp(2, dateFrom);
			statement.setTimestamp(3, dateTo);
			statement.setStructured(4, "dbo.PaymentStatusTable", paymentStatusTable);
			//statement.registerOutParameter(1, Types.STRUCT);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	
				TransactionSplit transactionSplit = new TransactionSplit();
				transactionSplit.setTransactionSplitCk(rs.getInt("TRSP_CK"));
				transactionSplit.setTransactionSplitIndex(rs.getInt("TRSP_IDX"));	
				transactionSplit.setTransactionCk(rs.getInt("TRAN_CK"));
				transactionSplit.setAccountCk(rs.getInt("ACCT_CK"));
				transactionSplit.setTransactionSplitDt(rs.getDate("TRSP_DT"));		
				transactionSplit.setTransactionSplitName(rs.getString("TRSP_NAME"));
				transactionSplit.setTransactionSplitQty(rs.getInt("TRSP_QUANTITY"));
				transactionSplit.setTransactionSplitPrice(rs.getBigDecimal("TRSP_PRICE"));
				transactionSplit.setTransactionSplitAmt(rs.getBigDecimal("TRSP_AMOUNT"));
				transactionSplit.setTransactionSplitNativeAmt(rs.getBigDecimal("TRSP_AMOUNT_NATIVE"));
				transactionSplit.setTransactionSplitDeleted(rs.getBoolean("TRSP_DELETED"));
				transactionSplit.setModifyUser(rs.getString("SYS_LAST_UPD_USER"));
				transactionSplitList.add(transactionSplit);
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
		return transactionSplitList;
	}
}
