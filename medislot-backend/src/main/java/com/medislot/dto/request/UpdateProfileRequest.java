package com.medislot.dto.request;

import com.medislot.entity.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateProfileRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @Pattern(regexp = "^[0-9+\\-()\\s]{7,15}$", message = "Phone number is invalid")
    private String phone;

    private Gender gender;

    private LocalDate dateOfBirth;

    private String address;

    private String profileImage;
}
