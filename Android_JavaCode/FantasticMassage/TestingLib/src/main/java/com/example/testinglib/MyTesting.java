package com.example.testinglib;

import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class MyTesting {

    public static void main(String[] args) {

        final String username = "roseng0201@gmail.com";
        final String password = "LongBeach@203";

        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "465");
        props.put("mail.smtp.auth", "true");
        //props.put("mail.smtp.starttls.enable", "true"); //TLS

        Session session = Session.getInstance(props,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });
        System.out.println("session: " + session);
        System.out.println("port: " + session.getProperties().getProperty("mail.smtp.port"));
        try {

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress("roseng0201@gmail.com"));
            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse("roseng0102@yahoo.com"));
            message.setSubject("Testing Subject");
            message.setText("Dear Mail Crawler,"
                    + "\n\n No spam to my email, please!");

            Transport.send(message);

            System.out.println("Done");

        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }
}
/*
import java.sql.SQLException;
import java.util.Properties;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
public class MyTesting extends javax.mail.Authenticator{
    protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication("roseng0201@gmail.com", "LongBeach@203");
    }
    public void sendMail(){
        Properties props = System.getProperties();

        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.user", "roseng0201@gmail.com");
        props.put("mail.smtp.password", "LongBeach@203");
        props.put("mail.smtp.port", "465");
        props.put("mail.smtp.auth", true);
        //props.put("mail.smtp.starttls.enable", true);// added this line


        Session session = Session.getInstance(props, this);
        MimeMessage message = new MimeMessage(session);
        System.out.println("Host: "+session.getProperty("mail.smtp.host"));
        System.out.println("Port: "+session.getProperty("mail.smtp.port"));

        // Create the email addresses involved
        try {
            InternetAddress from = new InternetAddress("roseng0201@gmail.com");
            message.setSubject("Yes we can");
            message.setFrom(from);
            message.addRecipients(Message.RecipientType.TO, InternetAddress.parse("roseng0102@yahoo.com"));

            // Create a multi-part to combine the parts
            Multipart multipart = new MimeMultipart("alternative");

            // Create your text message part
            BodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setText("some text to send");

            // Add the text part to the multipart
            multipart.addBodyPart(messageBodyPart);

            // Create the html part
            messageBodyPart = new MimeBodyPart();
            String htmlMessage = "Our html text";
            messageBodyPart.setContent(htmlMessage, "text/html");


            // Add html part to multi part
            multipart.addBodyPart(messageBodyPart);

            // Associate multi-part with message
            message.setContent(multipart);

            // Send message
            Transport transport = session.getTransport("smtp");
            transport.connect("smtp.gmail.com", "roseng0201@gmail.com", "LongBeach@203");
            System.out.println("Transport: "+transport.toString());
            transport.sendMessage(message, message.getAllRecipients());


        } catch (AddressException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (MessagingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws SQLException, Exception {
        MyTesting myTesting = new MyTesting();
        myTesting.sendMail();
    }

}*/

