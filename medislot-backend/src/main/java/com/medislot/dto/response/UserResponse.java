package com.medislot.dto.response;

import com.medislot.entity.Gender;
import com.medislot.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Role role;
    private Gender gender;
    private LocalDate dateOfBirth;
    private String address;
    private String profileImage;
    private Instant createdAt;
}
