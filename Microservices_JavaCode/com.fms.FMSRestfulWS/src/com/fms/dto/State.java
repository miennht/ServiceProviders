package com.fms.dto;

public class State {
	private int stateID;
	private String stateName;
	private int countryID;
	//Generate Getters and Setters
	public State(){
		
	}
	public State(int stateID, String stateName, int countryID){
		this.stateID = stateID;
		this.stateName = stateName;
		this.countryID = countryID;
	}
	
	public int getID(){
		return stateID;
	}
	public void setID(int id){
		this.stateID = id;
	}
	public String getName(){
		return stateName;
	}
	public void setName(String name){
		this.stateName = name;
	}
	public int getCountryID(){
		return countryID;
	}
	public void setCountryID(int country){
		this.countryID = country;
	}
}
