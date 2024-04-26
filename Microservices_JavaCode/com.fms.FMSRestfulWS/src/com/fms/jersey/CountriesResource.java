package com.fms.jersey;


import java.util.ArrayList;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;

import com.google.gson.Gson;
import com.fms.crud.CountryCRUD;
import com.fms.dto.Country;

@Path("/Country")
public class CountriesResource {
	@GET
	@Path("/GetCountries")
	@Produces("application/json")
	//http://localhost:8080/com.fms.FMSRestfulWS/Country/GetCountries
	public String getCountries(){
		String countries = null;
		try{
			ArrayList<Country> feedData = null;
			CountryCRUD countryLoading = new CountryCRUD();
			feedData = countryLoading.getAllCountries();
			Gson gson = new Gson();
			countries = gson.toJson(feedData);
		}catch (Exception e){
			System.out.println("System Error " + e);
		}
		
		return countries;
	}
}
