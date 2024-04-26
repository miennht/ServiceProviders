package com.fms.dto;

public class Artist {
	private int artistCk;
	Product	product;
	Customer customer;//This hold CUST_CK, CUST_CAT = "T", which is the artist/therapist object, not the customer object
	public Artist(){
		
	}
	
	public Artist(int artistCk, Product product){
		this.artistCk =  artistCk;
		this.product = product;
	}
	
	public int getArtistCk(){
		return artistCk;
	}
	public void setArtistCk(int artistCk){
		this.artistCk = artistCk;
	}
	public Product getProduct(){
		return product;
	}
	
	public void setProduct(Product product){
		this.product = product;
	}
	public Customer getCustomer(){
		return customer;
	}
	
	public void setCustomer(Customer customer){
		this.customer = customer;
	}
}
