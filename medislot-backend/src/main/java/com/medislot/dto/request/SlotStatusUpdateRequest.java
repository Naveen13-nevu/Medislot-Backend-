package com.medislot.dto.request;

import com.medislot.entity.SlotStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SlotStatusUpdateRequest {

    @NotNull(message = "Status is required")
    private SlotStatus status;
}
