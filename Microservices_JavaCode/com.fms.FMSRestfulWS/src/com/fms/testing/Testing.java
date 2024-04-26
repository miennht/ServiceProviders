package com.fms.testing;

import java.math.BigDecimal;
import java.math.MathContext;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

import org.json.JSONObject;

import com.fms.crud.OrderCRUD;
import com.fms.crud.ProductCRUD;
import com.fms.dto.Product;
import com.fms.jersey.OrderWS;
import com.fms.utility.Utilities;

public class Testing {

	public static void main(String[] args) throws SQLException, Exception{
		// TODO Auto-generated method stub
		/*UserCRUD user = new UserCRUD();
		System.out.println ("user = " + user);
		int insertStatus = UserCRUD.insertUser("admin@mail.com", "admin","7142348888","C", "Desc");
		System.out.println("insertStatus = " + insertStatus);
		*/
		/*
		boolean loginStatus = Login.checkCredential("t10@mail.com", "t10");
		System.out.println("loginStatus = " + loginStatus);
		*/
		//Utility u = new Utility();
		/*String json = Utility.constructJSON("Mien", true);
		System.out.println ("json = " + json);*/
		/*Register register = new Register();
		int insertedUser = register.insertUser("1@mail.com", "1", "7142348889", "C", "userDescription");
		System.out.println("insertedUser =  " + insertedUser);
		*/
		//int insertedCustomer = CustomerCRUD.insertCustomer("n1110@mail.com","lastName","firstName","title","F","06/01/1987","mobile","12@mail.com",25,"address1","address2","city","CA","zip","county","USA", "modifyUser");
		//System.out.println("insertedCustomer = " + insertedCustomer);
		/*
		BigDecimal lat = new BigDecimal(39.6678689, MathContext.DECIMAL64);
		BigDecimal lng = new BigDecimal(-104.7927772, MathContext.DECIMAL64);
		Register register = new Register();
		int insertedCustomers = register.insertCustomer("n1110@mail.com","lastName","firstName","title","F",25,"06/01/1987","12@mail.com","mobile","address1","address2","city","CA","zip","county","USA", lat, lng, "modifyUser");
		System.out.println("Number of updated records: " + insertedCustomers);
		*/
		/*BigDecimal lat = new BigDecimal(39.6678689, MathContext.DECIMAL64);
		BigDecimal lng = new BigDecimal(-104.7927772, MathContext.DECIMAL64);
		Register register = new Register();
		ArrayList<Integer> updatedCustomers = register.updateCustomer("n110@mail.com","lastName","firstName","title","F",25,"07/01/1987","12@mail.com","mobile","address1","address2","city","CA","zip","county","USA", lat, lng, "modifyUser");
		System.out.println("Number of updated records: " + updatedCustomers.size());
		for (int i: updatedCustomers){
			System.out.println("CustCk: " + i);
		}
		*/
		/*ArrayList<Country> ctr = new ArrayList<Country>();
		CountryCRUD ctrLoad = new CountryCRUD();
		ctr = ctrLoad.getAllCountries();
		for (Country c : ctr){
			System.out.println ("ctr id: " + c.getID() + " - ctr name: " + c.getName());
		}
		ArrayList<State> st = new ArrayList<State>();
		StateCRUD stLoad = new StateCRUD();
		st = stLoad.getAllStatesForCountry(2);
		for (State s : st){
			System.out.println ("st id: " + s.getID() + " - st name: " + s.getName());
		}*/
		/*int insertedArtist = CustomerCRUD.addArtist("mmm","NAIL","FREN","I","FrenchStyle","PROM1","12/31/2017","DBA");
		System.out.println("insertedCustomer = " + insertedArtist);*/
		/*Testing createProduct
		String startDate="01-12-2019";
		SimpleDateFormat sdf1 = new SimpleDateFormat("dd-MM-yyyy");
		java.util.Date date = sdf1.parse(startDate);
		java.sql.Date sqlStartDate = new java.sql.Date(date.getTime()); 
		BigDecimal percentage = new BigDecimal(0.2, MathContext.DECIMAL64);
		BigDecimal flatAmount = new BigDecimal(0, MathContext.DECIMAL64);
		BigDecimal price = new BigDecimal(20, MathContext.DECIMAL64);
		BigDecimal pricefinal = new BigDecimal(18, MathContext.DECIMAL64);
		int insertedProduct = ProductWS.createProduct(sqlStartDate,
														sqlStartDate,
														percentage,
														flatAmount,
														"NAIL",
														"MANICURE",
														"FREN",
														1,
														"FrenchStyle",
														price,
														0,
														pricefinal,
														"DBA",
														"c10@mail.com",
														0);
		System.out.println("insertedProduct = " + insertedProduct);
		*/
		//Testing readProduct
		//ArrayList<Product> productList = ProductCRUD.readProducts("m62@mail.com");
		/*ProductWS ws = new ProductWS();
		ArrayList<Product> productList = ws.readProductsList("m62@mail.com");
		for (Product p: productList)
		{
			System.out.println("products " + p);
			System.out.println("PDPD_CK " + p.getProductCk());
			System.out.println("PDPD_CAT " + p.getProductCat());
			System.out.println("PDPD_TYPE " + p.getProductType());
			System.out.println("PDPD_TYPE_SUP " + p.getProductTypeSup());
			System.out.println("PDPD_PHOTO " + p.getProductPhotoId());
			System.out.println("PDPD_DESC " + p.getProductDesc());
			System.out.println("PDPD_PRICE " + p.getProductPrice());
			System.out.println("PDPD_PROMOTION " + p.getProductPromotionCk());
			System.out.println("PDPD_PRICE_FINAL " + p.getProductPriceFinal());
		}
		//Read one product
		int productCk = 15;
		System.out.println("productCk: " + productCk);
		Product product;
		product = ProductCRUD.readProductDetails(productCk);
		System.out.println("product: " + product);
		System.out.println("product.Promotion: " + PromotionCRUD.readPromotion(product.getProductCk()));
		*/
		//Testing createImage + readImage - awesome
		/*File file = new File ("C:\\MienNguyen\\FMS\\IconImagePhoto\\iconnail1.jpg");
		Path path = file.toPath();
		System.out.println ("path: " + path);
		byte[] data = Files.readAllBytes(path);
		System.out.println ("data: " + data);
		int insertedImage = ImageCRUD.createImage("image 1", "jpg", data,"mien");//Challenge: How to bind byte[] data to Jersey
		System.out.println("insertedCustomer = " + insertedImage);
		*/
		
		/*File fileoutput=new File("C:\\MienNguyen\\FMS\\IconImagePhoto\\iconnailoutput7.jpg");
        FileOutputStream fos=new FileOutputStream(fileoutput);
        byte[] b = ImageCRUD.readFileImage(7);
        System.out.println("byte[] b = " + b);
        fos.write(b);
        
        // get the base 64 string to pass to Jersey since Jersey doesn't accept byte[]
		//String imgString = Base64.getEncoder().encodeToString(b);
        String imgString = new String(b, "UTF-8");
		System.out.println("imgString: " + imgString);
		
		BASE64Decoder decoder = new BASE64Decoder();
		byte[] b1 = decoder.decodeBuffer(imgString);
		//byte[] b1 = Base64.getDecoder().decode(imgString);
		System.out.println("byte[] b1: " + b1);//Note: The decode returns a different byte array
		
		File fileoutput1=new File("C:\\MienNguyen\\FMS\\IconImagePhoto\\iconnailoutput1.jpg");
        FileOutputStream fos1=new FileOutputStream(fileoutput1);
        fos1.write(b1);
        */
        
        /*Testing readFileCK
        int ck = ImageCRUD.readFileCk("IMG_20170504_163012", "jpg");
        System.out.println("Ck: " + ck);
		*/
		/*ImageWS ws = new ImageWS();
		int ck = ws.createImage("IMG_20170504_170011", "jpg", "modifyUser");
		System.out.println("Ck: " + ck);
		*/
		/*
		//Testing readArtists - perfect
		BigDecimal startPrice = new BigDecimal(0, MathContext.DECIMAL64);
		BigDecimal endPrice = new BigDecimal(30, MathContext.DECIMAL64);
		ArrayList<Artist> artistList = ArtistCRUD.readArtists("NAIL",startPrice,endPrice);
		//ArtistWS ws = new ArtistWS();
		//ArrayList<Artist> artistList = ws.readArtistsList("NAIL",startPrice,endPrice);
		for (Artist a: artistList)
		{
			System.out.println("artist " + a);
			System.out.println("ARTS_CK " + a.getArtistCk());
			System.out.println("CUST_CK " + a.getCustomer().getCustomerCk());
			System.out.println("USUS_ID " + a.getCustomer().getUserId());
			System.out.println("Product, PDPD_CK: " + a.getProduct().getProductCk());
			
		}
		*/
		//a,b,c are the sides of the triangle

		//a,b,c are the sides of the triangle
			
		/*double x = 0;
		double y=0;
		double a = 575, b=566, c=14;

		  if(a > 0){
		    x = (c*c - b*b + a*a) / (2*a);
		  }
	
		  y = Math.sqrt(c*c - x*x);
		  System.out.println("coordinates, x: " + x + " y: " + y);
		}
		*/
		/*//Testing update address - perfect
		CustomerCRUD.updateCustAdd("therapist8@mail.com",
				"address1",
				"address2",
				"city",
				"CA",
				"zip",
				"county",
				"USA",
				39.6678689,
				-104.7927772,
				"modifiedUser");
		
		Register register = new Register();
		BigDecimal lat = new BigDecimal(39.6678689, MathContext.DECIMAL64);
		BigDecimal lng = new BigDecimal(-104.7927772, MathContext.DECIMAL64);
		ArrayList<Integer> list = register.updateCustomerAddress("therapist9@mail.com",
				"address1",
				"address2",
				"city",
				"CA",
				"zip",
				"county",
				"USA",
				lat,
				lng,
				"modifiedUser");
		System.out.println("Number of updated records: " + list.size());
		for (int i: list){
			System.out.println("CustCk: " + i);
		}
		*/
		/*
		//Testing readArtistWithinRadius - perfect
		BigDecimal startPrice = new BigDecimal(0, MathContext.DECIMAL64);
		BigDecimal endPrice = new BigDecimal(30, MathContext.DECIMAL64);
		BigDecimal lat = new BigDecimal(39.6678689, MathContext.DECIMAL64);
		BigDecimal lng = new BigDecimal(-104.7927772, MathContext.DECIMAL64);
		BigDecimal distance = new BigDecimal(25, MathContext.DECIMAL64);
		//ArrayList<Artist> artistList = ArtistCRUD.readArtistsWithinRadius("",startPrice,endPrice,lat,lng,distance);
		ArtistWS ws = new ArtistWS();
		ArrayList<Artist> artistList = ws.readArtistsListWithinRadius("",startPrice,endPrice,lat,lng,distance);
		for (Artist a: artistList)
		{
			System.out.println("artist " + a);
			System.out.println("ARTS_CK " + a.getArtistCk());
			System.out.println("CUST_CK " + a.getCustomer().getCustomerCk());
			System.out.println("USUS_ID " + a.getCustomer().getUserId());
			System.out.println("Product, PDPD_CK: " + a.getProduct().getProductCk());
			
		}
		*/
		/*
		//Testing readArtistWithinBounds - perfect
		BigDecimal startPrice = new BigDecimal(0, MathContext.DECIMAL64);
		BigDecimal endPrice = new BigDecimal(1000, MathContext.DECIMAL64);
		BigDecimal neLat = new BigDecimal(39.74846805450595, MathContext.DECIMAL64);
		BigDecimal neLng = new BigDecimal(-104.59257323294877, MathContext.DECIMAL64);
		BigDecimal swLat = new BigDecimal(39.10838583707602, MathContext.DECIMAL64);
		BigDecimal swLng = new BigDecimal(-105.15758424997331, MathContext.DECIMAL64);
		//ArrayList<Artist> artistList = ArtistCRUD.readArtistsWithinBounds("",startPrice,endPrice,neLat,neLng,swLat,swLng);
		ArtistWS ws = new ArtistWS();
		ArrayList<Artist> artistList = ws.readArtistsListWithinBounds("",startPrice,endPrice,neLat,neLng,swLat,swLng);
		for (Artist a: artistList)
		{
			System.out.println("artist " + a);
			System.out.println("ARTS_CK " + a.getArtistCk());
			System.out.println("CUST_CK " + a.getCustomer().getCustomerCk());
			System.out.println("USUS_ID " + a.getCustomer().getUserId());
			System.out.println("Product, PDPD_CK: " + a.getProduct().getProductCk());
			
		}
		*/
		//Testing deleteProduct
		/*ArrayList<Integer> productCksList = ProductCRUD.deleteProducts("A42@mail.com");
		//ProductWS ws = new ProductWS();
		//ArrayList<Product> productList = ws.readProductsList("m62@mail.com");
		
		for (int p: productCksList)
		{
			
			System.out.println("PDPD_CK " + p);

		}
		*/
		/*ProductWS ws = new ProductWS();
		String productDeleted = ws.deleteOneProduct(399);
		System.out.println("Deleted Product: " + productDeleted);
		*/
		/*Login login = new Login();
		User user = login.getUser("N21@mail.com");
		System.out.println("UserCK: " + user.getUserCk());
		*/
		/*Login login = new Login();
		ArrayList<Integer> user = login.updateUser("A80", "A80", "", "C", "DESCRIPTION", "DBA");
		System.out.println("UserCK: " + user);
		*/
		/*
		String orderDate="05-10-2017";
		SimpleDateFormat sdf1 = new SimpleDateFormat("dd-MM-yyyy");
		java.util.Date date = sdf1.parse(orderDate);
		java.sql.Date sqlOrderDate = new java.sql.Date(date.getTime());  
		BigDecimal flatAmount = new BigDecimal(25, MathContext.DECIMAL64);
		int returnRec = OrderWS.createOrder(
				20
				,sqlOrderDate
				,"orderPlacedAddress"
				,flatAmount
				,"Processing"
				,sqlOrderDate
				,sqlOrderDate
				,"Comments"
				,"MIEN"
				,13
				,1
				,"Detail Comments"
				,"VISA"
				,23
				,flatAmount
				,"otherDetails");
		System.out.println("returnRec: " + returnRec);
		*/
		//Testing readProduct
		/*
		ArrayList<Order> orderList = ArtistCRUD.readComingOrdersForArtist("t30@mail.com");
		System.out.println("Order List " + orderList);
		
		ArtistWS ws = new ArtistWS();
		ArrayList<Order> orderList1 = ws.readComingOrdersForArtist("t30@mail.com");
		for (Order o: orderList1)
		{
			System.out.println("order " + o);
			System.out.println("ORDR_CK " + o.getOrderCk());
			System.out.println("TOTAL PRICE " + o.getOrderTotalAmt());
			System.out.println("Paid Date " + o.getOrderPaidDt());

		}
		*/
		/*
		ArrayList<Order> orderList = OrderCRUD.readPastOrders("c10@mail.com");
		System.out.println("Order List " + orderList);
		OrderWS ws = new OrderWS();
		ArrayList<Order> orderList1 = ws.readPastOrdersList("c10@mail.com");
		for (Order o: orderList1)
		{
			System.out.println("order " + o);
			System.out.println("ORDR_CK " + o.getOrderCk());
			System.out.println("TOTAL PRICE " + o.getOrderTotalAmt());

		}
		*/
		/*BigDecimal flatAmount = new BigDecimal(100, MathContext.DECIMAL64);
		int returnRec = OrderWS.createOrderInputs(
				20
				,2
				,flatAmount
				,"otherDetails");
		System.out.println("returnRec: " + returnRec);
		*/
		
		
		String orderDate="12-08-2023 12:40";
		java.util.Date date = Utilities.JAVA_SDF_WITH_TIME.parse(orderDate);
		Timestamp tsOrderPlacedDate 		= new Timestamp(date.getTime());
		BigDecimal flatAmount = new BigDecimal(25, MathContext.DECIMAL64);
		ArrayList<Product> selectedProducts;
		selectedProducts = ProductCRUD.readActiveProducts("th1205-2@mail.com");
		System.out.println("selectedProducts: " + selectedProducts);
		JSONObject cardInfo = new JSONObject("{\"card_is_commercial\":\"Unknown\",\"card_unique_identifier\":\"785dcfe89769e54789043ac6e05f8959\",\"card_debit\":\"Unknown\",\"card_masked_number\":\"411111******1111\",\"card_issuing_bank\":\"Unknown\",\"card_type\":\"Visa\",\"card_expiration_year\":\"2024\",\"card_last_4digit\":\"1111\",\"card_billing_address\":\"null\",\"card_expiration_month\":\"02\",\"card_country_issurance\":\"Unknown\",\"card_is_expired\":\"false\",\"card_bin\":\"411111\"}");
		//http://localhost:8080/com.fms.FMSRestfulWS/order/createorderwithdetails?customerCk=21&orderPlacedDt=2018-06-20&orderPlacedAddress=ORDER_ADDRESS&orderTotalAmt=null&orderStatus=ORDER_STATUS&orderPaidDt=2099-12-31&orderDeliveredDt=2099-12-31&orderComments=ORDER_COMMENTS&modifyOrderUser=c10@mail.com&selectedProducts={"productCk":8}&selectedProducts={"productCk":9}&paymentMethod=VISA&cardCk=23&paymentAmout=0&otherDetails=ORDER_OTHER_DETAILS
		/*
		int rec = OrderCRUD.createOrderWithDetails(
				"cust1201@mail.com"
				,12267
				,tsOrderPlacedDate
				,"1190 S Harrison street"
				,flatAmount
				,"AUTHORIZED"
				,tsOrderPlacedDate
				,tsOrderPlacedDate
				,"Comments"
				,"MIEN"
				,selectedProducts
				,"visa"
				,"411111******1111"
				,"02"
				,"2014"
				,"411111"
				,"unknown"
				,"unknown"
				,"785dcfe89769e54789043ac6e05f8959"
				,"credit_card"
				,flatAmount
				,"otherDetails"
				,"gjsb44k6"
				,tsOrderPlacedDate
				,Boolean.valueOf(false));
		*/
		int returnRec = OrderWS.createOrderWithDetails(
		  		"cust1201@mail.com"
		 		,12267
				,tsOrderPlacedDate
				,"1190 S Harrison street"
				,flatAmount
				,"AUTHORIZED"
				,tsOrderPlacedDate
				,tsOrderPlacedDate
				,"Comments"
				,"cust1201@mail.com"
				,selectedProducts
				,cardInfo
				,"credit_card"
				,flatAmount
				,"otherDetails"
				,"gjsb44k6"
				,tsOrderPlacedDate
				,Boolean.valueOf(false));
		
		System.out.println("Inside Testing.java, returnRec" + returnRec);
		
		/*
		ArrayList<OrderDetails> list = OrderWS.readOrderDetails(2071);
		System.out.println("list: " + list);
		*/
		/*
		BigDecimal flatAmount = new BigDecimal(100.90, MathContext.DECIMAL64);
		String nonce = "fake-processor-declined-visa-nonce";
		String customerId = "c10";
		*/
		//HashMap<String,String> result = BrainTreeInvokeWS.createPaymentTransaction(flatAmount, nonce, customerId);
		//System.out.println("result: " + result);
		/*String tranDate="18-07-2019";
		SimpleDateFormat sdf1 = new SimpleDateFormat("dd-MM-yyyy");
		java.util.Date date = sdf1.parse(tranDate);
		java.sql.Date sqlTranDate = new java.sql.Date(date.getTime());  

		int returnRec = AccountingTrasactionWS.createTransaction(
				1
				,1
				,3
				,11
				,sqlTranDate
				,"Payment for Invoice #000001"
				,"Invoice #000001"
				,false
				,"Admin"
				);
		System.out.println("returnRec: " + returnRec);
		*/
		/*
		BigDecimal flatAmount = new BigDecimal(30.00, MathContext.DECIMAL64);
		ArrayList<Order> returnRec = OrderWS.updateOrderWithTractionId_ReturnUpdatedRec("nfkfabkf",
																							flatAmount,
																							"SUBMITTED_FOR_SETTLEMENT",
																							"THErapist submitted for settlement.");
		System.out.println("returnRec.getActualDeliveredDt: " + returnRec.get(0).getOrderActualDeliveredDt());
		*/
		//ArrayList<Artist> artists = ArtistCRUD.readArtists("t30@mail.com");
		//System.out.println(artists.get(0).getCustomer().getFirstName() + " " + artists.get(0).getCustomer().getLastName());
		//Customer customer = CustomerCRUD.readCustomer(9169);
		//System.out.println(customer.getLastName());
		/*ArrayList<TransactionSplit> list = TransactionWS.readTransactionSplits(1003);
		System.out.println("transactionList: " + list);
		System.out.println("transactionList: " + list.get(0).getTransactionCk());
		*/
		/*
		c promotionCkList = new ArrayList();
		promotionCkList.add(1063);
		promotionCkList.add(2063);
		ArrayList<Promotion> promotionList = PromotionCRUD.readPromotion_ByPromotionCks(promotionCkList);
		System.out.println("promotionList: " + promotionList.get(0).getPromotionPercentage());
		*/
		/*
		String str = "data:image/png;base64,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";
        String base64Image = str.split(",")[1];
        byte[] base64ImageByte = Base64.getDecoder().decode(base64Image);
        String FMS_SERVER_DIR = "C:\\LENOVO\\TEMP";
        String FMS_IMAGES_SUB_DIR = "FMSImages";
        String fileExt = "png";
        ImageCRUD.writeFileToDirectory(FMS_SERVER_DIR + "\\" + FMS_IMAGES_SUB_DIR, "testing1", fileExt, base64ImageByte);
        */
		/*
		Stripe stripe = new Stripe();
		Account account = stripe.createAccount();
		System.out.println("account " + account);
		
		int resultCode = Stripe_PaymentMethodWS.createPaymentMethod(9168,"stripeAccountId", "Direct Deposit", "Checking Account", "Wells Fargo", "9999999", "88888888", "System");
        System.out.println("resultCode: " + resultCode);
        
		ArrayList<Stripe_PaymentMethod> list = Stripe_PaymentMethodCRUD.readPaymentMethods(9168);
		Stripe_PaymentMethod pm = list.get(0);
        System.out.println("list: " + list);
        System.out.println("pm: " + pm.getStripeAccountId());
        
		int updatedPayment = PaymentCRUD.updatePayment(2790, 9191, 2791, 2791, "credit_card", new BigDecimal(50.50), "other details", "jhdns7vv", "SETTLED", false, "system");
		System.out.println("updatedPayment: " + updatedPayment);
		*/
		/*
		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		Date date1 = dateFormat.parse("01/11/2022");
		long time = date1.getTime();
		Timestamp from = new Timestamp(time);
		Date date2 = dateFormat.parse("31/11/2022");
		long time2 = date2.getTime();
		Timestamp to = new Timestamp(time2);
		ArrayList<String> status = new ArrayList<String>();
		status.add("VOIDED");
		status.add("SETTLED");
		status.add("AUTHORIZED");
		status.add("SUBMITTED_FOR_SETTLEMENT");
		ArrayList<TransactionSplit> transactionSplits = TransactionCRUD.readTransactionSplits_ArtistPayout("th1007@mail.com", from, to, status);
		System.out.println("transactionSplits: " + transactionSplits);
		*/
		/*
		try {
		    Object[] ignored = new Object[(int) Runtime.getRuntime().maxMemory()];
		} catch (OutOfMemoryError e) {
		    // Ignore
		}
		*/
	}
}

