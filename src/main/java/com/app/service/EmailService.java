package com.app.service;
 
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.mail.SimpleMailMessage;

import org.springframework.mail.javamail.JavaMailSender;

import org.springframework.mail.javamail.MimeMessageHelper;

import org.springframework.stereotype.Service;
 
import jakarta.mail.MessagingException;

import jakarta.mail.internet.MimeMessage;
 
@Service

public class EmailService {
 
    @Autowired

    private JavaMailSender mailSender;
 
    public void sendOtpEmail(String to, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(to);

        message.setSubject("Alcohol&Groceries Email Verification OTP");

        message.setText("Your verification code is: " + otp + "\nThis OTP will expire in 10 minutes.");

        mailSender.send(message);

    }


        /**

         * Send OTP for password reset (HTML format)

         */

        public void sendPasswordResetOtp(String to, String otp) throws MessagingException {

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true);
 
            helper.setTo(to);

            helper.setSubject("Password Reset OTP");

            helper.setText(

                "<h3>Password Reset Request</h3>"

                + "<p>Your OTP for password reset is: <b>" + otp + "</b></p>"

                + "<p>This OTP is valid for 5 minutes.</p>"

                + "<br><p>- Alcohol & Groceries Team</p>",

                true

            );
 
            mailSender.send(message);

        }

        // --------------------------

        // 3️⃣ ORDER CONFIRMATION EMAIL (HTML)

        // --------------------------

        public void sendOrderConfirmationEmail(String to, String username, Long orderId,

                                               Double amount, String paymentMethod, String address)

                throws MessagingException {
 
            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(message, true);
 
            helper.setTo(to);

            helper.setSubject("Order Confirmation - #" + orderId);
 
            String html =

                    "<h2>Order Confirmation</h2>" +

                    "<p>Hello <b>" + username + "</b>,</p>" +

                    "<p>Your order has been placed successfully.</p>" +
 
                    "<h4>Order Details:</h4>" +

                    "<ul>" +

                    "<li><b>Order ID:</b> " + orderId + "</li>" +

                    "<li><b>Total Amount:</b> ₹" + amount + "</li>" +

                    "<li><b>Payment Method:</b> " + paymentMethod + "</li>" +

                    "<li><b>Shipping Address:</b> " + address + "</li>" +

                    "</ul>" +
 
                    "<p>Thank you for shopping with us! ❤️</p>" +

                    "<br><p>— Alcohol & Groceries Team</p>";
 
            helper.setText(html, true);
 
            mailSender.send(message);

        }
 
    }
 
    
 
 
 