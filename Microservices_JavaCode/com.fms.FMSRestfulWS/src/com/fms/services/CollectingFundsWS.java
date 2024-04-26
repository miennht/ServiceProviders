package com.fms.services;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

import com.braintreegateway.Transaction;
import com.braintreegateway.Transaction.Status;
import com.fms.crud.CustomerCRUD;
import com.fms.crud.OrderCRUD;
import com.fms.crud.PaymentCRUD;
import com.fms.crud.TransactionCRUD;
import com.fms.crud.UserCRUD;
import com.fms.dto.Customer;
import com.fms.dto.Payment;
import com.fms.dto.User;
import com.fms.utility.BrainTree;
import com.fms.utility.Utilities;
/*
 * Created by: mien.nguyen on 02/01/2021.
 * Description:
 	Get all the transactions that are "Submitted for Settlement" (This includes both "Invoice" and "Refund" transaction type)
	For each "Submitted for Settlement" transactionId in the list
		Query against BrainTree, checking status for the relevant BrainTree transactionId
			If BrainTree transaction status == "Settled"
				. Updated Order, Payment table, FMS payment transaction to "Settled"
				. Insert a record to TRAN table, saying "Payment" for the relevant transactionId --> relevant orderCk (orderCk, paymentTransactionId is missing in Transaction table)
				  Save the TRAN_CK for later use
				. Insert two records in TRAN_SPLIT table saying "Undeposited Funds" and "Account Receivable"
				. Insert a record to TRRX table which is conjuncted with the TRAN_CK above 
*/
public class CollectingFundsWS {
	private static String SUBMITTED_FOR_SETTLEMENT_TRANSACTION_STATUS = "SUBMITTED_FOR_SETTLEMENT";
	private static String SETTLED_TRANSACTION_STATUS = "SETTLED";
	private static String ORDER_COMMENTS = "Braintree update. Transaction has been changed to Settled.";
	
	private static final int TRANS_TYPE_ID_PAYMENT = 3;
	private static final int ACCOUNT_CK_RECEIVABLE = 2;
	private static final int ACCOUNT_CK_UNDEPOSITED_FUNDS = 3;

	private static final String TRANS_DESC = "Payment";
	private static final String TRANS_DATA = "Payment";
	private static final String TRANS_SPLIT0_DESC = "Undeposited Fund";
	private static final String TRANS_SPLIT1_DESC = "Account Receivable";

	private static final String TRANS_MODIFY_USER = "System";
	
	public static void main(String[] args){
		System.out.println("Hello Mien, having a good day?");
		collectFunds(SUBMITTED_FOR_SETTLEMENT_TRANSACTION_STATUS);
	}
	private static void collectFunds(String transactionStatus){
		//Get all the transactions that are "Submitted for Settlement", for ALL orders, ALL users
		ArrayList<Payment> payments = new ArrayList<Payment>();
		payments = readPayments(transactionStatus);
		//Payment payment = payments.get(3);//For Testing
		for (Payment payment: payments){
		
			String oldBraintreeTransactionId = payment.getBrainTreeTransactionId();
			BigDecimal oldBraintreePaymentAmt = payment.getBrainTreePaymentAmount();
			
			Transaction braintreeTransaction = BrainTree.getTransaction(oldBraintreeTransactionId);
			Status newBraintreeTransactionStatus = braintreeTransaction.getStatus();
			String newBraintreeTransactionStatusStr = newBraintreeTransactionStatus.toString();	
			if (newBraintreeTransactionStatusStr==SETTLED_TRANSACTION_STATUS){
				int insertedPaymentTranCk = 0;
				int orderCk = payment.getOrderCk();
				int custCk = payment.getCustomerCk();	
				int userCk = readUser(custCk).getUserCk();
				
				Timestamp sqlTransactionDate 	= new Timestamp(Utilities.CURRENT_JAVA_DT.getTime());			
				try {
					//1. Update Order, Payment
					int updatedRec = OrderCRUD.updateOrderWithTractionId(oldBraintreeTransactionId, 
																		oldBraintreePaymentAmt, 
																		newBraintreeTransactionStatusStr, 
																		null, 
																		ORDER_COMMENTS);
					//2. Insert Tran record
					insertedPaymentTranCk = TransactionCRUD.createTransaction(orderCk,
												userCk,
												custCk,
												TRANS_TYPE_ID_PAYMENT,//3=Payment
												ACCOUNT_CK_UNDEPOSITED_FUNDS,//Note 3/21/2021: The account in the Transaction reflects the transaction type, it should be the Undeposited Funds//ACCOUNT_CK_RECEIVABLE,//2=AccountReceivable
												sqlTransactionDate,
												TRANS_DESC,
												TRANS_DATA,
												false,
												TRANS_MODIFY_USER);
					System.out.println("insertedPaymentTranCk: " + insertedPaymentTranCk);
					//3. Insert Transplit records
					int insertedTransSplitCk0 = TransactionCRUD.createTransactionSplit(0,
												insertedPaymentTranCk,//TransactionCk
												ACCOUNT_CK_UNDEPOSITED_FUNDS,//3(Undeposited Fund)
						                        sqlTransactionDate,
						                        TRANS_SPLIT0_DESC,//"Undeposited Fund"
						                        1,
						                        oldBraintreePaymentAmt,
						                        oldBraintreePaymentAmt,
						                        false,
						                        TRANS_MODIFY_USER);

					int insertedTransSplitCk1 = TransactionCRUD.createTransactionSplit(1,
												insertedPaymentTranCk,//TransactionCk
						                        ACCOUNT_CK_RECEIVABLE,//2(Account Receivable)
						                        sqlTransactionDate,
						                        TRANS_SPLIT1_DESC,//"Account Receivable”
						                        1,
						                        oldBraintreePaymentAmt.negate(),
						                        oldBraintreePaymentAmt.negate(),
						                        false,
						                        TRANS_MODIFY_USER);
					//4. a record to TRRX table
					int relationCk = 0;
					int insertedTransactionRelation = 0;
					if (readTransaction(orderCk, custCk, userCk)!=null){
						int invoiceTranCk = readTransaction(orderCk, custCk, userCk).getTransactionCk();
						System.out.println("invoiceTranCk: " + invoiceTranCk);
						relationCk = readTransactionRelation(invoiceTranCk);
						System.out.println("relationCk: " + relationCk);
						if(relationCk<0){//There was NOT a relation established before
							relationCk = TransactionCRUD.createRelation();
							System.out.println("relationCk: " + relationCk);
						}
						insertedTransactionRelation = TransactionCRUD.createTransactionRelation(relationCk, insertedPaymentTranCk);
						System.out.println("insertedTransactionRelation: " + insertedTransactionRelation);
					}
				
				} catch (SQLException e) {
					e.printStackTrace();
				} catch (Exception e) {
					e.printStackTrace();
				}
				
			}	

		}
		
	}
	
	private static ArrayList<Payment> readPayments(String paymentTransStatus){
		ArrayList<Payment> paymentList = new ArrayList<Payment>();
		try {
			paymentList = PaymentCRUD.readPayments(paymentTransStatus);
		} catch (SQLException e) {
			paymentList = null;
			e.printStackTrace();
		} catch (Exception e) {
			paymentList = null;
			e.printStackTrace();
		}
		return paymentList;
	}
	private static User readUser(int customerCk){
		User user = new User();
		try {
			Customer customer = CustomerCRUD.readCustomer(customerCk);
			user = UserCRUD.readUser(customer.getUserId());
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return user;
	}
	private static com.fms.dto.Transaction readTransaction(int orderCk, int customerCk, int userCk){
		ArrayList<com.fms.dto.Transaction> transactions = new ArrayList<>();
		com.fms.dto.Transaction transaction = null;
		try{
			transactions = TransactionCRUD.readTransactions(orderCk, customerCk, userCk);
			if (!transactions.isEmpty()){
				transaction = transactions.get(0);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return transaction;	
	}
	private static int readTransactionRelation(int transactionCk){
		int relationCk = 0;
		try {
			relationCk = TransactionCRUD.readTransactionRelation(transactionCk);
		} catch (SQLException e) {
			
			e.printStackTrace();
		} catch (Exception e) {
			
			e.printStackTrace();
		}
		return relationCk;
	}
}
