package com.fms.dto;

public class Country {
	private int countryID;
	private String countrySortName;
	private String countryName;
	//Generate Getters and Setters
	public Country(){
		
	}
	public Country(int countryID, String countrySortName, String countryName){
		this.countryID = countryID;
		this.countrySortName = countrySortName;
		this.countryName = countryName;
	}
	
	public int getID(){
		return countryID;
	}
	
	public void setID(int id){
		this.countryID = id;
	}
	
	public String getName(){
		return countryName;
	}
	
	public void setName(String name){
		this.countryName = name;
	}
	public String getSortName(){
		return countrySortName;
	}
	public void setSortName(String sortName){
		this.countrySortName = sortName;
	}
}
