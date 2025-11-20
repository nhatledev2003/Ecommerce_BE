package com.example.ecommerce_be.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailPaymentService {
    @Autowired
    private JavaMailSender mailSender;

    public void sendPaymentNotification(String toEmail, String orderId, long amount, String currency) {
        String subject = "MoMo Payment Initiated";
        String content = "Dear Customer,\n\nYour payment request has been initiated.\n\n"
                + "Order ID: " + orderId + "\n"
                + "Amount: " + amount + " " + currency + "\n"
                + "Thank you for shopping with us!";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText(content);

        mailSender.send(message);
    }
}
