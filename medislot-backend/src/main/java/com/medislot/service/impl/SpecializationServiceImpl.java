package com.medislot.service.impl;

import com.medislot.dto.request.SpecializationRequest;
import com.medislot.dto.response.SpecializationResponse;
import com.medislot.entity.Specialization;
import com.medislot.exception.BadRequestException;
import com.medislot.exception.ResourceNotFoundException;
import com.medislot.repository.SpecializationRepository;
import com.medislot.service.SpecializationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SpecializationServiceImpl implements SpecializationService {

    private final SpecializationRepository specializationRepository;

    @Override
    public List<SpecializationResponse> getAll() {
        return specializationRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SpecializationResponse getById(String id) {
        Specialization specialization = specializationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialization not found with id: " + id));
        return toResponse(specialization);
    }

    @Override
    public SpecializationResponse create(SpecializationRequest request) {
        if (specializationRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BadRequestException("Specialization already exists: " + request.getName());
        }
        Specialization specialization = Specialization.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        specialization = specializationRepository.save(specialization);
        return toResponse(specialization);
    }

    @Override
    public SpecializationResponse update(String id, SpecializationRequest request) {
        Specialization specialization = specializationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialization not found with id: " + id));
        specialization.setName(request.getName());
        specialization.setDescription(request.getDescription());
        specialization = specializationRepository.save(specialization);
        return toResponse(specialization);
    }

    @Override
    public void delete(String id) {
        if (!specializationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Specialization not found with id: " + id);
        }
        specializationRepository.deleteById(id);
    }

    private SpecializationResponse toResponse(Specialization specialization) {
        return SpecializationResponse.builder()
                .id(specialization.getId())
                .name(specialization.getName())
                .description(specialization.getDescription())
                .createdAt(specialization.getCreatedAt())
                .build();
    }
}
