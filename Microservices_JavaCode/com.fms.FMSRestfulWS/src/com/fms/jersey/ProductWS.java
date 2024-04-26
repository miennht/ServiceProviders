package com.fms.jersey;


import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;

import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import com.fms.utility.Utilities;
import com.fms.crud.ProductCRUD;
import com.fms.crud.PromotionCRUD;
import com.fms.dto.OrderDetails;
import com.fms.dto.Product;
import com.fms.dto.Promotion;
import com.google.gson.Gson;


@Path("/product")
public class ProductWS {
	@GET
	@Path("/isduplication")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/product/createproduct?promEffDt=2013-02-01&promTermDt=2013-02-01&promPercentage=0.20&promFlatAmt=0.0&productCat=NAIL&productType=MANICURE&productTypeSup=FREN&productPhoto=1&productDesc=FrenchStyle&productPrice=20.0000&promotionCK=0&productPriceFinal=18.0000&modifyUser=DBA&userID=mien&productCK=0
	//@Consumes(MediaType.APPLICATION_JSON)
    public String checkProductDuplication(
    		//Product variables
    		@QueryParam("userId") 			String userId,
    		@QueryParam("productCat") 		String productCat,
    		@QueryParam("productType")		String productType,
    		@QueryParam("productTypeSup")	String productTypeSup){
		String respond = "";
		if (isProductDuplicate(userId, productCat, productType, productTypeSup)){
			respond = Utilities.constructJSON("Check product duplication", true);
		}else {
			respond = Utilities.constructJSON("Check product duplication", false, "Product has not been registered");
		} 
		return respond;
	}
	
	@GET
	@Path("/createproduct")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/product/createproduct?promEffDt=2019-12-01&promTermDt=2019-12-01&promPercentage=0.20&promFlatAmt=0.0&productCat=NAIL&productType=MANICURE&productTypeSup=FREN&productPhotoId=1&productDesc=FrenchStyle&productPrice=20.0000&promotionCK=0&productPriceFinal=18.0000&modifyUser=t22@mail.com&userId=t22@mail.com&productCK=0
	//@Consumes(MediaType.APPLICATION_JSON)
    public String newProduct(
    		//Promotion variables
    		@QueryParam("promEffDt") 		Date promEffDt,
    		@QueryParam("promTermDt") 		Date promTermDt,
    		@QueryParam("promPercentage") 	BigDecimal promPercentage,
    		@QueryParam("promFlatAmt")		BigDecimal promFlatAmt,
    		//Product variables
    		@DefaultValue("MASSAGE") @QueryParam("productCat") String productCat,
    		@QueryParam("productType")		String productType,
    		@QueryParam("productTypeSup")	String productTypeSup,
    		@QueryParam("productPhotoId") 	int productPhotoId,
    		@QueryParam("productDesc")		String productDesc,
    		@QueryParam("productPrice")		BigDecimal productPrice,
    		@QueryParam("promotionCK")		int promotionCK,
    		@QueryParam("productPriceFinal")BigDecimal productPriceFinal,
    		@QueryParam("modifyUser")		String modifyUser,
    		//Artist variables
    		@QueryParam("userId")			String	userId,
    		@QueryParam("productCK")		int productCK)/*,
            @Context HttpServletResponse servletResponse) throws IOException*/ {
		System.out.println("Inside ProductWS");
		String respond = null;
		int returnCode = createProduct(promEffDt, promTermDt, promPercentage, promFlatAmt,
									productCat, productType, productTypeSup, productPhotoId,
									productDesc, productPrice, promotionCK, productPriceFinal,
									modifyUser, userId, productCK);
		System.out.println("Inside ProductWS, returnCode: " + returnCode);
		if (returnCode > 0) {
			respond = Utilities.constructJSON("register", true, returnCode);
		}else if (returnCode == -1) {
			respond = Utilities.constructJSON("register", false, "You are already registered");
		}else if (returnCode == -2) {
			respond = Utilities.constructJSON("register",false, "You entered more than the allowed number of characters");
		}else if (returnCode == -3) {
			respond = Utilities.constructJSON("register", false, "UserID doesn't exist, please contact Administrator!");
		}else if (returnCode == -4){
			respond = Utilities.constructJSON("register", false, "Product refer to a promotion which doesn't exist, please contact Administrator!");
		}else if (returnCode == -5){
			respond = Utilities.constructJSON("register", false, "The combination of Product Category/Type/Unit was registered before, please create a new combination or change the existing product!");
		}
		else if (returnCode == -10) {
			respond = Utilities.constructJSON("register", false, "Error occured, please contact Administration!");
		}
		//servletResponse.sendRedirect("../create_todo.html");
		return respond;

	}
	
	@GET
	@Path("/getproducts")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/product/getproducts?userid=m62@mail.com
    public String getProducts(@QueryParam("userid")	String	userID) {
		ArrayList<Product> productList = null;
		String products = null;
		try{
			productList = readActiveProductsList(userID);
			Gson gson = new Gson();
			products = gson.toJson(productList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		System.out.println("Inside ProductWS.getProducts, productList: " + productList);
		System.out.println("Inside ProductWS.getProducts, products: " + products);
		return products;

	}
	
	@GET
	@Path("/deleteproduct")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/product/deleteproduct?productck=397
    public String deleteOneProduct(@QueryParam("productck")	int	productCk) {
		String respond = null;
		int returnCode = -1;
		returnCode = deactivateProduct(productCk);
		if (returnCode >= 0) {
			respond = Utilities.constructJSON("Delete product", true, returnCode);
		}else if (returnCode == -1) {
			respond = Utilities.constructJSON("Delete product", false, "Can't delete product, please contact Administrator", returnCode);
		}else if (returnCode == -3) {
			respond = Utilities.constructJSON("Delete product", false, "Can't delete product, please contact Administrator", returnCode);
		}else if (returnCode == -4){
			respond = Utilities.constructJSON("Delete product", false, "Can't delete product, please contact Administrator", returnCode);
		}else if (returnCode == -10) {
			respond = Utilities.constructJSON("Delete product", false, "Can't delete product, please contact Administrator", returnCode);
		}else if (returnCode == -100){
			respond = Utilities.constructJSON("Delete product", false, "Product doesn't exist!", returnCode);
		}
		return respond;

	}
	
	@GET
	@Path("/getproductdetails")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/product/getproductdetails?productck=15
    public String getProductDetails(@QueryParam("productck")	int	productCk) {
		String productDetails = null;
		try{
			Product product = readProduct(productCk);
			Gson gson = new Gson();
			productDetails = gson.toJson(product);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		return productDetails;
	}
	
	private static boolean isProductDuplicate(String userId, String productCat, String productType, String productTypeSup){
		boolean status = false;
		System.out.println("Inside isProductDuplication: ");
		if(Utilities.isNotNull(productCat)){
			try{
				System.out.println("ProductCat not null, inside try: ");
				status = ProductCRUD.isProductDuplicate(userId, productCat, productType, productTypeSup);
			}catch(Exception e){
				status = false;
			}
		}else {
			status = false;
		}

		return status;
	}
	public static int createProduct(Date promEffDt, Date promTermDt, BigDecimal promPercentage, BigDecimal promFlatAmt,
								String productCat, String productType, String productTypeSup, int productPhotoId,
								String productDesc, BigDecimal productPrice, int productPromotionCk, BigDecimal productPriceFinal,
								String modifyUser, String userId, int productCk) {
		int result = -10;
		if (Utilities.isNotNull(userId)){
			//If product is not duplicate, create a new one
			if (!isProductDuplicate(userId, productCat, productType, productTypeSup)){
				try {
					int insertedRec = ProductCRUD.createProduct(promEffDt, promTermDt, promPercentage, promFlatAmt,
																productCat, productType, productTypeSup, productPhotoId, 
																productDesc, productPrice, productPromotionCk, productPriceFinal,
																modifyUser, userId, productCk);
					System.out.println("Inside createProduct, try, insertedRec = " + insertedRec);
					if (insertedRec>0 ){
						result = insertedRec;
					}
				}catch (SQLException sqle) {
					//Primary key violation
					if (sqle.getErrorCode() == 2627) {
						result = -1;
					} 
					//Data length violation
					else if (sqle.getErrorCode() == 8152) {
						result = -2;
					} 
					//UserID doesn't exist
					else if (sqle.getErrorCode() == 217){
						result = -3;
					}
					//Foreign key constraint violation
					else if (sqle.getErrorCode() == 547){
						result = -4;
					}
				}catch (Exception e){
					result = -10;
				}
			} 
			//Else, product is duplicate 
			else result = -5;
		}
		return result;
	}
	
	private Product readProduct(int productCk) throws SQLException, Exception{
		Product product = new Product();
		try{
			product = ProductCRUD.readProductDetails(productCk);			
		}catch (SQLException sqle){
			product = null;
			throw sqle;
		}catch (Exception e){
			product = null;
			throw e;
		}
		return product;
	}
	
	private ArrayList<Product> readActiveProductsList(String userID) throws SQLException, Exception{
		ArrayList<Product> list = new ArrayList<Product>();
		if (Utilities.isNotNull(userID)){
			try{
				list = ProductCRUD.readActiveProducts(userID);
			}catch (SQLException sqle){
				list = null;
				throw sqle;
			}catch (Exception e){
				list = null;
				throw e;
			}
		}
		return list;
	}

	private int countProducts(){
		return 0;
	}
	private int updateProduct(){
		return 0;
	}
	private int deactivateProduct(int productCk){
		int deactivatedProduct = -10;
		try{
			deactivatedProduct = ProductCRUD.deactivateProduct(productCk);		
		}catch (SQLException sqle){
			deactivatedProduct = -10;		
		}catch (Exception e){
			deactivatedProduct = -10;
		}
		return deactivatedProduct;
	}

}
