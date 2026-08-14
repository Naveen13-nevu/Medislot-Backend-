package com.medislot.service;

import com.medislot.dto.request.SlotRequest;
import com.medislot.dto.request.SlotStatusUpdateRequest;
import com.medislot.dto.response.SlotResponse;

import java.util.List;

public interface SlotService {
    List<SlotResponse> getSlotsForDoctor(String doctorId);
    List<SlotResponse> getAvailableSlotsForDoctor(String doctorId);
    SlotResponse createSlot(String doctorId, String requestingUserId, SlotRequest request);
    SlotResponse updateSlotStatus(String slotId, String requestingUserId, SlotStatusUpdateRequest request);
    void deleteSlot(String slotId, String requestingUserId);
}
