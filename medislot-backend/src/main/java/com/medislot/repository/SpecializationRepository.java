package com.medislot.repository;

import com.medislot.entity.Specialization;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SpecializationRepository extends MongoRepository<Specialization, String> {
    Optional<Specialization> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
