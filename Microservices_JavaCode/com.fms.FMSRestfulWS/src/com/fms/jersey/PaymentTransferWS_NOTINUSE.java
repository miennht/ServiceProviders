package com.fms.jersey;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import org.json.JSONObject;

import com.fms.crud.Stripe_PaymentMethodCRUD;
import com.fms.crud.Stripe_PaymentTransferCRUD;
import com.fms.utility.Utilities;

@Path("/paymenttransfer")
public class PaymentTransferWS_NOTINUSE {
	/*
	@POST
	@Path("/createpaymenttransfer/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
    public String newPaymentTransfer(@PathParam("PostData") String postData){								
		String 		respond 		= null;	
	    JSONObject 	jsonObj			= null;
	    int 		returnCode 		= 0;
	    String		transferGroup	= null;
	    int			paymentIndex	= 0;
		String		stripeTransferId= null;
		String		stripeAccountId = null;
		String		stripePaymentId = null;		
		String		stripeChargeId 	= null;	
		String 		modifyUser		= null;
		System.out.println("Inside Register, newPaymentMethod, postData: " + postData);
		try {
			jsonObj 		= new JSONObject(postData);
			transferGroup	= jsonObj.getString("transferGroup");
			paymentIndex	= jsonObj.getInt("paymentIndex");
			stripeTransferId= jsonObj.getString("stripeTransferId");
			stripeAccountId = jsonObj.getString("stripeAccountId");
			stripePaymentId	= jsonObj.getString("stripePaymentId");	
			stripeChargeId	= jsonObj.getString("stripeChargeId");	
			modifyUser		= jsonObj.getString("modifyUser");
			returnCode = createPaymentTransfer(transferGroup, paymentIndex, stripeTransferId, stripeAccountId, stripePaymentId, stripeChargeId, modifyUser);	
			if (returnCode >= 0) {
				respond = Utility.constructJSON("register", true, returnCode);
			}else if (returnCode == -10) {
				respond = Utility.constructJSON("register", false, "Error occured, please contact Administration!");
			}
		
		} catch (Exception e) {
			e.printStackTrace();
		}	
		return respond;
	}
	
	private static int createPaymentTransfer(String transferGroup, int paymentIndex, String stripeTransferId, String stripeAccountId, String stripePaymentId, String stripeChargeId, String modifyUser){
		int result = -10;
		try{
			int insertedRec = Stripe_PaymentTransferCRUD.createPaymentTransfer(transferGroup, paymentIndex, stripeTransferId, stripeAccountId, stripePaymentId, stripeChargeId, modifyUser);
			if (insertedRec > 0 ){
				result = insertedRec;
			}
		}catch (Exception e){
			e.printStackTrace();
		}
		return result;
	}
	*/
}
