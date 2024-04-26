package com.fms.jersey;

import java.sql.SQLException;
import java.util.ArrayList;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import org.json.JSONObject;

import com.fms.crud.CustomerCRUD;
import com.fms.crud.PaymentCRUD;
import com.fms.crud.Stripe_PaymentMethodCRUD;
import com.fms.dto.Payment;
import com.fms.dto.Stripe_PaymentMethod;
import com.fms.utility.Utilities;
import com.google.gson.Gson;

@Path("/paymentmethod")
public class Stripe_PaymentMethodWS {

	@POST
	@Path("/createpaymentmethod/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
    public String newPaymentMethod(@PathParam("PostData") String postData){								
		String 		respond 		= null;	
	    JSONObject 	jsonObj			= null;
	    int 		returnCode 		= 0;
		int 		customerCk 		= 0;
		String		stripeAccountId = null;
		String 		stripeAccountType= null;
        String 		stripeAccountCapabilities_CardPayments = null;
        String 		stripeAccountCapabilities_Transfers = null;
		String		paymentOption	= null;			
		String		bankAccountType	= null;
		String		bankName		= null;
		String		routingNo		= null;
		String 		accountNo		= null;
		String 		modifyUser		= null;
		System.out.println("Inside Stripe_PaymentMethodWS, newPaymentMethod");
		try {
			jsonObj 		= new JSONObject(postData);
			customerCk 		= jsonObj.getInt("custCk");
			stripeAccountId = jsonObj.getString("stripeAccountId");
			stripeAccountType = jsonObj.getString("stripeAccountType");
			stripeAccountCapabilities_CardPayments = jsonObj.getString("stripeAccountCapabilities_CardPayments");
			stripeAccountCapabilities_Transfers = jsonObj.getString("stripeAccountCapabilities_Transfers");
			paymentOption	= jsonObj.getString("paymentOption");	
			bankAccountType	= jsonObj.getString("bankAccountType");
			bankName		= jsonObj.getString("bankName");
			routingNo		= jsonObj.getString("routingNo");
			accountNo		= jsonObj.getString("accountNo");
			modifyUser		= jsonObj.getString("modifyUser");
			
			returnCode = createPaymentMethod(customerCk, stripeAccountId, stripeAccountType, stripeAccountCapabilities_CardPayments, stripeAccountCapabilities_Transfers,
											paymentOption, bankAccountType, bankName, routingNo, accountNo, modifyUser);	
			if (returnCode >= 0) {
				respond = Utilities.constructJSON("register", true, returnCode);
			}else if (returnCode == -10) {
				respond = Utilities.constructJSON("register", false, "Error occured, please contact Administration!");
			}
		
		} catch (Exception e) {
			e.printStackTrace();
		}	
		return respond;
	}
	
	@GET
	@Path("/getpaymentmethods")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/paymentmethod/getpaymentmethods?customerCk=9168
    public String getPaymentMethod(@QueryParam("customerCk")	int customerCk) {
		String paymentMethods = null;
		try{
			ArrayList<Stripe_PaymentMethod> paymentMethodList = readPaymentMethods(customerCk);
			Gson gson 	= new Gson();
			paymentMethods 	= gson.toJson(paymentMethodList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		return paymentMethods;
	}
	
	private static int createPaymentMethod(int custCk, String stripeAccountId, String stripeAccountType, String stripeAccountCapabilities_CardPayments, String stripeAccountCapabilities_Transfers,
									String paymentOption, String bankAccountType, String bankName, String routingNo, String accountNo, String modifyUser){
		int result = -10;
		if(!isPaymentMethodExist(custCk)){
			try{
				int insertedRec = Stripe_PaymentMethodCRUD.createPaymentMethod(custCk, stripeAccountId, stripeAccountType, stripeAccountCapabilities_CardPayments, stripeAccountCapabilities_Transfers, paymentOption, bankAccountType, bankName, routingNo, accountNo, modifyUser);
				if (insertedRec > 0 ){
					result = insertedRec;
				}
			}catch (Exception e){
				e.printStackTrace();
			}
		}else {
			try {
				int updatedRec = Stripe_PaymentMethodCRUD.updatePaymentMethod(custCk, stripeAccountId, stripeAccountType, stripeAccountCapabilities_CardPayments, stripeAccountCapabilities_Transfers, paymentOption, bankAccountType, bankName, routingNo, accountNo, modifyUser);
				if (updatedRec >= 0 ){
					result = updatedRec;
				}
			}catch (Exception e){
				e.printStackTrace();
			}
		}
		return result;
	}
	
	private static boolean isPaymentMethodExist(int custCk){
		boolean status = false;
		if(Utilities.isNotNull(String.valueOf(custCk))){
			try{
				status = Stripe_PaymentMethodCRUD.isPaymentMethodExist(custCk);
			}catch(Exception e){
				e.printStackTrace();
			}
		}

		return status;
	}
	private ArrayList<Stripe_PaymentMethod> readPaymentMethods(int customerCk){
		ArrayList<Stripe_PaymentMethod> paymentMethodList = null;		
		try {
			paymentMethodList = Stripe_PaymentMethodCRUD.readPaymentMethods(customerCk);
		} catch (SQLException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return paymentMethodList;
	}
}
