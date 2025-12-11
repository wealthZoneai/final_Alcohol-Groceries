package com.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.app.DTO.UserProfileDto;
import com.app.entity.Items;
import com.app.entity.UserProfile;
import com.app.exception.ResourceNotFoundException;
import com.app.repository.UserProfileRepository;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    @Autowired
    private UserProfileRepository repo;
    
    private UserProfileDto convertToDto(UserProfile profile) {
        UserProfileDto dto = new UserProfileDto();
        dto.setFirstName(profile.getFirstName());
        dto.setLastName(profile.getLastName());
        dto.setPhoneNumber(profile.getPhoneNumber());
        dto.setEmail(profile.getEmail());
        dto.setLocation(profile.getLocation());
        dto.setProfileImg(profile.getProfileImg());
        return dto;
    }

    
    
    @Override
    public UserProfileDto createProfile(Long userId, UserProfileDto dto) {

        // If already exists, prevent duplicate
        if (repo.findByUserId(userId).isPresent()) {
            throw new RuntimeException("Profile already exists for this user");
        }

        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        profile.setFirstName(dto.getFirstName());
        profile.setLastName(dto.getLastName());
        profile.setPhoneNumber(dto.getPhoneNumber());
        profile.setEmail(dto.getEmail());
        profile.setLocation(dto.getLocation());
        profile.setProfileImg(dto.getProfileImg());

        repo.save(profile);

        return convertToDto(profile);
    }


    @Override
    public UserProfileDto getProfile(Long userId) {
        UserProfile profile = repo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        return convertToDto(profile);
    }

    @Override
    public UserProfileDto updateProfile(Long userId, UserProfileDto dto) {

        UserProfile profile = repo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        // ✅ Only update non-null and non-empty fields (Same style as Items update)
        if (dto.getFirstName() != null && !dto.getFirstName().trim().isEmpty()) {
            profile.setFirstName(dto.getFirstName().trim());
        }

        if (dto.getLastName() != null && !dto.getLastName().trim().isEmpty()) {
            profile.setLastName(dto.getLastName().trim());
        }

        if (dto.getPhoneNumber() != null && !dto.getPhoneNumber().trim().isEmpty()) {
            profile.setPhoneNumber(dto.getPhoneNumber().trim());
        }

        if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
            profile.setEmail(dto.getEmail().trim());
        }

        if (dto.getLocation() != null && !dto.getLocation().trim().isEmpty()) {
            profile.setLocation(dto.getLocation().trim());
        }

        if(dto.getProfileImg() !=null && !dto.getProfileImg().trim().isEmpty()) {
        	profile.setProfileImg(dto.getProfileImg().trim());
        }
        UserProfile updated = repo.save(profile);
        return convertToDto(updated);
    }
    
    
    public void deleteUserProfile(Long userId) {
        UserProfile profile = repo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for userId: " + userId));

        repo.delete(profile);
    }



    @Override
    public UserProfileDto deleteProfile(Long userId) {

        UserProfile profile = repo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for userId: " + userId));

        repo.delete(profile);

        return convertToDto(profile);  
    }



}
