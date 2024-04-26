package com.fms.crud;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

import javax.imageio.ImageIO;

import com.fms.DBConnection.DBConnection;
import com.fms.dto.FMSFile;
import com.fms.utility.Utilities;

public class ImageCRUD {
	
	public ImageCRUD(){
		
	}
	
	public static int isFileDuplicate(String fileName, String fileExtension) throws SQLException, Exception{
		int retCd = 0;
		Connection dbConn = null;
		try{
			
			dbConn = DBConnection.getConnection();
						
			String sql = "{call FMS_PROC_ATXR_EXISTS(?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	
			statement.setString("fileName", fileName);
			statement.setString("fileExt", fileExtension);
			statement.registerOutParameter("retCd", java.sql.Types.INTEGER); 
			statement.execute();   
			retCd = statement.getInt("retCd");
		}catch (SQLException sqle){
			throw sqle;
		}catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		
		return retCd;
	}
	
	public static int createImage(String fileName, String fileExtension, /*byte[]*/String fileImage, String modifyUser) throws SQLException, Exception{
		int primRec = 0;
		Connection dbConn = null;
		byte[] fileImageByteArray = fileImage.getBytes();
		String fileImageBase64 = Utilities.convertToBase64String(fileImageByteArray);
		try{
			dbConn = DBConnection.getConnection();
						
			String sql = "{call FMS_PROC_ATXR_INSERT(?,?,?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	
			statement.setString("fileName", fileName);
			statement.setString("fileExtension", fileExtension);
			//statement.setBytes("fileImage", fileImage);
			statement.setString("fileImage", fileImageBase64);
			statement.setString("modifyUser", modifyUser);
			statement.registerOutParameter("insertedRec", java.sql.Types.INTEGER); 
			statement.execute();   
			primRec = statement.getInt("insertedRec");
		}catch (SQLException sqle){
			throw sqle;
		}catch (Exception ex){
			
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return primRec;
	}
	
	public static String /*byte[]*/ readFileImage(int fileCK) throws SQLException, Exception{
		//byte[] imageArray = null;
		String imageArray = null;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
						
			PreparedStatement ps=dbConn.prepareStatement("select * from CER_ATXR_ATTACH where ATXR_CK = '" + fileCK + "'");
            ResultSet rs=ps.executeQuery();
            while (rs.next()){
            	//imageArray = rs.getBytes("ATXR_FILE_IMAGE");
            	imageArray = rs.getString("ATXR_FILE_IMAGE");
            }
		}catch (SQLException sqle){
			throw sqle;
		}catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}	
		return imageArray;
	}
	
	public static int readFileCk(String fileName, String fileExt) throws SQLException, Exception {
		int fileCk = 0;
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
			
			String sql = "{call FMS_PROC_ATXR_READ(?,?,?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	
			statement.setString("fileName", fileName);
			statement.setString("fileExt", fileExt);
			statement.registerOutParameter("retFileCk", java.sql.Types.INTEGER); 
			statement.execute();   
			fileCk = statement.getInt("retFileCk");
		}catch (SQLException sqle){
			throw sqle;
		}catch (Exception ex){
			throw ex;
		} finally {
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return fileCk;
	}
	
	public static FMSFile readFileInfo(int fileCk) throws SQLException, Exception {
		FMSFile fmsFile = new FMSFile();
		Connection dbConn = null;
		try{
			dbConn = DBConnection.getConnection();
						
			String sql = "{call FMS_PROC_ATXR_READ_INFO(?)}";
			CallableStatement statement = dbConn.prepareCall(sql);	 
			statement.setInt("fileCk", fileCk);
			ResultSet rs = statement.executeQuery();
			while (rs.next()==true)
			{	fmsFile.setFileCk(rs.getInt("ATXR_CK"));
				fmsFile.setFileName(rs.getString("ATXR_FILE_NAME"));
				fmsFile.setFileExtension(rs.getString("ATXR_FILE_EXTENSION"));			
				String fileImageBase64 = rs.getString("ATXR_FILE_IMAGE");
				fmsFile.setFileImage(fileImageBase64);
			}
		}catch (SQLException sqle){
			throw sqle;
		}catch (Exception ex){
			throw ex;
		}finally{
			if (dbConn!=null){
				dbConn.close();
			}
		}
		return fmsFile;
	}
	public static boolean writeFileToDirectory(String fileDir, String fileName, String fileExt, byte[] fileImage){
		File directory = new File(fileDir.trim());
		if(!directory.canWrite()){
			if(!(directory.exists() && directory.isDirectory())) {
				if (!directory.mkdirs()) {
	                    System.out.println("Directory not created, please contact Administrator.");
	                }
	            }
		}
	   	File file = new File(directory + "\\" + fileName + "." + fileExt);
	   	FileOutputStream fileOutputStream = null;
	   	if (file.exists ()){
	       	file.delete ();
	   	}
	   	try{
			fileOutputStream = new FileOutputStream(file);
			fileOutputStream.write(fileImage);
		   	return true;
	   	} catch (IOException e) {
			e.printStackTrace();
	   	} finally{
		   	if (fileOutputStream != null){
			   try{
				   fileOutputStream.flush();
				   fileOutputStream.close();
			   }catch (IOException e){
				   e.printStackTrace();
			   }
		   	}		
	   	} 
	   	return false;
	}
	public static byte[] readFileFromDirectory(String fileDir, String fileName, String fileExt){
	   byte[] fileContent = null;
	   //Mien Note 4/16/2021: MUST use trim(), as I think the "." + fileExt is the culprit makes ImageIO can't read the file
	   String strFilePath = (fileDir.trim() + "\\" + fileName + "." + fileExt).trim(); 
	   System.out.println("Inside ImageCRUD, readFileFromDirectory, strFilePath: " + strFilePath);
	   try {
		   File file = new File(strFilePath);
		   BufferedImage bImage = null;
		   ByteArrayOutputStream baos = new ByteArrayOutputStream();
		   if (file.exists()){
			   bImage = ImageIO.read(file);
			   ImageIO.write(bImage, "jpg", baos );
			   fileContent = baos.toByteArray();
		   }
	   } catch (IOException e) {
			e.printStackTrace();
	   }
	   
	   System.out.println("Inside ImageCRUD, readFileFromDirectory, fileContent: " + fileContent);
	   return fileContent;
	}

}
