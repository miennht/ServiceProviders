package com.fms.jersey;

import java.sql.SQLException;
import java.util.ArrayList;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import org.json.JSONArray;
import org.json.JSONObject;

import com.fms.crud.ProductCRUD;
import com.fms.crud.PromotionCRUD;
import com.fms.dto.Product;
import com.fms.dto.Promotion;
import com.fms.utility.Utilities;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

@Path("/promotion")
public class PromotionWS {
	@GET
	@Path("/getpromotions")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/promotion/getpromotions?productck=47
    public String getPromotions(@QueryParam("productck")	int	productCk) {
		Promotion promotion = null;
		String strPromotion = null;
		try{
			promotion = readPromotionsList(productCk);
			Gson gson = new Gson();
			strPromotion = gson.toJson(promotion);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		System.out.println("Inside PromotionWS.getPromotions, promotion: " + promotion);
		System.out.println("Inside PromotionWS.getPromotions, products: " + strPromotion);
		return strPromotion;

	}
	@GET
	@Path("/getpromotions_bypromotioncks")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/promotion/getpromotions?productck=47
    public String getPromotionsByPromotionCks(@QueryParam("promotionCkList") JSONArray	promotionCkList) {
		ArrayList<Promotion> promotionList 		= null;
		String 				 strPromotionList 	= null;
		System.out.println("Inside fromJasonToJava, promotionCkList: " + promotionCkList);
		try{
			JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(promotionCkList.toString()).getAsJsonArray();
            System.out.println("Inside fromJasonToJava, array: " + array);
            ArrayList<Integer> promotionCks =  new ArrayList<Integer>();
            for(final JsonElement json: array){
                Integer entity = new Gson().fromJson(json, Integer.class);
                promotionCks.add(entity);
            }

			promotionList 	 = readPromotionsList_ByPromotionCks(promotionCks);
			Gson gson 		 = new Gson();
			strPromotionList = gson.toJson(promotionList);
			
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		System.out.println("Inside PromotionWS.getPromotions, promotion: " + promotionList);
		System.out.println("Inside PromotionWS.getPromotions, strPromotionList: " + strPromotionList);
		return strPromotionList;

	}
	private Promotion readPromotionsList(int productCk) throws SQLException, Exception{
		Promotion promotion = new Promotion();
		if (productCk >= 0){
			try{
				//NOTE Mien 4/6/2021: We are passing productCk but the SP technically queries promotions using promotionCk.
				//Luckily the value of productCk and promotionCk are the same, the output are correct. NEED TO FIX
				promotion = PromotionCRUD.readPromotion(productCk);
			}catch (SQLException sqle){
				promotion = null;
				throw sqle;
			}catch (Exception e){
				promotion = null;
				throw e;
			}
		}
		return promotion;
	}
	private ArrayList<Promotion> readPromotionsList_ByPromotionCks(ArrayList<Integer> promotionCkList) throws SQLException, Exception{
		ArrayList<Promotion> promotionList = new ArrayList<Promotion>();
		if (promotionCkList!=null){
			try{
				promotionList = PromotionCRUD.readPromotion_ByPromotionCks(promotionCkList);
				System.out.println("Inside PromotionWS, promotionList: " + promotionList);
			}catch (SQLException sqle){
				promotionList = null;
				throw sqle;
			}catch (Exception e){
				promotionList = null;
				throw e;
			}
		}
		return promotionList;
	}
}
