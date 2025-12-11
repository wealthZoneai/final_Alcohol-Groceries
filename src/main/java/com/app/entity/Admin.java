package com.app.entity;
import java.time.LocalDateTime;
 
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
 
@Entity
@Getter
@Setter
public class Admin {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    private String username;
    @Column(unique = true)
    private String email;
    private String password;
    private boolean enabled;
 
    private String otp;
    private LocalDateTime otpExpiry;
	public void setVerified(boolean b) {
		// TODO Auto-generated method stub
		
	}
}