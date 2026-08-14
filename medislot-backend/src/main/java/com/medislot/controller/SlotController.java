package com.medislot.controller;

import com.medislot.dto.request.SlotRequest;
import com.medislot.dto.request.SlotStatusUpdateRequest;
import com.medislot.dto.response.SlotResponse;
import com.medislot.security.UserPrincipal;
import com.medislot.service.SlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    @GetMapping("/api/doctors/{doctorId}/slots")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<List<SlotResponse>> getSlotsForDoctor(@PathVariable String doctorId) {
        return ResponseEntity.ok(slotService.getSlotsForDoctor(doctorId));
    }

    @GetMapping("/api/doctors/{doctorId}/available-slots")
    public ResponseEntity<List<SlotResponse>> getAvailableSlots(@PathVariable String doctorId) {
        return ResponseEntity.ok(slotService.getAvailableSlotsForDoctor(doctorId));
    }

    @PostMapping("/api/doctors/{doctorId}/slots")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<SlotResponse> createSlot(@PathVariable String doctorId,
                                                     @AuthenticationPrincipal UserPrincipal principal,
                                                     @Valid @RequestBody SlotRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(slotService.createSlot(doctorId, principal.getId(), request));
    }

    @PutMapping("/api/slots/{slotId}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<SlotResponse> updateSlotStatus(@PathVariable String slotId,
                                                           @AuthenticationPrincipal UserPrincipal principal,
                                                           @Valid @RequestBody SlotStatusUpdateRequest request) {
        return ResponseEntity.ok(slotService.updateSlotStatus(slotId, principal.getId(), request));
    }

    @DeleteMapping("/api/slots/{slotId}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<Void> deleteSlot(@PathVariable String slotId,
                                            @AuthenticationPrincipal UserPrincipal principal) {
        slotService.deleteSlot(slotId, principal.getId());
        return ResponseEntity.noContent().build();
    }
}
