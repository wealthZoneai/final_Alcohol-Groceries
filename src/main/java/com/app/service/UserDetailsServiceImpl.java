package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.app.Security.AppUserDetails;
import com.app.entity.Admin;
import com.app.entity.User;
import com.app.repository.AdminRepository;
import com.app.repository.UserRepository;


@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired 
    private UserRepository userRepo;
    @Autowired 
    private AdminRepository adminRepo;
    

    @Override
    public UserDetails loadUserByUsername(String key) throws UsernameNotFoundException {
//    	String role = "USER";
//        String email = key;
//
//        if (key.contains(":")) {
//            String[] parts = key.split(":", 2);
//            role = parts[0].toUpperCase();
//            email = parts[1];
//        }
        String[] parts = key.split(":", 2);
        if (parts.length != 2) {
            throw new UsernameNotFoundException("Invalid login format");
        }

        String role = parts[0];
        String email = parts[1];

        return switch (role.toUpperCase()) {
            case "USER" -> {
                User user = userRepo.findByEmail(email)
                        .orElseThrow(() -> new UsernameNotFoundException("user not found"));
                if (!user.isEnabled()) throw new UsernameNotFoundException("user not verified");
                yield new AppUserDetails(user);
            }
            case "ADMIN" -> {
               Admin admin = adminRepo.findByEmail(email)
                        .orElseThrow(() -> new UsernameNotFoundException("admin not found"));
                if (!admin.isEnabled()) throw new UsernameNotFoundException("admin not verified");
                yield new AppUserDetails(admin);
            }
            
            default -> throw new UsernameNotFoundException("Unknown role: " + role);
        };
    }
}