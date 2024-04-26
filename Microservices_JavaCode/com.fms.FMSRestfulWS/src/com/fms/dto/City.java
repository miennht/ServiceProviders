package com.fms.dto;

public class City {
	private int cityID;
	private String cityName;
	private int stateID;
	//Generate Getters and Setters
	public City(){
		
	}
	public City(int cityID, String cityName, int stateID){
		this.cityID = cityID;
		this.cityName = cityName;
		this.stateID = stateID;
	}
	public int getID(){
		return cityID;
	}
	public void setID(int id){
		this.cityID = id;
	}
	public String getName(){
		return cityName;
	}
	public void setName(String name){
		this.cityName = name;
	}
	public int getStateID(){
		return stateID;
	}
	public void setStateID(int state){
		this.stateID = state;
	}
}
