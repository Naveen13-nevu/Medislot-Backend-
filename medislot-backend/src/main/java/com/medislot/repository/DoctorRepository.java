package com.medislot.repository;

import com.medislot.entity.Doctor;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends MongoRepository<Doctor, String> {
    Optional<Doctor> findByUserId(String userId);
    List<Doctor> findBySpecializationId(String specializationId);

    List<Doctor> findByNameContainingIgnoreCase(String name);
}
