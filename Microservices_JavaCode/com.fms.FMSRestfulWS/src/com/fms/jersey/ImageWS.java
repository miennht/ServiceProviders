package com.fms.jersey;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;















import java.sql.Timestamp;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;

import org.apache.logging.log4j.LogManager;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.json.JSONException;
import org.json.JSONObject;

import com.fms.crud.ImageCRUD;
import com.fms.dto.FMSFile;
import com.fms.utility.FMSThreadContextConfigutation;
import com.fms.utility.Utilities;
import com.google.gson.Gson;

@Path("/image")
public class ImageWS {
	private static final org.apache.logging.log4j.Logger logger = LogManager.getLogger(ImageWS.class);
	
	@GET
	@Path("/isfileduplicate")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/image/isfileduplicate?filename=img1&fileextension=jpg
	//@Consumes(MediaType.APPLICATION_JSON)
    public String checkFileDuplication(
    		@QueryParam("filename") 		String fileName,
    		@QueryParam("fileextension") 	String fileExtension) {
		String respond = null;
		int returnCode = isFileDuplicate(fileName, fileExtension);
		// The file exists
		if (returnCode == 0) {
			respond = Utilities.constructJSON("checking file exists", true, returnCode);
		} else if (returnCode == 8){
			respond = Utilities.constructJSON("checking file exists", false, "File has not been registered");
		} else if (returnCode == -1) {
			respond = Utilities.constructJSON("checking file exists", false, "Exception when checking if the file exists, please contact Administrator!");
		}else if (returnCode == -2) {
			respond = Utilities.constructJSON("checking file exists", false, "File name is required to check if the file exists");
		}
		return respond;
	}
	/*
	@GET
	@Path("/createimage")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/image/createimage?filename=img1&fileextension=jpg&modifyuser=mien&fileImage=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
	//@Consumes(MediaType.APPLICATION_JSON)
    public String newImage(
    		//Promotion variables
    		@QueryParam("filename") 		String fileName,
    		@QueryParam("fileextension") 	String fileExtension,
    		@QueryParam ("fileimage")		String fileImage, //Note: Since Jersey doesn't receive byte[] object, this String is actually byte[] image which was converted to String
    		@QueryParam("modifyuser")		String modifyUser) {
		String respond = null;
		int returnCode = createImage(fileName, fileExtension, fileImage, modifyUser);
		System.out.println("Inside ImageWS, newImage, returnCode: " + returnCode);
		if (returnCode >= 0) {
			respond = Utilities.constructJSON("register", true, returnCode);
		}else if (returnCode == -10) {
			respond = Utilities.constructJSON("register", false, "Error occured, please contact Administration!");
		}
		return respond;
	}
	*/
	@POST
	@Path("/createimage/{PostData}")
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
    public String newImage(@Context HttpServletRequest request, @PathParam("PostData") String postData){   								
		String 		respond 	= null;	
	    JSONObject 	jsonObj;
	    int 		returnCode 			= 0;
	    String		fileName			= null;
	    String 		fileExtension		= null;
	    String		fileImage			= null;
	    String 		modifyUser			= null;
		try {
			jsonObj 			= new JSONObject(postData);
			fileName 			= jsonObj.getString("filename");
			fileExtension 		= jsonObj.getString("fileextension");
			modifyUser		 	= jsonObj.getString("modifyuser");
			fileImage			= jsonObj.getString("fileimage");
		} catch (JSONException e) {
			e.printStackTrace();
		}
		returnCode = createImage(fileName, fileExtension, fileImage, modifyUser);
		System.out.println("Inside ImageWS, newImage, returnCode: " + returnCode);
		if (returnCode >= 0) {
			respond = Utilities.constructJSON("register", true, returnCode);
		}else if (returnCode == -10) {
			respond = Utilities.constructJSON("register", false, "Error occured, please contact Administration!");
		}
		
		FMSThreadContextConfigutation.setLogParams(request.getRemoteAddr(), request.getServerName(), Thread.currentThread().getStackTrace()[1].getMethodName(), 
													modifyUser, modifyUser, String.valueOf(returnCode), null);
		logger.info(respond);
		FMSThreadContextConfigutation.clearLogParams();

		return respond;
	}
	/*This WORKS
	@GET
	@Path("/getfileprofile")
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/image/getfile?fileck=25
	public String getFile(@QueryParam("fileck")	int	fileCk) {
		String file = null;
		try{
			FMSFile fmsFile = readFileInfo(fileCk);
			if (fmsFile!=null){
				Gson gson = new Gson();
				file = gson.toJson(fmsFile);
			} 
		} catch (Exception ex){
			System.out.println("/getfile, System Error " + ex);
		}
		return file;
	}
	*/
	@POST
	@Path("/getfileprofile/{PostData}")
	@Consumes({MediaType.MULTIPART_FORM_DATA,MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
	@Produces(MediaType.APPLICATION_JSON)
	//http://localhost:8080/com.fms.FMSRestfulWS/image/getfile?fileck=25
	public String getFile(@PathParam("PostData") String postData) {
		String 		file 		= null;
	    JSONObject 	jsonObj		= null;
	    int			fileCk		= -1;
		System.out.println("Inside ImageSW, getFile, postData: " + postData);
	    try {
			jsonObj 		= new JSONObject(postData);
			fileCk			= jsonObj.getInt("fileck");
			FMSFile fmsFile = readFileInfo(fileCk);
			if (fmsFile!=null){
				Gson gson = new Gson();
				file = gson.toJson(fmsFile);
			} 
		} catch (Exception ex){
			System.out.println("/getfile, System Error " + ex);
		}
		return file;
	}
	
	@POST
	@Path("/writefile/")
	@Consumes({MediaType.MULTIPART_FORM_DATA,MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
	@Produces(MediaType.APPLICATION_JSON)
    public String writeFile(@FormDataParam("file") byte[] fileBitmap,
            			 @FormDataParam("file") FormDataContentDisposition fileMetaData,
            			 @FormDataParam("fileName") String fileName,
            			 @FormDataParam("fileExt") String fileExt,
            			 @FormDataParam("fileDir") String fileDir){ 
		boolean returnCode = true;
		String response = null;
		System.out.println("Inside writefile, fileBitmap: " + fileBitmap);
		System.out.println("Inside writefile, fileName: " + fileName);
		System.out.println("Inside writefile, fileExt: " + fileExt);
		System.out.println("Inside writefile, fileDir: " + fileDir);
		returnCode = ImageCRUD.writeFileToDirectory(fileDir, fileName, fileExt, fileBitmap);
		
		if (returnCode == true) {
			response = Utilities.constructJSON("writeImage", true, "Write image to server successfully");
		}else {
			response = Utilities.constructJSON("writeImage", false, "Error occured, please contact Administration!");
		}
		System.out.println("Inside writefile, response: " + response);
		return response;
	}

	@POST
	@Path("/readfile/")
	@Consumes({MediaType.MULTIPART_FORM_DATA,MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
	@Produces({MediaType.APPLICATION_OCTET_STREAM})
    public Response readFile(@FormDataParam("fileName") String fileName,
            			 	@FormDataParam("fileExt") String fileExt,
            			 	@FormDataParam("fileDir") String fileDir){ 
		Response response = null;
		if(fileDir!=null && fileName!=null && fileExt!=null){
	        byte[] fileContent = ImageCRUD.readFileFromDirectory(fileDir, fileName, fileExt);
	        if (fileContent!=null){
	        	ResponseBuilder builder = Response.ok(fileContent, MediaType.APPLICATION_OCTET_STREAM)
	        									  .header("Content-Disposition","attachment; filename=\"myfile.jpg\"");
	        
	        	response = builder.build();
	        } else{
	        	response = Response.status(404)
	                    .entity("FILE NOT FOUND: " + fileName)
	                    .type("text/plain")
	                    .build();
	        }
		} else {
			response = Response.status(404)
                    .entity("FILE NOT FOUND: " + fileName)
                    .type("text/plain")
                    .build();
		}
        System.out.println("Inside readfile, response: " + response);
        return response; 
	}
	
	private int isFileDuplicate(String fileName, String fileExtension){
		int isDuplicate = 0;
		if(Utilities.isNotNull(fileName)){
			try{
				isDuplicate = ImageCRUD.isFileDuplicate(fileName, fileExtension);
			}catch(Exception e){
				isDuplicate = -1;
			}
		}else {
			isDuplicate = -2;
		}

		return isDuplicate;
	}
	
	// If the fileName and fileExtension exists then return the fileCK
	// Else insert a new file record to DB and return the newly inserted fileCK
	private int createImage(String fileName, String fileExtension, String fileImage, String modifyUser) {
		int result = -10;
		if (isFileDuplicate(fileName, fileExtension) > 0){
			try {
				int insertedRec = ImageCRUD.createImage(fileName, fileExtension, /*fileImageByteArray*/fileImage, modifyUser);
				if (insertedRec > 0 ){
					result = insertedRec;
				}
			}catch (SQLException sqle) {
				sqle.printStackTrace();
			}catch (Exception e){
				e.printStackTrace();
			}
		} 
		else { //Image is duplicate
			try {
				int returnCk = ImageCRUD.readFileCk(fileName, fileExtension);
				System.out.println("Inside ImageWS.createImage, file is duplicate, returnCk: " + returnCk);
				if (returnCk > 0 ){
					result = returnCk;
				}
			}catch (SQLException sqle) {
				sqle.printStackTrace();	
			}catch (Exception e){
				e.printStackTrace();
			}
		}
		return result;
	}

	private FMSFile readFileInfo(int fileCk) throws SQLException, Exception{
		FMSFile file = new FMSFile();
		if (fileCk!=0){
			try{
				file = ImageCRUD.readFileInfo(fileCk);
			}catch (SQLException sqle){
				file = null;
				throw sqle;
			}catch (Exception e){
				file = null;
				throw e;
			}
		}
		return file;
	}
	
}
