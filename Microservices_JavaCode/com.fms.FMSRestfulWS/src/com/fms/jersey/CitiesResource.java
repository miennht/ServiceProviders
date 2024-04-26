package com.fms.jersey;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.json.JSONObject;

import com.fms.crud.CityCRUD;
import com.fms.crud.StateCRUD;
import com.fms.dto.City;
import com.fms.dto.State;
import com.google.gson.Gson;
/*
 * Updated by Mien on 12/29/2023: The client sends an encoded URL for the GET request, it needs to decode.
 * 									We can try change @RequestParam by: HttpServletRequest request
 *									And then: request.getQueryString()
 *									And I can get the values from the query url in the same format. Probably it's not the best option, but it works!
 */
@Path("/City")
public class CitiesResource {
	@POST
	@Path("/GetCities/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
    public String getCities(@PathParam("PostData") String postData){								
		String 		cities 		= null;
	    JSONObject 	jsonObj		= null;
	    int			stateId		= -1;
	    System.out.println("Inside CitiWS, getCities, postData: " + postData);
	    try {
			jsonObj 					= new JSONObject(postData);
			stateId						= jsonObj.getInt("stateId");	
			ArrayList<City> cityList = null;
			CityCRUD cityLoading = new CityCRUD();
			cityList = cityLoading.getAllCitiesForState(stateId);
			Gson gson = new Gson();
			cities = gson.toJson(cityList);
		} catch (Exception e) {
			e.printStackTrace();
		}	

		return cities;
	}

	/* THIS WORKS
	@GET
	@Path("/GetCities")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/City/GetCities?stateid=10
	public String getCities(@Context HttpServletRequest request, 
							@DefaultValue("1") @QueryParam("stateid") String stateID){
		String cities = null;
		//String stateId = null;
		System.out.println("Inside GetCities, stateID: " + stateID);	
		//stateId = request.getParameter("stateid");//Mien note 12/05/2024: This causes error in AWS Elastic Beanstalk
		//System.out.println("Inside GetCities, stateId: " + stateId);	
		try{
			ArrayList<City> cityList = null;
			CityCRUD cityLoading = new CityCRUD();
			int temp = Integer.parseInt(stateID);
			cityList = cityLoading.getAllCitiesForState(temp);
			Gson gson = new Gson();
			cities = gson.toJson(cityList);
		}catch (Exception e){
			System.out.println("System Error " + e);
		}
		
		return cities;
	}
	*/
}
