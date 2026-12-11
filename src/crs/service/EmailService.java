package crs.service;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File;
import java.util.Properties;
import java.util.Random;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class EmailService {



    public static void sendCustomEmail(String studentid, String subject, String body) {
        String toEmail = getEmailByStudentID(studentid);
        sendEmail(toEmail, subject, body, null);
    }

    public static void sendCustomEmailbyemail(String toEmail, String subject, String body) {
        sendEmail(toEmail, subject, body, null);
    }

    // Sender email credentials
    // Read from environment variables so no credentials are stored in the code.
    // Set CRS_EMAIL_ADDRESS and CRS_EMAIL_APP_PASSWORD before running (see README).
    private static final String FROM_EMAIL = System.getenv("CRS_EMAIL_ADDRESS") != null
            ? System.getenv("CRS_EMAIL_ADDRESS") : "";
    private static final String FROM_PASSWORD = System.getenv("CRS_EMAIL_APP_PASSWORD") != null
            ? System.getenv("CRS_EMAIL_APP_PASSWORD") : "";

    // SMTP setup
    private static Session getSession() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        return Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, FROM_PASSWORD);
            }
        });
    }

    // 1 Account Info Change Notification
    public static void sendAccountUpdateEmail(String toEmail) {
        String subject = "Account Information Updated";
        String body = "Dear Student,\n\nYour account information has been successfully updated.\n\nRegards,\nStudent Portal Team";
        sendEmail(toEmail, subject, body, null);
    }

    // 2️ Password Recovery (send code)
    public static String sendPasswordRecoveryCode(String toEmail, String code) {
        String subject = "Password Recovery Verification Code";
        String body = "Dear Student,\n\nYour password recovery code is: " + code +
                "\n\nPlease use this code to reset your password.\n\nRegards,\nStudent Portal Team";
        sendEmail(toEmail, subject, body, null);
        return code;
    }


    // 3 Find Email
    public static String getEmailByStudentID(String studentID) {
        String filePath = "student_information.txt";
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length > 5 && data[0].equalsIgnoreCase(studentID)) {
                    return data[5];
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 4 Send PDF Report
    public static void sendReportEmail(String studentid, String pdfFilePath) {
        String toEmail = getEmailByStudentID(studentid);
        String subject = "Academic Report / Course Recovery Plan";
        String body = "Dear Student,\n\nPlease find attached your report.\n\nRegards,\nStudent Portal Team";
        sendEmail(toEmail, subject, body, pdfFilePath);
    }

    // to send email
        private static void sendEmail(String toEmail, String subject, String body, String attachmentPath) {
        try {
            Message message = new MimeMessage(getSession());
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);

            // Text body part
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(body);

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);

            // If there's a file to attach
            if (attachmentPath != null) {
                MimeBodyPart attachmentPart = new MimeBodyPart();
                attachmentPart.attachFile(new File(attachmentPath));
                multipart.addBodyPart(attachmentPart);
            }

            message.setContent(multipart);
            Transport.send(message);

            System.out.println(" Email sent successfully to " + toEmail);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

