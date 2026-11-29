package ir.ac.kntu.service.email;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class Email {

    public static void sendVerificationCode(String recipientEmail, String code) {
        Properties prop = System.getProperties();
        prop.setProperty("mail.smtp.host", "smtp.gmail.com");
        prop.setProperty("mail.smtp.port", "587");
        prop.setProperty("mail.smtp.auth", "true");
        prop.setProperty("mail.smtp.starttls.enable", "true");

        String myEmail = "nargessa2016@gmail.com";
        String myPassword = "yshjxektnwxvazjg";

        Session session = Session.getInstance(prop, null);

        try {
            jakarta.mail.Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(myEmail));
            message.setRecipients(jakarta.mail.Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("KNTU Library Verification Code");
            message.setText("Your login verification code is: " + code);


            jakarta.mail.Transport.send(message, myEmail, myPassword);
            System.out.println(" Verification code sent successfully!");

        } catch (MessagingException e) {
            System.out.println(" Failed to send email: " + e.getMessage());
        }
    }
}