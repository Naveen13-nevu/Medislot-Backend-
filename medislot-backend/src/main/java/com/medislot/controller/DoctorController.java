package com.medislot.controller;

import com.medislot.dto.request.DoctorRequest;
import com.medislot.dto.response.DoctorResponse;
import com.medislot.security.UserPrincipal;
import com.medislot.service.DoctorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    public ResponseEntity<List<DoctorResponse>> getAll() {
        return ResponseEntity.ok(doctorService.getAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<DoctorResponse>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String specializationId,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Double maxFee,
            @RequestParam(required = false) Double minFee) {
        return ResponseEntity.ok(doctorService.search(keyword, specializationId, minExperience, maxFee, minFee));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<DoctorResponse> getMyDoctorProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(doctorService.getByUserId(principal.getId()));
    }

    @GetMapping("/specialization/{specializationId}")
    public ResponseEntity<List<DoctorResponse>> getBySpecialization(@PathVariable String specializationId) {
        return ResponseEntity.ok(doctorService.getBySpecialization(specializationId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(doctorService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DoctorResponse> create(@Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DoctorResponse> update(@PathVariable String id, @RequestBody DoctorRequest request) {
        return ResponseEntity.ok(doctorService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        doctorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
