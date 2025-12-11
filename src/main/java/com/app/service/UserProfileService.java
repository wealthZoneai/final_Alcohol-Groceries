package com.app.service;

import com.app.DTO.UserProfileDto;

public interface UserProfileService {

    UserProfileDto getProfile(Long userId);

    UserProfileDto createProfile(Long userId, UserProfileDto dto);

    UserProfileDto updateProfile(Long userId, UserProfileDto dto);
    
    UserProfileDto deleteProfile(Long userId);
}
