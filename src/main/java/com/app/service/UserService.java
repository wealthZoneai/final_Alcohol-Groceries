package com.app.service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import org.springframework.stereotype.Service;

import com.app.entity.Admin;
import com.app.entity.User;
import com.app.repository.AdminRepository;
import com.app.repository.UserRepository;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class UserService {

    
    @Autowired 
    private BCryptPasswordEncoder passwordEncoder;
    @Autowired 
    private EmailService emailService;
    @Autowired
    private UserRepository userRepo;
    @Autowired
    private AdminRepository adminRepo;
   
    @Autowired 
    private JavaMailSender mailSender;

    private final Map<String, String> otpStore = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> otpExpiry = new ConcurrentHashMap<>();
    
    // ===================== USER ======================
    public String registerUser(String username, String email, String password) throws MessagingException {
        if (userRepo.findByEmail(email).isPresent()) {
            return "Email already exists for a Customer account!";
        }

        User c = new User();
        c.setUsername(username);
        c.setEmail(email);
        c.setPassword(passwordEncoder.encode(password));
        c.setEnabled(false);

        // Generate OTP
        String otp = generateOtp();
        otpStore.put(email, otp);

        userRepo.save(c);

        // Send OTP via email
        emailService.sendOtpEmail(email, otp);

        return "OTP sent to your email for verification.";
    }

    public String verifyUserOtp(String email, String otp) {
        User c = userRepo.findByEmail(email).orElseThrow(() -> 
            new IllegalArgumentException("user not found"));

        String savedOtp = otpStore.get(email);
        if (savedOtp == null || !savedOtp.equals(otp)) {
            return "Invalid or expired OTP!";
        }

        c.setEnabled(true);
        userRepo.save(c);
        otpStore.remove(email);

         return "OTP verified! user account activated.";
    }
    
 // ========== ADMIN ==========
    public String registerAdmin(String username, String email, String password) throws MessagingException {

//        if (adminRepo.count() > 0) {
//            throw new RuntimeException("Only one admin account is allowed!");
//        }

     // Generate ONE OTP
        String otp = generateOtp();

        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setOtp(otp);         
        admin.setVerified(false);

        
        otpStore.put(email, otp);
        adminRepo.save(admin);

        
        emailService.sendOtpEmail(email, otp);

        return "Admin registered! Verify OTP sent to email.";
    }
    
    
    public String verifyAdminOtp(String email, String otp) {
        Admin admin = adminRepo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));
 
        String savedOtp = otpStore.get(email);
        if (savedOtp == null || !savedOtp.equals(otp)) {
            return "Invalid or expired OTP!";
        }
 
        admin.setEnabled(true);
        adminRepo.save(admin);
        otpStore.remove(email);
 
        return "OTP verified! Admin account activated.";
    }

   

    // ===================== HELPER METHODS ======================
    private String generateOtp() {
        return String.valueOf(new Random().nextInt(900000) + 1000);
    }


    public String extractEmailFromAuthentication(Authentication authentication) {
        if (authentication == null) return null;

        Object principal = authentication.getPrincipal();

        if (principal instanceof User customer) {
            return customer.getEmail();
        } 

        return null;
    }

 // ===================== FORGOT PASSWORD ======================

    public String forgotPassword(String role, String email) throws MessagingException {
        String otp = String.format("%06d", new Random().nextInt(999999));
        LocalDateTime expiry = LocalDateTime.now().plusMinutes(5);

        switch (role.toUpperCase()) {
            case "USER":
                Optional<User> customer =userRepo.findByEmail(email);
                if (customer.isEmpty()) return "Customer not found!";
                User c = customer.get();
                c.setOtp(otp);
                c.setOtpExpiry(expiry);
                userRepo.save(c);
                sendOtpEmail(email, otp);
                return "OTP sent to your email.";

            
            case "ADMIN":
                Optional<Admin> admin = adminRepo.findByEmail(email);
                if (admin.isEmpty()) return " admin not found!";
                Admin a = admin.get();
                a.setOtp(otp);
                a.setOtpExpiry(expiry);
                adminRepo.save(a);
                sendOtpEmail(email, otp);
                return "OTP sent to your email.";
 
 

            default:
                return "Invalid role type!";
        }
    }

    // ===================== RESET PASSWORD ======================
    public String resetPassword(String role, String email, String otp, String newPassword) {
        LocalDateTime now = LocalDateTime.now();

        switch (role.toUpperCase()) {
            case "USER":
                Optional<User> customer = userRepo.findByEmail(email);
                if (customer.isEmpty()) return "Customer not found!";
                User c = customer.get();
                if (!otp.equals(c.getOtp()) || c.getOtpExpiry().isBefore(now))
                    return "Invalid or expired OTP!";
                c.setPassword(passwordEncoder.encode(newPassword));
                c.setOtp(null);
                c.setOtpExpiry(null);
                userRepo.save(c);
                return "Password reset successful.";

            
                
            case "ADMIN":
                Optional<Admin> admin = adminRepo.findByEmail(email);
                if (admin.isEmpty()) return "Admin not found!";
                Admin a = admin.get();
                if (!otp.equals(a.getOtp()) || a.getOtpExpiry().isBefore(now))
                    return "Invalid or expired OTP!";
                a.setPassword(passwordEncoder.encode(newPassword));
                a.setOtp(null);
                a.setOtpExpiry(null);
                adminRepo.save(a);
                return "Password reset successful.";
 
 

            default:
                return "Invalid role type!";
        }
    
}
 
// ====================== SEND EMAIL ======================
private void sendOtpEmail(String email, String otp) throws MessagingException {
    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message);
    helper.setTo(email);
    helper.setSubject("Password Reset OTP");
    helper.setText("Your OTP for password reset is: " + otp + "\n\nValid for 5 minutes.", true);
    mailSender.send(message);
} 
}