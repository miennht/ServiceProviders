package com.fms.utility;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.ContainerCredentialsProvider;
import software.amazon.awssdk.auth.credentials.EnvironmentVariableCredentialsProvider;
import software.amazon.awssdk.auth.credentials.InstanceProfileCredentialsProvider;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.waiters.WaiterResponse;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.profiles.ProfileFile;
import software.amazon.awssdk.profiles.ProfileFileSupplier;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.waiters.S3Waiter;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.model.AssumeRoleRequest;
import software.amazon.awssdk.services.sts.model.AssumeRoleResponse;
import software.amazon.awssdk.services.sts.model.Credentials;
import software.amazon.awssdk.services.sts.model.StsException;
import software.amazon.awssdk.services.sts.*;

public class AWS {
	public AWS(){
		
	}
	public static S3Client getS3ByTempCredentials(String roleArn, String roleSessionName){
		Region region = Region.US_WEST_1;
        //Method 1:  Uses the default credentials provider chain
		//This works. Use the aws configure sso command in the AWS CLI to retrieve temporary credentials
		//ProfileCredentialsProvider credentialsProvider = ProfileCredentialsProvider.create();
        
        /* Method 2:  Also use the default credentials provider chain
         * Use this for localhost
         * This works. Use the static profile credentials in the .aws/credentials file. 
		enter command "aws sso login --profile Dev1" --> Accept
		enter command "aws sts get-caller-identity" --> Make sure the caller is Dev1. 
		access this link (https://fantasticmassage.awsapps.com/start/#) to copy the credentials and paste to .aws\credentials file under profile "[DEV1_PowerUserAccess]"
		*/
		
        File file = new File (Utilities.AWS_S3_CREDENTIAL_FILE_PATH);	
    	Path credentialsFilePath = file.toPath();
    	ProfileCredentialsProvider credentialsProvider = ProfileCredentialsProvider
    			    .builder()
    			    .profileFile(ProfileFileSupplier.reloadWhenModified(credentialsFilePath, ProfileFile.Type.CREDENTIALS))
    			    .profileName(Utilities.AWS_S3_CREDENTIAL_PROFILE_NAME)
    			    .build();
		
        S3Client s3 = S3Client.builder()
        		.region(region)
        		.credentialsProvider(credentialsProvider)
                .httpClientBuilder(UrlConnectionHttpClient.builder())
        		.build();
        
		
		/* Method 3: Requesting temporary security credentials using AssumRole method 
		 * To make this code example work, create a Role that you want to assume.
		 * Then define a Trust Relationship in the AWS Console. You can use this as an
		 * example:
		 *
		 * {
		 * "Version": "2012-10-17",
		 * "Statement": [
		 * {
		 * "Effect": "Allow",
		 * "Principal": {
		 * "AWS": "<Specify the ARN of your IAM user you are using in this code
		 * example>"
		 * },
		 * "Action": "sts:AssumeRole"
		 * }
		 * ]
		 * }
		 *
		 * For more information, see "Editing the Trust Relationship for an Existing
		 * Role" in the AWS Directory Service guide.
		 *
		 * Also, set up your development environment, including your credentials.
		 *
		 * For information, see this documentation topic:
		 *
		 * https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/get-started.html
		 */
		/*
        Credentials tempRoleCredentials = assumeRole(roleArn, roleSessionName);
        String key = tempRoleCredentials.accessKeyId();
        String secKey = tempRoleCredentials.secretAccessKey();
        String secToken = tempRoleCredentials.sessionToken();
        S3Client s3 = S3Client.builder()
                .credentialsProvider(StaticCredentialsProvider.create(AwsSessionCredentials.create(key, secKey, secToken)))
                .region(region)
                .build();
        */
		/* Method 4: Making requests temporary credentials of a role for EC2
		 * Use this method for AWS
		 * 
		 */
        /*
		S3Client s3 = S3Client.builder()
			       .credentialsProvider(InstanceProfileCredentialsProvider.create())
			       .build();
		*/
        return s3;
	}
	public static boolean writeFileToS3Bucket(String s3BucketName, String fileName, String fileExt, byte[] fileImage){
        String objectKey = fileName+"."+ fileExt;
        System.out.println("Uploading object " + objectKey +" into bucket " + s3BucketName);
        //System.out.println("Creating bucket...");
        //createBucket(s3,bucketName);
        S3Client s3 = getS3ByTempCredentials(Utilities.AWS_ROLEARN, Utilities.AWS_ROLESESSIONNAME);
        putS3Object_FromByte(s3, s3BucketName, objectKey, fileImage);
        System.out.println("Upload complete");
        System.out.printf("%n");
        s3.close();
		return true;
	}
	public static boolean writeFileToS3Bucket_1(String s3BucketName, String fileName, String fileExt, byte[] fileImage){
        String objectKey = fileName+"."+ fileExt;
        System.out.println("Uploading object " + objectKey +" into bucket " + s3BucketName);
        //System.out.println("Creating bucket...");
        //createBucket(s3,bucketName);
        //S3Client s3 = getS3ByTempCredentials(Utilities.AWS_ROLEARN, Utilities.AWS_ROLESESSIONNAME);
        try {
            Credentials tempRoleCredentials;
            try (StsClient stsClient = StsClient.create()) {
                AssumeRoleRequest roleRequest = AssumeRoleRequest.builder()
                        .roleArn(Utilities.AWS_ROLEARN)
                        .roleSessionName(Utilities.AWS_ROLESESSIONNAME)
                        .build();

                AssumeRoleResponse roleResponse = stsClient.assumeRole(roleRequest);
                tempRoleCredentials = roleResponse.credentials();
            }
            // Use the following temporary credential items for the S3 client.
            String key = tempRoleCredentials.accessKeyId();
            String secKey = tempRoleCredentials.secretAccessKey();
            String secToken = tempRoleCredentials.sessionToken();

            // List all buckets in the account associated with the assumed role
            // by using the temporary credentials retrieved by invoking stsClient.assumeRole().
            StaticCredentialsProvider staticCredentialsProvider = StaticCredentialsProvider.create(
                    AwsSessionCredentials.create(key, secKey, secToken));
            try (S3Client s3 = S3Client.builder()
                    .credentialsProvider(staticCredentialsProvider)
                    .build()) {
                List<Bucket> buckets = s3.listBuckets().buckets();
                for (Bucket bucket : buckets) {
                    System.out.println("bucket name: " + bucket.name());
                }
                putS3Object_FromByte(s3, s3BucketName, objectKey, fileImage);
                System.out.println("Upload complete");
                System.out.printf("%n");
                s3.close();
            }
        } catch (StsException | S3Exception e) {
            System.err.println(e.awsErrorDetails().errorMessage());
            System.exit(1);
        }
        
		return true;
	}
	public static byte[] readFileFromS3Bucket(String s3BucketName, String fileName, String fileExt){
		byte[] fileContent = null;
        String objectKey = fileName+"."+ fileExt;
        System.out.println("Downloading object " + objectKey +" from bucket " + s3BucketName);
        S3Client s3 = getS3ByTempCredentials(Utilities.AWS_ROLEARN, Utilities.AWS_ROLESESSIONNAME);       
        fileContent = getObjectBytes (s3, s3BucketName.trim(), objectKey);
        System.out.println("Download completes, fileContent: " + fileContent);
        s3.close();
		return fileContent;
	}
	public static byte[] readFileFromS3Bucket_1(String s3BucketName, String fileName, String fileExt){
		byte[] fileContent = null;
        String objectKey = fileName+"."+ fileExt;
        try {
            Credentials tempRoleCredentials;
            try (StsClient stsClient = StsClient.create()) {
                AssumeRoleRequest roleRequest = AssumeRoleRequest.builder()
                        .roleArn(Utilities.AWS_ROLEARN)
                        .roleSessionName(Utilities.AWS_ROLESESSIONNAME)
                        .build();

                AssumeRoleResponse roleResponse = stsClient.assumeRole(roleRequest);
                tempRoleCredentials = roleResponse.credentials();
            }
            // Use the following temporary credential items for the S3 client.
            String key = tempRoleCredentials.accessKeyId();
            String secKey = tempRoleCredentials.secretAccessKey();
            String secToken = tempRoleCredentials.sessionToken();

            // List all buckets in the account associated with the assumed role
            // by using the temporary credentials retrieved by invoking stsClient.assumeRole().
            StaticCredentialsProvider staticCredentialsProvider = StaticCredentialsProvider.create(
                    AwsSessionCredentials.create(key, secKey, secToken));
            try (S3Client s3 = S3Client.builder()
                    .credentialsProvider(staticCredentialsProvider)
                    .build()) {
                List<Bucket> buckets = s3.listBuckets().buckets();
                for (Bucket bucket : buckets) {
                    System.out.println("bucket name: " + bucket.name());
                }
                fileContent = getObjectBytes (s3, s3BucketName.trim(), objectKey);
                System.out.println("Download completes, fileContent: " + fileContent);
                s3.close();
            }
        } catch (StsException | S3Exception e) {
            System.err.println(e.awsErrorDetails().errorMessage());
            System.exit(1);
        }       
        
		return fileContent;
	}
	// Create a bucket by using a S3Waiter object
    public static void createBucket( S3Client s3Client, String bucketName) {
        try {
            S3Waiter s3Waiter = s3Client.waiter();
            CreateBucketRequest bucketRequest = CreateBucketRequest.builder()
                .bucket(bucketName)
                .build();

            s3Client.createBucket(bucketRequest);
            HeadBucketRequest bucketRequestWait = HeadBucketRequest.builder()
                .bucket(bucketName)
                .build();

            // Wait until the bucket is created and print out the response.
            WaiterResponse<HeadBucketResponse> waiterResponse = s3Waiter.waitUntilBucketExists(bucketRequestWait);
            waiterResponse.matched().response().ifPresent(System.out::println);
            System.out.println(bucketName +" is ready");

        } catch (S3Exception e) {
            System.err.println(e.awsErrorDetails().errorMessage());
            System.exit(1);
        }
    }
    public static void uploadLocalFile(S3Client s3, String bucketName, String key, String objectPath) {
        PutObjectRequest objectRequest = PutObjectRequest.builder()
            .bucket(bucketName)
            .key(key)
            .build();

        s3.putObject(objectRequest, RequestBody.fromBytes(getObjectFile(objectPath)));
    }
    // snippet-start:[s3.java2.s3_object_upload.main]
    public static String putS3Object_FromPath(S3Client s3, String bucketName, String objectKey, String objectPath) {

        try {
            Map<String, String> metadata = new HashMap<>();
            metadata.put("x-amz-meta-myVal", "test");
            PutObjectRequest putOb = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .metadata(metadata)
                .build();

            PutObjectResponse response = s3.putObject(putOb, RequestBody.fromBytes(getObjectFile(objectPath)));
            return response.eTag();

        } catch (S3Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }

        return "";
    }
    public static String putS3Object_FromByte(S3Client s3, String bucketName, String objectKey, byte[] objectByte) {

        try {
            Map<String, String> metadata = new HashMap<>();
            metadata.put("x-amz-meta-myVal", "test");
            PutObjectRequest putOb = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .metadata(metadata)
                .build();

            PutObjectResponse response = s3.putObject(putOb, RequestBody.fromBytes(objectByte));
            return response.eTag();

        } catch (S3Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }

        return "";
    }
    // Return a byte array.
    private static byte[] getObjectFile(String filePath) {

        FileInputStream fileInputStream = null;
        byte[] bytesArray = null;

        try {
            File file = new File(filePath);
            bytesArray = new byte[(int) file.length()];
            fileInputStream = new FileInputStream(file);
            fileInputStream.read(bytesArray);

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fileInputStream != null) {
                try {
                    fileInputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        return bytesArray;
    }
    private static byte[] getObjectBytes (S3Client s3, String bucketName, String keyName) {
        try {
            GetObjectRequest objectRequest = GetObjectRequest
                .builder()
                .key(keyName)
                .bucket(bucketName)
                .build();

            ResponseBytes<GetObjectResponse> objectBytes = s3.getObjectAsBytes(objectRequest);
            byte[] data = objectBytes.asByteArray();
            return data;
        } catch (S3Exception e) {
            System.err.println(e.awsErrorDetails().errorMessage());
            //System.exit(1);//Note Mien 06/09/2023: System should not exit, this gives user a chance to select another photo in case the photo was NOT in bucket
        }
		return null;
    }
    // snippet-end:[s3.java2.s3_object_upload.main]
    
    private static Credentials assumeRole(String roleArn, String roleSessionName) {
        // The IAM role represented by the roleArn parameter can be assumed by any user in the same account
        // and has read-only permissions when it accesses Amazon S3.
    	// roleArn - The Amazon Resource Name (ARN) of the role to assume (for example, rn:aws:iam::000008047983:role/s3role). \n"+
        // roleSessionName - An identifier for the assumed role session (for example, mysession). \n";
    	 Credentials tempRoleCredentials = null;
    	 
        StsClient stsClient = StsClient.builder()
                .region(Region.US_WEST_1)
                .build();

        try {
            AssumeRoleRequest roleRequest = AssumeRoleRequest.builder()
                    .roleArn(roleArn)
                    .roleSessionName(roleSessionName)
                    .build();

            AssumeRoleResponse roleResponse = stsClient.assumeRole(roleRequest);
            tempRoleCredentials = roleResponse.credentials();

        } catch (StsException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
       
		return tempRoleCredentials;
    }
   
}
