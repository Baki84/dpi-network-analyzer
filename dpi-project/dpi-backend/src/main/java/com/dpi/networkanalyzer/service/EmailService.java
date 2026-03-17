package com.dpi.networkanalyzer.service;


import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender){
        this.mailSender = mailSender;
    }

    public void sendThreatAlertEmail(String sourceIp, String destinationIp, String message){

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setTo("shashankshah261@gmail.com");
        mail.setSubject("⚠ DPI Threat Alert Detected");

        String emailBody =
                "Threat Detected in Network\n\n" +
                        "Source IP: " + sourceIp + "\n" +
                        "Destination IP: " + destinationIp + "\n" +
                        "Message: " + message;

        mail.setText(emailBody);

        mailSender.send(mail);
    }
}
