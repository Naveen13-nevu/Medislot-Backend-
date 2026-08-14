package com.medislot.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AppointmentRequest {

    @NotBlank(message = "Doctor is required")
    private String doctorId;

    @NotBlank(message = "Slot is required")
    private String slotId;

    @NotBlank(message = "Reason is required")
    private String reason;
}
