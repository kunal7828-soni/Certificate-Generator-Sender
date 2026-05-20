package com.certifyflow.email;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.io.File;
import java.util.Properties;

/**
 * Service to send emails with attachments using JavaMail.
 */
public class EmailSenderService {

    private String smtpHost;
    private String smtpPort;
    private String username;
    private String password;

    public EmailSenderService(String smtpHost, String smtpPort, String username, String password) {
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.username = username;
        this.password = password;
    }

    /**
     * Sends an email with an optional certificate attachment.
     *
     * @param toRecipient The email address to send to.
     * @param subject     The subject of the email.
     * @param bodyHtml    The HTML body content.
     * @param attachment  The certificate file to attach (can be null).
     * @throws MessagingException If email sending fails.
     */
    public void sendEmail(String toRecipient, String subject, String bodyHtml, File attachment) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", smtpPort);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toRecipient));
        message.setSubject(subject);

        // Create a multipart message
        Multipart multipart = new MimeMultipart();

        // Part 1: HTML Body
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setContent(bodyHtml, "text/html; charset=utf-8");
        multipart.addBodyPart(textPart);

        // Part 2: Attachment (if provided)
        if (attachment != null && attachment.exists()) {
            MimeBodyPart attachmentPart = new MimeBodyPart();
            try {
                attachmentPart.attachFile(attachment);
                multipart.addBodyPart(attachmentPart);
            } catch (Exception e) {
                throw new MessagingException("Failed to attach file: " + attachment.getName(), e);
            }
        }

        // Set the complete message parts
        message.setContent(multipart);

        // Send message
        Transport.send(message);
    }
}
