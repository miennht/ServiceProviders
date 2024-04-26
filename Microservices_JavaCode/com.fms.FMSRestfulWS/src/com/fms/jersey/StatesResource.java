package com.fms.jersey;

import java.util.ArrayList;

import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import org.json.JSONObject;

import com.google.gson.Gson;
import com.fms.crud.StateCRUD;
import com.fms.dto.State;
/*
 * Updated by Mien on 01/03/2024: Changed from GET to POST
 */
@Path("/State")
public class StatesResource {
	@POST
	@Path("/GetStates/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
    public String getStates(@PathParam("PostData") String postData){	
		String 		states 		= null;
	    JSONObject 	jsonObj		= null;
	    int			countryId	= -1;
		System.out.println("Inside StatesSW, getStates, postData: " + postData);
	    try {
			jsonObj 					= new JSONObject(postData);
			countryId					= jsonObj.getInt("countryId");
			ArrayList<State> feedData 	= null;
			StateCRUD stateLoading 		= new StateCRUD();
			feedData 					= stateLoading.getAllStatesForCountry(countryId);
			Gson gson 					= new Gson();
			states 						= gson.toJson(feedData);
		}catch (Exception e){
			System.out.println("System Error " + e);
		}
		return states;	
	}
	/*THIS WORKS
	@GET
	@Path("/GetStates")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/State/GetStates?countryid=1
	public String getStates(@DefaultValue("1") @QueryParam("countryid") String countryID){
		String states = null;
		try{
			ArrayList<State> feedData = null;
			StateCRUD stateLoading = new StateCRUD();
			int temp = Integer.parseInt(countryID);
			feedData = stateLoading.getAllStatesForCountry(temp);
			Gson gson = new Gson();
			states = gson.toJson(feedData);
		}catch (Exception e){
			System.out.println("System Error " + e);
		}
		
		return states;
	}
	*/
}