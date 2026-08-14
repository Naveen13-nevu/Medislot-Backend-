package com.medislot.service;

import com.medislot.dto.request.SpecializationRequest;
import com.medislot.dto.response.SpecializationResponse;

import java.util.List;

public interface SpecializationService {
    List<SpecializationResponse> getAll();
    SpecializationResponse getById(String id);
    SpecializationResponse create(SpecializationRequest request);
    SpecializationResponse update(String id, SpecializationRequest request);
    void delete(String id);
}
