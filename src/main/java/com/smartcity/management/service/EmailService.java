package com.smartcity.management.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("shantunamdare@gmail.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    public void sendOtp(String email, String otp) {
        String subject = "Smart City Registration OTP";
        String body = "Welcome to Smart City Management System!\n\n" +
                "Your One-Time Password (OTP) for registration is: " + otp + "\n\n" +
                "Please use this code to verify your account.\n\n" +
                "Thank you!";
        sendEmail(email, subject, body);
    }
}
