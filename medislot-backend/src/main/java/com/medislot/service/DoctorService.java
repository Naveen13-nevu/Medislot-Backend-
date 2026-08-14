package com.medislot.service;

import com.medislot.dto.request.DoctorRequest;
import com.medislot.dto.response.DoctorResponse;

import java.util.List;

public interface DoctorService {
    List<DoctorResponse> getAll();
    DoctorResponse getById(String id);
    DoctorResponse getByUserId(String userId);
    List<DoctorResponse> search(String keyword, String specializationId, Integer minExperience,
                                 Double maxFee, Double minFee);
    List<DoctorResponse> getBySpecialization(String specializationId);
    DoctorResponse create(DoctorRequest request);
    DoctorResponse update(String id, DoctorRequest request);
    void delete(String id);
}
