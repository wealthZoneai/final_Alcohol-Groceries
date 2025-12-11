package com.app.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileDto {

    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String email;
    private String location;
    private String profileImg;
    // Getters & Setters
}
