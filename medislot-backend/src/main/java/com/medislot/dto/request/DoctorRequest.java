package com.medislot.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class DoctorRequest {

    // Required only when admin is creating a brand-new doctor (creates linked user too)
    private String firstName;
    private String lastName;

    @Email(message = "Email must be valid")
    private String email;

    private String password;
    private String phone;

    @NotBlank(message = "Specialization is required")
    private String specializationId;

    @NotBlank(message = "Qualification is required")
    private String qualification;

    @NotNull(message = "Experience is required")
    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experience;

    @NotNull(message = "Consultation fee is required")
    @Positive(message = "Consultation fee must be positive")
    private Double consultationFee;

    @NotBlank(message = "Hospital is required")
    private String hospital;

    private String description;

    private String profileImage;
}
