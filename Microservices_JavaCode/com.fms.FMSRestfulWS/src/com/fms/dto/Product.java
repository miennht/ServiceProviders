package com.fms.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

public class Product {
	
	private int 		productCk,
						productPhotoId,
						promotionCk;
	
	private String  	productCat,
						productType,
						productTypeSup,				
						productDesc;
	private BigDecimal	productPrice,
						productPriceFinal;
	
	//private Promotion	productPromotion;
	
	public Product(){
		
	}
	
	public Product(int productCk, String productCat, String productType,
			String productTypeSup, int productPhotoId, String productDesc,
			BigDecimal	productPrice, int promotionCk, BigDecimal productPriceFinal){
		
		this.productCk =  productCk;
		this.productCat = productCat;
		this.productType = productType;
		this.productTypeSup = productTypeSup;
		this.productPhotoId = productPhotoId;
		this.productDesc = productDesc;
		this.productPrice= productPrice;
		this.promotionCk = promotionCk;
		this.productPriceFinal = productPriceFinal;
	}
	/*
	public Product(int productCk, String productCat, String productType,
			String productTypeSup, int productPhotoId, String productDesc,
			BigDecimal	productPrice, int promotionCk, BigDecimal productPriceFinal, 
			Promotion productPromotion){
		
		this.productCk =  productCk;
		this.productCat = productCat;
		this.productType = productType;
		this.productTypeSup = productTypeSup;
		this.productPhotoId = productPhotoId;
		this.productDesc = productDesc;
		this.productPrice= productPrice;
		this.promotionCk = promotionCk;
		this.productPriceFinal = productPriceFinal;
		this.productPromotion = productPromotion;
	}
	*/
	public int getProductCk(){
		return productCk;
	}
	
	public void setProductCk(int productCk){
		this.productCk = productCk;
	}
	
	public String getProductCat(){
		return productCat;
	}
	
	public void setProductCat(String productCat){
		this.productCat = productCat;
	}
	
	public String getProductType(){
		return productType;
	}
	
	public void setProductType(String productType){
		this.productType = productType;
	}
	
	public String getProductTypeSup(){
		return productTypeSup;
	}
	
	public void setProductTypeSup(String productTypeSup){
		this.productTypeSup = productTypeSup;
	}
	
	public int getProductPhotoId(){
		return productPhotoId;
	}
	
	public void setProductPhotoId(int productPhotoId){
		this.productPhotoId = productPhotoId;
	}
	
	public String getProductDesc(){
		return productDesc;
	}
	
	public void setProductDesc(String productDesc){
		this.productDesc = productDesc;
	}
	
	public BigDecimal getProductPrice(){
		return productPrice;
	}
	
	public void setProductPrice(BigDecimal productPrice){
		this.productPrice = productPrice;
	}
	
	public int getPromotionCk(){
		return promotionCk;
	}
	
	public void setPromotionCk(int promotionCk){
		this.promotionCk = promotionCk;
	}
	
	public BigDecimal getProductPriceFinal(){
		return productPriceFinal;
	}
	
	public void setProductPriceFinal(BigDecimal productPriceFinal){
		this.productPriceFinal = productPriceFinal;
	}
	/*
	public Promotion getProductPromotion(){
		return productPromotion;
	}
	
	public void setProductPromotion(Promotion productPromotion){
		this.productPromotion = productPromotion;
	}
	*/
	public static List<Product> fromJsonToJava(String productList) throws Exception {
        List<Product> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(productList).getAsJsonArray();
            System.out.println("Inside fromJasonToJava, array: " + array);
            lst =  new ArrayList<Product>();
            for(final JsonElement json: array){
                Product entity = new Gson().fromJson(json, Product.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }

}
