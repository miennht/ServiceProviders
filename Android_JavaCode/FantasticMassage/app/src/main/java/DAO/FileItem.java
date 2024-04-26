package DAO;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/**
 * Created by mien.nguyen on 5/11/2017.
 */

public class FileItem implements Serializable {
    @SerializedName("fileCk")
    private int fileCk;
    @SerializedName("fileName")
    private String fileName;
    @SerializedName("fileExtension")
    private String fileExtension;
    @SerializedName("fileImage")
    private String fileImage;
    //private byte[] 	fileImage;
    public FileItem(){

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

    public String/*byte[]*/ getFileImage(){
        return fileImage;
    }

    public void setFileImage(String/*byte[]*/ fileImage){
        this.fileImage = fileImage;
    }
}

