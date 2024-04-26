package com.fms.jersey;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;

import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import com.fms.utility.AWS;
import com.fms.utility.Utilities;

@Path("/aws")
public class AWSWS {
	@POST
	@Path("/writefiletos3/")
	@Consumes({MediaType.MULTIPART_FORM_DATA,MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
	@Produces(MediaType.APPLICATION_JSON)
    public String writeFileToAWSBucket(@FormDataParam("file") byte[] fileBitmap,
            			 @FormDataParam("file") FormDataContentDisposition fileMetaData,
            			 @FormDataParam("fileName") String fileName,
            			 @FormDataParam("fileExt") String fileExt,
            			 @FormDataParam("s3BucketName") String s3BucketName){ 
		boolean returnCode = true;
		String response = null;
		returnCode = AWS.writeFileToS3Bucket(s3BucketName, fileName, fileExt, fileBitmap);
		//returnCode = AWS.writeFileToS3Bucket_1(s3BucketName, fileName, fileExt, fileBitmap);
		if (returnCode == true) {
			response = Utilities.constructJSON("writeImageToAWSBucket", true, "Write image to AWS bucket successfully.");
		}else {
			response = Utilities.constructJSON("writeImageToAWSBucket", false, "Error occured, please contact Administrator.");
		}
		return response;
	}
	@POST
	@Path("/readfilefroms3/")
	@Consumes({MediaType.MULTIPART_FORM_DATA,MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON})
	@Produces({MediaType.APPLICATION_OCTET_STREAM})
	//http://fms1-env.eba-gresm3cc.us-west-1.elasticbeanstalk.com/rest/aws/readfilefroms3?fileName=6048&fileExt=jpg&s3BucketName=fms-customer-images
    public Response readFile(@FormDataParam("fileName") String fileName,
            			 	@FormDataParam("fileExt") String fileExt,
            			 	@FormDataParam("s3BucketName") String s3BucketName){ 
		Response response = null;
		if(s3BucketName!=null && fileName!=null && fileExt!=null){
			byte[] fileContent = AWS.readFileFromS3Bucket(s3BucketName, fileName, fileExt);
			//byte[] fileContent = AWS.readFileFromS3Bucket_1(s3BucketName, fileName, fileExt);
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
        System.out.println("Inside readfilefroms3, response: " + response);
        return response; 
	}
}
