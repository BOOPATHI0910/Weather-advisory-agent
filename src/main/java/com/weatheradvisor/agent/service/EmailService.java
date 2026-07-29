package com.weatheradvisor.agent.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendWeatherAlert(String email, String city, String alertType, String message) {

        SimpleMailMessage mail = new SimpleMailMessage();

        mail.setFrom("boopathirsk27@gmail.com");
        mail.setTo(email);
        mail.setSubject("[Weather Warning] " + alertType + " Alert in " + city);

        mail.setText(
                "Hello,\n\n" +
                "We detected a " + alertType + " in " + city + ".\n" +
                "Details: " + message + "\n\n" +
                "Please stay safe!\n" +
                "- Weather Advisory Agent"
        );

        mailSender.send(mail);

        System.out.println("========================================================================");
        System.out.println("REAL EMAIL SENT SUCCESSFULLY!");
        System.out.println("========================================================================");
    }
}