package utility;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Build;

import androidx.annotation.RequiresApi;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import fantasticmassage.com.R;

public class GMailSender {
    private static String FMS_IMAGES_SUB_DIR = "";
    private Context mContext;
    private static String FMS_MAIL_HOST = "";
    private static String FMS_MAIL_PORT = "";
    private String user;
    private String password;
    private Session session;
    private Multipart multipart;
    private Object IOUtils;

    public GMailSender(Context context, String user, String password) {
        this.mContext = context;
        this.user = user;
        this.password = password;
        FMS_MAIL_HOST = context.getString(R.string.fms_mail_host);
        FMS_MAIL_PORT = context.getString(R.string.fms_mail_port);
        FMS_IMAGES_SUB_DIR = Params.PARAM_FMS_IMAGES_DIR;
        Properties props = new Properties();
        props.put("mail.smtp.host", FMS_MAIL_HOST);
        props.put("mail.smtp.port", FMS_MAIL_PORT);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        this.session = Session.getInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(user, password);
                    }
                });
        //this.session.setDebug(true);
        this.session.setDebug(false);
        this.multipart = new MimeMultipart();
    }
    //WORKING
    @RequiresApi(api = Build.VERSION_CODES.O)
    public synchronized void sendMail(String subject, String body,
                                      String sender, String recipients) throws Exception {
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender));
        message.setSubject(subject);
        System.out.println("Inside sendMail");
        if (recipients.indexOf(',') > 0)
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipients));
        else
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipients));
        //Create the HTML Part
        BodyPart htmlBodyPart = new MimeBodyPart();
        htmlBodyPart.setContent(body, "text/html; charset=UTF-8");
        //Add the body part to multipart
        multipart.addBodyPart(htmlBodyPart); //Add this to make the html email works
        //Set the multipart message to the email message
        message.setContent(multipart);
        // Send message
        Transport.send(message);
        System.out.println("EMail Sent Successfully!!");
    }
    //WORKING
    @RequiresApi(api = Build.VERSION_CODES.O)
    public synchronized void sendHtmlMailWithAttachment(String subject, String body,
                                      String sender, String recipients, String fileName) throws Exception {
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender));
        message.setSubject(subject);
        if (recipients.indexOf(',') > 0)
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipients));
        else
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipients));
        // Get the file location
        File fileDir;
        String absolutePath = null;
        DataSource source;
        //Request permission to obtain the file
        //AndroidFileUtils.requestReadExternalStoragePermission(mContext);
        if (!AndroidFileUtils.isExternalStorageReadOnly()) {
            //To access the directory: Download/AndroidSDK built for x86/Picture/FMSImages/
            fileDir = AndroidFileUtils.getAlbumStorageDir(FMS_IMAGES_SUB_DIR);
            //Mien Note 12/08/2019: Need to get the fileName from designed
            try {
                File file = new File(fileDir + "//" + fileName);
                absolutePath = file.getAbsolutePath();
            } catch(Exception e){
                e.printStackTrace();
            }
        }
        source = new FileDataSource(absolutePath);

        // Create the attachment part
        BodyPart attachmentBodyPart = new MimeBodyPart();
        attachmentBodyPart.setDataHandler(new DataHandler(source));
        attachmentBodyPart.setFileName(absolutePath);
        //Trick is to add the content-id header here
        attachmentBodyPart.setHeader("Content-ID", "image_id");
        multipart.addBodyPart(attachmentBodyPart);
        //Create the HTML Part
        BodyPart htmlBodyPart = new MimeBodyPart();
        htmlBodyPart.setContent(body, "text/html; charset=UTF-8");
        multipart.addBodyPart(htmlBodyPart);
        message.saveChanges();
        //Set the multipart message to the email message
        message.setContent(multipart);
        // Send message
        Transport.send(message);
    }
    //WORKING
    @RequiresApi(api = Build.VERSION_CODES.O)
    public synchronized void sendMailWithEmbbededBanner(String subject, String body,
                                                        String sender, String recipients,
                                                        String fileName, Bitmap bitMap) throws Exception {
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender));
        message.setSubject(subject);
        if (recipients.indexOf(',') > 0)
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipients));
        else
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipients));

        //Mien Note 12/08/2019: Need to get the fileName from a predefined folder
        //Mien Note 07/28/2020: populate the email banner directly in the template using src="file:///android_asset/" DOES NOT work
        File fileDir;
        String absolutePath = null;
        DataSource dataSource;

        //AndroidFileUtils.requestReadExternalStoragePermission(mContext);
        if (!AndroidFileUtils.isExternalStorageReadOnly()) {
            //To access the directory: Download/AndroidSDK built for x86/Picture/FMSImages/
            fileDir = AndroidFileUtils.getAlbumStorageDir(this.FMS_IMAGES_SUB_DIR);
            absolutePath = AndroidFileUtils.writeImage(bitMap, fileDir, fileName);
        }
        dataSource = new FileDataSource(absolutePath);
        //Create the attachment part
        BodyPart attachmentBodyPart = new MimeBodyPart();
        attachmentBodyPart.setDataHandler(new DataHandler(dataSource));
        attachmentBodyPart.setFileName(absolutePath);
        //Trick is to add the content-id header here
        attachmentBodyPart.setHeader("Content-ID", "<image_id>");//The "<" and ">" are required, "image_id" is specified in cid in the html file
        multipart.addBodyPart(attachmentBodyPart);
        //Create the HTML Part
        BodyPart htmlBodyPart = new MimeBodyPart();
        htmlBodyPart.setContent(body, "text/html; charset=UTF-8");
        multipart.addBodyPart(htmlBodyPart);
        //Set the multipart message to the email message
        message.setContent(multipart);
        // Send message
        Transport.send(message);
    }
    //WORKING
    @RequiresApi(api = Build.VERSION_CODES.O)
    public synchronized void sendMailWithManyEmbeddedImage(String subject, String body,
                                                        String sender, String recipients,
                                                        Map<String, String> mapInlineImages) throws Exception {

        System.out.println("Inside sendMail");
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender));
        message.setSubject(subject);
        if (recipients.indexOf(',') > 0)
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipients));
        else
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipients));
        //Create the HTML Part
        BodyPart htmlBodyPart = new MimeBodyPart();
        htmlBodyPart.setContent(body, "text/html; charset=UTF-8");
        multipart.addBodyPart(htmlBodyPart);
        //Add inline image attachments
        if (mapInlineImages != null && mapInlineImages.size() > 0) {
            Set<String> setImageIDs = mapInlineImages.keySet();

            for (String imageId : setImageIDs) {
                MimeBodyPart imagePart = new MimeBodyPart();
                imagePart.setHeader("Content-ID", "<" + imageId + ">");
                imagePart.setDisposition(MimeBodyPart.INLINE);
                String imageFilePath = mapInlineImages.get(imageId);
                try {
                    imagePart.attachFile(imageFilePath);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
                multipart.addBodyPart(imagePart);
            }
        }
        //Set the multipart message to the email message
        message.setContent(multipart);
        // Send message
        Transport.send(message);
        System.out.println("Send EMAIL succesfully");
    }
    //WORKING
    @RequiresApi(api = Build.VERSION_CODES.O)
    public synchronized void sendMailWithEmbeddedImages_ToDifferentReceipients(String subject, String body,
                                                                               String sender, String recipients,
                                                                               Map<String, String> mapInlineImages) throws Exception {

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(sender));
        message.setSubject(subject);
        //Create the HTML Part
        BodyPart htmlBodyPart = new MimeBodyPart();
        htmlBodyPart.setContent(body, "text/html; charset=UTF-8");
        multipart.addBodyPart(htmlBodyPart);
        //Add inline image attachments
        if (mapInlineImages != null && mapInlineImages.size() > 0) {
            Set<String> setImageIDs = mapInlineImages.keySet();
            for (String imageId : setImageIDs) {
                MimeBodyPart imagePart = new MimeBodyPart();
                imagePart.setHeader("Content-ID", "<" + imageId + ">");
                imagePart.setDisposition(MimeBodyPart.INLINE);
                String imageFilePath = mapInlineImages.get(imageId);
                try {
                    imagePart.attachFile(imageFilePath);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
                multipart.addBodyPart(imagePart);
            }
        }
        //Set the multipart message to the email message
        message.setContent(multipart);
        //Send same message to different receipients
        Transport transport = this.session.getTransport();
        transport.connect();
        String[] arrReceipient = recipients.split(",");
        for (String receipient : arrReceipient) {
            InternetAddress[] address = {new InternetAddress(receipient)};
            message.setRecipients(Message.RecipientType.TO, address);
            transport.sendMessage(message, address);
        }

        transport.close();
        System.out.println("Send EMAIL successfully.");
    }

}
