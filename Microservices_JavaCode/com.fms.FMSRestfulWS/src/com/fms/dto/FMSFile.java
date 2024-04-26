package com.fms.dto;

public class FMSFile {
	private int 	fileCk;
	private String  fileName, 	
					fileExtension;
	//private byte[] 	fileImage;
	private String 	fileImage;
	public FMSFile(){
		
	}
	
	public FMSFile(int fileCk, String fileName, String fileExtension, String fileImage){
		this.fileCk = fileCk;
		this.fileName = fileName;
		this.fileExtension = fileExtension;
		this.fileImage = fileImage;
	}
	
	public int getFileCk(){
		return fileCk;
	}
	
	public void setFileCk(int fileCk){
		this.fileCk = fileCk;
	}
	
	public String getFileName(){
		return fileName;
	}
	
	public void setFileName(String fileName){
		this.fileName = fileName;
	}
	
	public String getFileExtension(){
		return fileExtension;
	}
	
	public void setFileExtension(String fileExtension){
		this.fileExtension = fileExtension;
	}
	public String /*byte[]*/ getFileImage(){
		return fileImage;
	}
	
	public void setFileImage(/*byte[]*/String fileImage){
		this.fileImage = fileImage;
	}
}
