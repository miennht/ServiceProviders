package com.fms.utility;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import com.fms.crud.Stripe_PaymentRefundTransferReversalCRUD;
import com.fms.crud.Stripe_PaymentTransferCRUD;
import com.stripe.exception.StripeException;
import com.stripe.model.Account;
import com.stripe.model.AccountCollection;
import com.stripe.model.AccountLink;
import com.stripe.model.BankAccount;
import com.stripe.model.Capability;
import com.stripe.model.Charge;
import com.stripe.model.ChargeCollection;
import com.stripe.model.Customer;
import com.stripe.model.ExternalAccount;
import com.stripe.model.ExternalAccountCollection;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.model.Token;
import com.stripe.model.Transfer;
import com.stripe.model.TransferReversal;
import com.stripe.net.RequestOptions;
import com.stripe.param.AccountCreateParams;
import com.stripe.param.AccountLinkCreateParams;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.TransferCreateParams;

public class Stripe {
	public static final String STRIPE_COUNTRY = "US"; 
	public static final String STRIPE_CURRENCY = "usd"; 
	public static final String STRIPE_ACCOUNT_LINK_REFRESH_URL = "https://example.com/reauth"; 
	public static final String STRIPE_ACCOUNT_LINK_RETURN_URL = "https://example.com/return"; //The return page when the therapist finishes his stripe connect account registration
	public static final String STRIPE_PAYMENT_METHOD_DEFAULT = "pm_card_visa"; 
	// Remember to include the library stripe-java-20.50.0.jar in WEB-INF/lib folder as it needs it at runtime.
	// Set your secret key. Remember to switch to your live secret key in production.
	// See your keys here: https://dashboard.stripe.com/apikeys
	
	public Stripe(){
		com.stripe.Stripe.apiKey = "sk_test_51IsdQkK3GIdAPzMtje7MOb8L0XoEkJTEZv8w93QO8YB692qeMQHKyvIQWj3SPdeLD2jBExg5Qh5JzLgqyOdhvTGN005h7q7lb6";
	}
	//Mien note 12/21/2023: the CardPayments and Transfers capabilities were requested. 
	//However, the connected account owner must fulfill the list of "requirements" in the on-boarding process for these capabilities to be activated.
	public Account createAccount_Express(String country, String email){						
		AccountCreateParams params =
				  AccountCreateParams.builder()
				  	.setType(AccountCreateParams.Type.EXPRESS)
				    .setCountry(country)			    
				    .setEmail(email)
				    .setCapabilities(
				      AccountCreateParams.Capabilities.builder()
				        .setCardPayments(
				          AccountCreateParams.Capabilities.CardPayments.builder()
				            .setRequested(true)
				            .build())
				        .setTransfers(
				          AccountCreateParams.Capabilities.Transfers.builder()
				            .setRequested(true)
				            .build())
				        .build())
				    .build();
		
		Account account = null;
		try {
			account = Account.create(params);
		} catch (StripeException e) {
			e.printStackTrace();
		}
		
		return account;
	}
	public Account updateAccount_Express(String accountId, String country, String email){
		Account account = null;
		//Account updatedAccount = null;
		try {
			account = Account.retrieve(accountId);
			//Map<String, Object> metadata = new HashMap<>();
			//metadata.put("country", country);// You can not update an Account's country after creation. If you created an account in the wrong country, then you will have to recreate a new account instead.
			//metadata.put("email", email);		
			//updatedAccount = account.update(metadata);
		} catch (StripeException e) {		
			e.printStackTrace();
		}
		return account;//updatedAccount;
	}
	public Boolean isAccountExist(String email){
		//Mien Note 5/28/2021: Stripe doesn't allow to search for an account by email, check in FMS database to see if the account with email exist
		//NOTE: Within the payout concept in Stripe, 
		//An Account is an object to represent a user that your platform pay out to. An account can have an External Account (a bank account, or in some cases, a debit card) attached. 
		//A Customer is an object you can save a Credit Credit, Bank Account, Bitcoin Receiver, etc to and then charge / take payment from.
		//customers represent where the money is charged, connected accounts are where the money is paid out. Therefore, customer is the FMS owner, connected accounts are the Therapists
		//There may not be an association between a customer and connected accounts
		Map<String, Object> params = new HashMap<>();
		params.put("limit", 3);

		try {
			AccountCollection accounts = Account.list(params);
		} catch (StripeException e) {
			e.printStackTrace();
		}
		return null;
	}
	public Boolean isCustomerExist(String email){
		//Mien Note 5/28/2021: Stripe allows to have more than one customer associate to one email		
		Map<String, Object> options = new HashMap<>();
		options.put("email", email);
		List<Customer> customers = null;
		try {
			customers = Customer.list(options).getData();
		} catch (StripeException e) {
			e.printStackTrace();
		}

		if (customers.size() > 0) {
		    //Customer customer = customers.get(0);	   
		    return true;
		} else {
			return false;
		}
	}
	
	public AccountLink createAccountLink_Onboarding(String accountId){
		AccountLinkCreateParams params =
		  AccountLinkCreateParams.builder()
		    .setAccount(accountId)
		    .setRefreshUrl(STRIPE_ACCOUNT_LINK_REFRESH_URL)
		    .setReturnUrl(STRIPE_ACCOUNT_LINK_RETURN_URL)
		    .setType(AccountLinkCreateParams.Type.ACCOUNT_ONBOARDING)
		    .build();

		AccountLink accountLink = null;
		try {
			accountLink = AccountLink.create(params);
		} catch (StripeException e) {
			e.printStackTrace();
		}
		return accountLink;
	}
	public String createExternalAccount_BankAccount(String accountId, String customerFullName, String bankName, String routingNo, String accountNo){
		String response = null;
		BankAccount returnBankAccount = null;
		
		// Not recommended: setting global API key state
		//com.stripe.Stripe.apiKey = "sk_test_51IsdQkK3GIdAPzMtje7MOb8L0XoEkJTEZv8w93QO8YB692qeMQHKyvIQWj3SPdeLD2jBExg5Qh5JzLgqyOdhvTGN005h7q7lb6";
		
		Map<String, Object> bankAccount = new HashMap<>();
		bankAccount.put("country", STRIPE_COUNTRY);
		bankAccount.put("currency", STRIPE_CURRENCY);
		bankAccount.put("account_holder_name", customerFullName);
		bankAccount.put("account_holder_type", "individual");
		//bankAccount.put("bank_name", bankName);
		bankAccount.put("routing_number", routingNo);
		bankAccount.put("account_number", accountNo);
		
		Map<String, Object> tokenParams = new HashMap<>();
		tokenParams.put("bank_account", bankAccount);
		Token token = null;
		try {
			token = Token.create(tokenParams);
			if(token!=null){
				Map<String, Object> bankAccountParams = new HashMap<>();
				bankAccountParams.put("external_account", token.getId());
				Account account = Account.retrieve(accountId);
				System.out.println("Inside Stripe, createExternalAccount_BankAccount, account: " + account);
				returnBankAccount = (BankAccount) account
								    .getExternalAccounts()
								    .create(bankAccountParams);

				System.out.println("Inside Stripe, createExternalAccount_BankAccount, returnBankAccount: " + returnBankAccount);
				response = Utilities.constructJSON("create_external_account", true, returnBankAccount.getId());
			} else {
				response = Utilities.constructJSON("create_external_account", false, "Error when creating Stripe bank token, please contact Administrator!");
			}
		} catch (StripeException e) {
			response = Utilities.constructJSON("create_external_account", false, e.getMessage());
			e.printStackTrace();
		}
		return response;
	}
	/*
	public String updateExternalAccount_BankAccount(String accountId, String customerFullName, String bankName, String routingNo, String accountNo){
		String response = null;

		Account account;
		try {
			account = Account.retrieve(accountId);
		
			System.out.println("Inside Stripe, createExternalAccount_BankAccount, account: " + account);
			Map<String, Object> params = new HashMap<>();
			params.put("object", "bank_account");
			params.put("limit", 3);
	
			ExternalAccountCollection bankAccounts = account.getExternalAccounts().list(params);
			List<ExternalAccount> listBankAccounts = bankAccounts.getData();
			ExternalAccount	oldBankAccount = listBankAccounts.get(0);
			
			Map<String, Object> newBankAccount = new HashMap<>();
			newBankAccount.put("country", STRIPE_COUNTRY);
			newBankAccount.put("currency", STRIPE_CURRENCY);
			newBankAccount.put("account_holder_name", customerFullName);
			newBankAccount.put("account_holder_type", "individual");
			//bankAccount.put("bank_name", bankName);
			newBankAccount.put("routing_number", routingNo);
			newBankAccount.put("account_number", accountNo);
			
			//Mien Note 9/26/2022: From Stripe: Only allow updates for the metadata, account holder name, account holder type of a bank account belonging to a Custom account, 
			//and optionally sets it as the default for its currency. Other bank account details are not editable by design.
			Map<String, Object> newBankAccountParams = new HashMap<>();
			newBankAccountParams.put("metadata", newBankAccount);
			
			BankAccount updatedAccountBankAccount = (BankAccount) oldBankAccount.update(newBankAccountParams); //Mien note 9/26/2022: Throw error code: oauth_not_supported
			System.out.println("Inside Stripe, createExternalAccount_BankAccount, updatedAccountBankAccount: " + updatedAccountBankAccount);
			response = Utility.constructJSON("create_external_account", true, updatedAccountBankAccount.getId());

		} catch (StripeException e) {
			response = Utility.constructJSON("create_external_account", false, e.getMessage());
			e.printStackTrace();
		}
		return response;
	}
	*/
	
	public String deleteAndCreateExternalAccount_BankAccount(String accountId, String customerFullName, String bankName, String routingNo, String accountNo){
		String response = null;
		BankAccount returnBankAccount = null;
		
		com.stripe.Stripe.apiKey = Utilities.STRIPE_APIKEY;

		Account account;
		try {
			account = Account.retrieve(accountId);
		
			System.out.println("Inside Stripe, deleteAndCreateExternalAccount_BankAccount, stripeAccount: " + account);
			
			//Retrieve and delete the old bank account
			Map<String, Object> params = new HashMap<>();
			params.put("object", "bank_account");
			params.put("limit", 3);
			ExternalAccountCollection bankAccounts = account.getExternalAccounts().list(params);
			List<ExternalAccount> listBankAccounts = bankAccounts.getData();
			ExternalAccount	oldBankAccount = listBankAccounts.get(0);
			System.out.println("Inside Stripe, deleteAndCreateExternalAccount_BankAccount, oldBankAccount: " + oldBankAccount);
			Map<String, Object> param1 = new HashMap<>();
			param1.put("default_for_currency", false);

			BankAccount updatedOldBankAccount = (BankAccount) oldBankAccount.update(param1);//Mien 09302022: System throws permission error
			updatedOldBankAccount.delete();
			
			//Create new bank account
			Map<String, Object> newBankAccountParams = new HashMap<>();
			newBankAccountParams.put("country", STRIPE_COUNTRY);
			newBankAccountParams.put("currency", STRIPE_CURRENCY);
			newBankAccountParams.put("default_for_currency", true);
			newBankAccountParams.put("account_holder_name", customerFullName);
			newBankAccountParams.put("account_holder_type", "individual");
			//bankAccount.put("bank_name", bankName);
			newBankAccountParams.put("routing_number", routingNo);
			newBankAccountParams.put("account_number", accountNo);
						
			Map<String, Object> tokenParams = new HashMap<>();
			tokenParams.put("bank_account", newBankAccountParams);
			Token token = null;
			token = Token.create(tokenParams);
			if(token!=null){
				Map<String, Object> bankAccountParams = new HashMap<>();
				bankAccountParams.put("external_account", token.getId());
				System.out.println("Inside Stripe, deleteAndCreateExternalAccount_BankAccount, account: " + account);
				returnBankAccount = (BankAccount) account
								    .getExternalAccounts()
								    .create(bankAccountParams);
				System.out.println("Inside Stripe, deleteAndCreateExternalAccount_BankAccount, returnBankAccount: " + returnBankAccount);
				
				oldBankAccount.delete();
				response = Utilities.constructJSON("create_external_account", true, returnBankAccount.getId());
			} else {
				response = Utilities.constructJSON("create_external_account", false, "Error when creating Stripe bank token, please contact Administrator!");
			}
		} catch (StripeException e) {
			response = Utilities.constructJSON("create_external_account", false, e.getMessage());
			e.printStackTrace();
		}
		return response;
	}
	
	public Account readAccount(String accountId){
		Account account = null;
		try {
			account = Account.retrieve(accountId);
		} catch (StripeException e) {
			e.printStackTrace();
		}
		return account;
	}
	public String readAccountCapabilities_CardPayments_Status(String accountId){
		Account account = null;
		Capability capability = null;
		String status = null;
		try {
			account = Account.retrieve(accountId);
			capability = account.capabilities().retrieve("card_payments");
			status = capability.getStatus();
		} catch (StripeException e) {
			e.printStackTrace();
		}
		return status;
	}
	public String readAccountCapabilities_Transfers_Status(String accountId){
		Account account = null;
		Capability capability = null;
		String status = null;
		try {
			account = Account.retrieve(accountId);
			capability = account.capabilities().retrieve("transfers");
			status = capability.getStatus();
		} catch (StripeException e) {
			e.printStackTrace();
		}
		return status;
	}
	public HashMap<Boolean, String> createChargesTransfer_SeparateChargesTransfers(String 	paymentMethodType,
														String		currency,
														BigDecimal	chargeAmount,
														String		sourceTransaction,
														int			chargeIndex,
														String 		transferGroup,
														BigDecimal	artistFee,
														String		artistConnectAccountId,
														int			artistFeeIndex,
														BigDecimal	generalIncome,
														String		generalIncomeConnectAccountId,
														int			generalIncomeIndex,
														BigDecimal	tax,
														String		taxConnectAccountId,
														int			taxIndex){
		HashMap<Boolean, String> retVal = new HashMap<Boolean, String>();
		
		long times100ChargeAmount 		= chargeAmount.multiply(new BigDecimal("100")).longValue();
		long times100ArtistFee 			= artistFee.multiply(new BigDecimal("100")).longValue();
		long times100GeneralIncome 		= generalIncome.multiply(new BigDecimal("100")).longValue();
		long times100Tax 				= tax.multiply(new BigDecimal("100")).longValue();
		
		try {
			PaymentIntentCreateParams params =
			  PaymentIntentCreateParams.builder()
			    .addPaymentMethodType(paymentMethodType)
			    .setAmount(times100ChargeAmount)
			    .setCurrency(currency)
			    .setTransferGroup(transferGroup)
			    .build();
	
		
			PaymentIntent paymentIntent = PaymentIntent.create(params);
			//Confirm the paymentIntent for stripe to create the charges
			Map<String, Object> paymentMethodParams = new HashMap<>();
			paymentMethodParams.put("payment_method", STRIPE_PAYMENT_METHOD_DEFAULT);
			PaymentIntent updatedPaymentIntent = paymentIntent.confirm(paymentMethodParams);
			
			ChargeCollection charges = updatedPaymentIntent.getCharges();
			String stripeChargeId = charges.getData().get(0).getId();
			String stripeChargeTransferId = charges.getData().get(0).getTransfer();
			String stripeChargeDestinationAcct = charges.getData().get(0).getDestination();
			BigDecimal stripeChargeAmount = new BigDecimal (charges.getData().get(0).getAmount());
			String stripeChargeCurrency = charges.getData().get(0).getCurrency();
			String stripeChargeBalanceTransaction = charges.getData().get(0).getBalanceTransaction();
			String stripeChargeStatus = charges.getData().get(0).getStatus();
			String stripeChargeDesc = charges.getData().get(0).getDescription();
			//Save the charge to FMS
			Stripe_PaymentTransferCRUD.createPaymentTransfer(transferGroup, 
														chargeIndex, 
														stripeChargeTransferId,//null,
														stripeChargeDestinationAcct,//null, 
														paymentIntent.getId(),//When it is the charge (chargeIndex = 0), paymentIntent (pi_xxx) is stored in this paymentId field. For other chargeIndexes, payment will be stored in this paymentId field
														stripeChargeId,
														stripeChargeAmount,
														stripeChargeCurrency,
														stripeChargeBalanceTransaction,
														stripeChargeStatus,
														stripeChargeDesc,
														Utilities.SYSTEM_USER);
			
			
			TransferCreateParams transferParams_ArtistFee =
					  TransferCreateParams.builder()
					    .setAmount(times100ArtistFee)
					    .setCurrency(currency)
					    .setDestination(artistConnectAccountId)
					    .setTransferGroup(transferGroup)
					    .setSourceTransaction(stripeChargeId)//You can use the source_transaction parameter to tie a transfer to an existing charge. 
					    							         //By using source_transaction, the transfer request succeeds regardless of your available balance and the transfer itself only occurs once the charge’s funds become available.
					    .build();
			System.out.println("Inside Stripe, createChargesTransfer_SeparateChargesTransfers, transferParams_ArtistFee: "+transferParams_ArtistFee);
			//Create the transferToArtist to Stripe
			Transfer transferToArtist = Transfer.create(transferParams_ArtistFee);
			//ERROR: com.stripe.exception.InvalidRequestException: Your destination account needs to have at least one of the following capabilities enabled: transfers, crypto_transfers, legacy_payments; code: insufficient_capabilities_for_transfer; request-id: req_ttagex9zKMLj03
			//Save the transferToArtist to FMS
			Stripe_PaymentTransferCRUD.createPaymentTransfer(transferGroup, 
														artistFeeIndex, 
														transferToArtist.getId(), 
														transferToArtist.getDestination(), 
														transferToArtist.getDestinationPayment(), 
														stripeChargeId,
														new BigDecimal(transferToArtist.getAmount()),
														transferToArtist.getCurrency(),
														transferToArtist.getBalanceTransaction(),
														null,//Transfer's status is null in Stripe
														transferToArtist.getDescription(),
														Utilities.SYSTEM_USER);
			
			TransferCreateParams transferParams_GeneralIncome =
					  TransferCreateParams.builder()
					    .setAmount(times100GeneralIncome)
					    .setCurrency(currency)
					    .setDestination(generalIncomeConnectAccountId)
					    .setTransferGroup(transferGroup)
					    .setSourceTransaction(stripeChargeId)
					    .build();
			System.out.println("Inside Stripe, createChargesTransfer_SeparateChargesTransfers, transferParams_GeneralIncome: "+transferParams_GeneralIncome);
			//Create the transferToGeneralIncome to Stripe	
			Transfer transferToGeneralIncome = Transfer.create(transferParams_GeneralIncome);
			//Save the transferToGeneralIncome to FMS
			Stripe_PaymentTransferCRUD.createPaymentTransfer(transferGroup, 
														generalIncomeIndex, 
														transferToGeneralIncome.getId(), 
														transferToGeneralIncome.getDestination(), 
														transferToGeneralIncome.getDestinationPayment(), 
														stripeChargeId,
														new BigDecimal(transferToGeneralIncome.getAmount()),
														transferToGeneralIncome.getCurrency(),
														transferToGeneralIncome.getBalanceTransaction(),
														null,//Transfer's status is null in Stripe
														transferToGeneralIncome.getDescription(),
														Utilities.SYSTEM_USER);
			
			TransferCreateParams transferParams_Tax =
					  TransferCreateParams.builder()
					    .setAmount(times100Tax)
					    .setCurrency(currency)
					    .setDestination(taxConnectAccountId)
					    .setTransferGroup(transferGroup)
					    .setSourceTransaction(stripeChargeId)
					    .build();
			System.out.println("Inside Stripe, createChargesTransfer_SeparateChargesTransfers, transferParams_Tax: "+transferParams_Tax);
			//Create the transferToTax to Stripe	
			Transfer transferToTax = Transfer.create(transferParams_Tax);
			//Save the transferToTax to FMS
			Stripe_PaymentTransferCRUD.createPaymentTransfer(transferGroup, 
														taxIndex, 
														transferToTax.getId(), 
														transferToTax.getDestination(), 
														transferToTax.getDestinationPayment(), 
														stripeChargeId,
														new BigDecimal(transferToTax.getAmount()),
														transferToTax.getCurrency(),
														transferToTax.getBalanceTransaction(),
														null,//Transfer's status is null in Stripe
														transferToTax.getDescription(),
														Utilities.SYSTEM_USER);
			retVal.put(true, "Transfer succeed.");
		} catch (StripeException e) {
			retVal.put(false, e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			retVal.put(false, e.getMessage());
			e.printStackTrace();
		}
		return retVal;
	}

	public String createRefund(int groupTransfer, int chargeIndex, String chargeId){
		Refund refund = new Refund();
		Map<String, Object> params = new HashMap<>();
		params.put("charge",chargeId);	
		try {
			//Create the refund to Stripe
			refund = Refund.create(params);
			//Save the refund to FMS. Mien Note 09/07/2022: Create a table transfer_reversal in FMS and create relevant methods to insert to this table.
			Stripe_PaymentRefundTransferReversalCRUD.createPaymentRefundTransferReversal(String.valueOf(groupTransfer), chargeIndex, 
																null,//This is transferId
																refund.getTransferReversal(),
																null,//This is accountId 
																chargeId,
																refund.getId(),
																refund.getPaymentIntent(), 
																refund.getPaymentIntent(), 
																new BigDecimal(refund.getAmount()),
																refund.getCurrency(),
																refund.getBalanceTransaction(),
																refund.getStatus(),
																refund.getDescription(),
																Utilities.SYSTEM_USER);
			
		} catch (StripeException e) {
			e.printStackTrace();
			return null;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return refund.getId();
	}

	public Boolean createTransferReversal(int groupTransfer, int chargeIndex, String chargeId, String refundId,
										String artistTransferId, BigDecimal artistFee, int artistFeeIndex,
										String generalIncomeTransferId, BigDecimal generalIncome, int generalIncomeIndex,
										String taxTransferId, BigDecimal tax, int taxIndex){
		int artistFeeInCents 		= artistFee.multiply(new BigDecimal("100")).intValue();
		int generalIncomeInCents 	= generalIncome.multiply(new BigDecimal("100")).intValue();
		int taxInCents 				= tax.multiply(new BigDecimal("100")).intValue();
		
		try {
			Transfer transferToArtist;
			transferToArtist = Transfer.retrieve(artistTransferId);
			Map<String, Object> reverseArtistFeeParams = new HashMap<>();
			reverseArtistFeeParams.put("amount", artistFeeInCents);
			//Create transferToArtistReversal to Stripe
			TransferReversal transferToArtistReversal = transferToArtist.getReversals().create(reverseArtistFeeParams);
			//Save the transferToArtistReversal to FMS.
			
			Stripe_PaymentRefundTransferReversalCRUD.createPaymentRefundTransferReversal(String.valueOf(groupTransfer), 
															artistFeeIndex, 
															artistTransferId, 
															transferToArtistReversal.getId(),
															transferToArtist.getDestination(), 
															chargeId,
															refundId,
															transferToArtist.getDestinationPayment(),
															transferToArtistReversal.getDestinationPaymentRefund(), 
															new BigDecimal(transferToArtistReversal.getAmount()),
															transferToArtistReversal.getCurrency(),
															transferToArtistReversal.getBalanceTransaction(),
															transferToArtist.getReversed().equals(true)?"Transfer was reverseved":"",
															transferToArtist.getDescription(),
															Utilities.SYSTEM_USER);
			
			
			Transfer transferToGeneralIncome;
			transferToGeneralIncome = Transfer.retrieve(generalIncomeTransferId);
			Map<String, Object> reverseGeneralIncomeParams = new HashMap<>();
			reverseGeneralIncomeParams.put("amount", generalIncomeInCents);
			//Create transferToGeneralIncomeReversal to Stripe
			TransferReversal transferToGeneralIncomeReversal = transferToGeneralIncome.getReversals().create(reverseGeneralIncomeParams);
			//Save transferToGeneralIncomeReversal to FMS
			Stripe_PaymentRefundTransferReversalCRUD.createPaymentRefundTransferReversal(String.valueOf(groupTransfer), 
															generalIncomeIndex, 
															generalIncomeTransferId, 
															transferToGeneralIncomeReversal.getId(),
															transferToGeneralIncome.getDestination(),
															chargeId,
															refundId, 
															transferToGeneralIncome.getDestinationPayment(),
															transferToGeneralIncomeReversal.getDestinationPaymentRefund(), 
															new BigDecimal(transferToGeneralIncomeReversal.getAmount()),
															transferToGeneralIncomeReversal.getCurrency(),
															transferToGeneralIncomeReversal.getBalanceTransaction(),
															transferToGeneralIncome.getReversed().equals(true)?"Transfer was reverseved":"",
															transferToGeneralIncome.getDescription(),
															Utilities.SYSTEM_USER);
			
			Transfer transferToTax;
			transferToTax = Transfer.retrieve(taxTransferId);
			Map<String, Object> reverseTaxParams = new HashMap<>();
			reverseTaxParams.put("amount", taxInCents);
			//Create transferToTaxReversal to Stripe
			TransferReversal transferToTaxReversal = transferToTax.getReversals().create(reverseTaxParams);
			//Save transferToTaxReversal to FMS
			 
			Stripe_PaymentRefundTransferReversalCRUD.createPaymentRefundTransferReversal(String.valueOf(groupTransfer), 
															taxIndex, 
															taxTransferId, 
															transferToTaxReversal.getId(),
															transferToTax.getDestination(), 
															chargeId,
															refundId,
															transferToTax.getDestinationPayment(),
															transferToTaxReversal.getDestinationPaymentRefund(), 
															new BigDecimal(transferToTaxReversal.getAmount()),
															transferToTaxReversal.getCurrency(),
															transferToTaxReversal.getBalanceTransaction(),
															transferToTax.getReversed().equals(true)?"Transfer was reverseved":"",
															transferToTax.getDescription(),
															Utilities.SYSTEM_USER);
			
		} catch (StripeException e){
			e.printStackTrace();
			return false;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	
		return true;
	}
	
}