package com.medislot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResponse {
    private String id;
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String specializationId;
    private String specializationName;
    private String qualification;
    private Integer experience;
    private Double consultationFee;
    private String hospital;
    private String description;
    private String profileImage;
}
