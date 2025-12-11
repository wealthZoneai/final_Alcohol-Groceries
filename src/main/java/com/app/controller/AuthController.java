package com.app.controller;


import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.DTO.LoginRequest;
import com.app.DTO.LoginResponse;
import com.app.Security.AppUserDetails;
import com.app.Security.JwtUtils;
import com.app.entity.Admin;
import com.app.entity.User;
import com.app.repository.AdminRepository;
import com.app.repository.UserRepository;
import com.app.service.UserService;


import jakarta.mail.MessagingException;
@RestController
@RequestMapping("/api/Alcohols/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserService userService;
    private final JwtUtils jwtUtil;
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired private AdminRepository adminRepo;
    @Autowired private UserRepository userRepository;

    public AuthController(AuthenticationManager authManager, UserService userService, JwtUtils jwtUtil) {
        this.authManager = authManager;
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    // ===================== REGISTER ======================
    @PostMapping("/register/user")
    public ResponseEntity<String> registerCustomer(@RequestBody Map<String, String> req) throws MessagingException {
        return ResponseEntity.ok(userService.registerUser(
                req.get("username"),
                req.get("email"),
                req.get("password")
        ));
    }

    @PostMapping("/register/admin")
    public ResponseEntity<String> registerAdmin(@RequestBody Map<String, String> req) throws MessagingException {
        return ResponseEntity.ok(userService.registerAdmin(
                req.get("username"),
                req.get("email"),
                req.get("password")
        ));
    }

    // ===================== VERIFY OTP ======================
    @PostMapping("/verify/user")
    public ResponseEntity<String> verifyCustomer(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(userService.verifyUserOtp(req.get("email"), req.get("otp")));
    }

    @PostMapping("/verify/admin")
    public ResponseEntity<String> verifyAdmin(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(userService.verifyAdminOtp(req.get("email"), req.get("otp")));
    }

    // ===================== LOGIN ======================
    @PostMapping("/login")
    public ResponseEntity<?> universalLogin(@RequestBody LoginRequest request) {
        try {
            // Step 1: Detect role based on email
            String role;
            Long id;

            Optional<Admin> adminOpt = adminRepo.findByEmail(request.getEmail());
            Optional<User> userOpt = userRepository.findByEmail(request.getEmail());

            if (adminOpt.isPresent()) {
                role = "ADMIN";
                id = adminOpt.get().getId();
            } else if (userOpt.isPresent()) {
                role = "USER";
                id = userOpt.get().getId();
            } else {
                return ResponseEntity.status(404).body("Email not registered");
            }

            // Step 2: Authenticate using ROLE:EMAIL + password
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(role + ":" + request.getEmail(),
                            request.getPassword())
            );

            // Step 3: Generate JWT
            AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails, role);

            // Step 4: Response
            return ResponseEntity.ok(
                    new LoginResponse(id, token, userDetails.getName(), userDetails.getEmail(), role)
            );

        } catch (AuthenticationException ex) {
            return ResponseEntity.status(401).body("Invalid credentials or account not verified");
        }
    }

//    @PostMapping("/login/admin")
//    public ResponseEntity<?> loginAdmin(@RequestBody LoginRequest req) {
//        return login("ADMIN", req);
//    }
//
//    @PostMapping("/login/user")
//    public ResponseEntity<?> loginUser(@RequestBody LoginRequest req) {
//        return login("USER", req);
//    }
//
//    
//    private ResponseEntity<?> login(String role, LoginRequest request) {
//        try {
//            Authentication authentication = authManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(role + ":" + request.getEmail(), request.getPassword())
//            );
//
//            AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
//            String token = jwtUtil.generateToken(userDetails, role);
//
//            Long id = null;
//
//            switch (role.toUpperCase()) {
//                case "USER":
//                    id = userRepository.findByEmail(userDetails.getEmail())
//                            .orElseThrow(() -> new RuntimeException("Customer not found"))
//                            .getId();
//                    break;
//               
//                case "ADMIN" :
//                    id = adminRepo.findByEmail(userDetails.getEmail()).orElseThrow().getId();
//                        break;
//                
//            }
//
//            return ResponseEntity.ok(new LoginResponse(id, token, userDetails.getName(), userDetails.getEmail()));
//
//        } catch (AuthenticationException ex) {
//            return ResponseEntity.status(401).body("Invalid credentials or account not verified");
//        }
//    }
    
    
    
    
//    private ResponseEntity<?> login(String role, LoginRequest request) {
//
//        try {
//        	
//            Authentication authentication = authManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(
//                            role + ":" + request.getEmail(),
//                            request.getPassword()
//                    )
//            );
//
//            AppUserDetails userDetails = (AppUserDetails) authentication.getPrincipal();
//            String token = jwtUtil.generateToken(userDetails, role);
//
//            Long id = (role.equals("ADMIN"))
//                    ? adminRepo.findByEmail(userDetails.getEmail()).get().getId()
//                    : userRepository.findByEmail(userDetails.getEmail()).get().getId();
//
//            return ResponseEntity.ok(
//                    new LoginResponse(
//                            id,
//                            token,
//                            userDetails.getName(),
//                            userDetails.getEmail()
//                    )
//            );
//
//        } catch (AuthenticationException ex) {
//            return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password"));
//        }
//    }

    // ===================== FORGOT PASSWORD ======================
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody Map<String, String> req) throws MessagingException {
        return ResponseEntity.ok(
                userService.forgotPassword(req.get("role"), req.get("email"))
        );
    }

    // ===================== RESET PASSWORD ======================
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(
                userService.resetPassword(
                        req.get("role"),
                        req.get("email"),
                        req.get("otp"),
                        req.get("newPassword")
                )
        );
    }
}
