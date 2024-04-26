package com.fms.jersey;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

import com.fms.crud.ArtistCRUD;
import com.fms.dto.Artist;
import com.fms.dto.Order;
import com.google.gson.Gson;

@Path("/artist")
public class ArtistWS {
	@GET
	@Path("/getartists")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/artist/getartists?productcat=NAIL&productstartprice=0&productendprice=30
    public String getArtists(@QueryParam("productcat")	String	productCat,
    							@QueryParam("productstartprice") BigDecimal productStartPrice,
    							@QueryParam("productendprice") BigDecimal productEndPrice) {
		String artists = null;
		try{
			ArrayList<Artist> artistList = readArtistsList(productCat, productStartPrice, productEndPrice);
			Gson gson = new Gson();
			artists = gson.toJson(artistList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		return artists;
	}
	
	@GET
	@Path("/getartistswithinradius")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/artist/getartistswithinradius?productcat=&productstartprice=0&productendprice=100&lat=39.6678689&lng=-104.7927772&distance=25
    public String getArtistsWithinRadius(@QueryParam("productcat")	String	productCat,
    							@QueryParam("productstartprice") BigDecimal productStartPrice,
    							@QueryParam("productendprice") BigDecimal productEndPrice,
    							@QueryParam("lat") BigDecimal lat,
    							@QueryParam("lng") BigDecimal lng,
    							@QueryParam("distance") BigDecimal distance) {
		String artists = null;
		try{
			ArrayList<Artist> artistList = readArtistsListWithinRadius(productCat, productStartPrice, productEndPrice, lat, lng, distance);
			Gson gson = new Gson();
			artists = gson.toJson(artistList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		return artists;
	}
	
	@GET
	@Path("/getartistswithinbounds")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/artist/getartistswithinbounds?productcat=&productstartprice=0&productendprice=100&nelat=39.74846805450595&nelng=-104.59257323294877&swlat=39.10838583707602&swlng=-105.15758424997331
    public String getArtistsWithinBounds(@QueryParam("productcat")	String	productCat,
    							@QueryParam("productstartprice") BigDecimal productStartPrice,
    							@QueryParam("productendprice") BigDecimal productEndPrice,
    							@QueryParam("nelat") BigDecimal neLat,
    							@QueryParam("nelng") BigDecimal neLng,
    							@QueryParam("swlat") BigDecimal swLat,
    							@QueryParam("swlng") BigDecimal swLng) {
		String artists = null;
		try{
			ArrayList<Artist> artistList = readArtistsListWithinBounds(productCat, productStartPrice, productEndPrice, neLat, neLng, swLat, swLng);
			Gson gson = new Gson();
			artists = gson.toJson(artistList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		return artists;
	}
	
	@GET
	@Path("/getartistsbyuserid")
	@Produces(MediaType.APPLICATION_JSON)
    public String getArtistsByUserId(@QueryParam("userid")	String	userId) {
		String artists = null;
		try{
			ArrayList<Artist> artistList = readArtists(userId);
			Gson gson = new Gson();
			artists = gson.toJson(artistList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		return artists;
	}
	
	@GET
	@Path("/getartistsbyproductck")
	@Produces(MediaType.APPLICATION_JSON)
    public String getArtistsByUserId(@QueryParam("productck")	int productCk) {
		String artists = null;
		try{
			ArrayList<Artist> artistList = readArtists(productCk);
			Gson gson = new Gson();
			artists = gson.toJson(artistList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		return artists;
	}
	@GET
	@Path("/getcomingordersforartist")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/artist/getcomingordersforartist?userId=t30@mail.com
    public String getComingOrdersForArtist(@QueryParam("userid")	String	userId) {
		String orders = null;
		try{
			ArrayList<Order> orderList = readComingOrdersForArtist(userId);
			Gson gson = new Gson();
			orders = gson.toJson(orderList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		
		return orders;
	}
	
	@GET
	@Path("/getpastordersforartist")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/artist/getcomingordersforartist?userId=t30@mail.com
    public String getPastOrdersForArtist(@QueryParam("userid")	String	userId) {
		String orders = null;
		try{
			ArrayList<Order> orderList = readPastOrdersForArtist(userId);
			Gson gson = new Gson();
			orders = gson.toJson(orderList);
		} catch (Exception ex){
			System.out.println("System Error " + ex);
		}
		return orders;

	}
	private ArrayList<Artist> readArtistsList(String productCat, BigDecimal productStartPrice, BigDecimal productEndPrice) 
			throws SQLException, Exception{
		ArrayList<Artist> list = new ArrayList<Artist>();
		try{
				list = ArtistCRUD.readArtists(productCat, productStartPrice, productEndPrice);
			}catch (SQLException sqle){
				list = null;
				throw sqle;
			}catch (Exception e){
				list = null;
				throw e;
			}
		return list;
	}
	private ArrayList<Artist> readArtists(String userId) throws SQLException, Exception{
		ArrayList<Artist> list = new ArrayList<Artist>();
		try{
				list = ArtistCRUD.readArtists(userId);
			}catch (SQLException sqle){
				list = null;
				throw sqle;
			}catch (Exception e){
				list = null;
				throw e;
			}
		return list;
	}
	private ArrayList<Artist> readArtists(int productCk) throws SQLException, Exception{
		ArrayList<Artist> list = new ArrayList<Artist>();
		try{
				list = ArtistCRUD.readArtists(productCk);
			}catch (SQLException sqle){
				list = null;
				throw sqle;
			}catch (Exception e){
				list = null;
				throw e;
			}
		return list;
	}
	private ArrayList<Artist> readArtistsListWithinRadius(String productCat, BigDecimal productStartPrice, BigDecimal productEndPrice,
														BigDecimal lat, BigDecimal lng, BigDecimal distance) 
														throws SQLException, Exception{
		ArrayList<Artist> list = new ArrayList<Artist>();
		try{
				list = ArtistCRUD.readArtistsWithinRadius(productCat, productStartPrice, productEndPrice, lat, lng, distance);
			}catch (SQLException sqle){
				list = null;
				throw sqle;
			}catch (Exception e){
				list = null;
				throw e;
			}
		return list;
	}
	
	public ArrayList<Artist> readArtistsListWithinBounds(String productCat, BigDecimal productStartPrice, BigDecimal productEndPrice,
			BigDecimal neLat, BigDecimal neLng, BigDecimal swLat, BigDecimal swLng) 
			throws SQLException, Exception{
		ArrayList<Artist> list = new ArrayList<Artist>();
		try{
				list = ArtistCRUD.readArtistsWithinBounds(productCat, productStartPrice, productEndPrice, neLat, neLng, swLat, swLng);
			}catch (SQLException sqle){
				list = null;
				throw sqle;
			}catch (Exception e){
				list = null;
				throw e;
		}
		return list;
	}
	private ArrayList<Order> readComingOrdersForArtist(String userId) throws SQLException, Exception{
		ArrayList<Order> orders = new ArrayList<Order>();
		try{
			orders = ArtistCRUD.readComingOrdersForArtist(userId);
		}catch (SQLException sqle){
			orders = null;
				throw sqle;
		}catch (Exception e){
			orders = null;
			throw e;
		}
		return orders;
	}
	
	private ArrayList<Order> readPastOrdersForArtist(String userId) throws SQLException, Exception{
		ArrayList<Order> orders = new ArrayList<Order>();
		try{
			orders = ArtistCRUD.readPastOrdersForArtist(userId);
		}catch (SQLException sqle){
			orders = null;
				throw sqle;
		}catch (Exception e){
			orders = null;
			throw e;
		}
		return orders;
	}
}
