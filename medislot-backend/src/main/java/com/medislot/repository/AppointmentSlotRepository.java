package com.medislot.repository;

import com.medislot.entity.AppointmentSlot;
import com.medislot.entity.SlotStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentSlotRepository extends MongoRepository<AppointmentSlot, String> {
    List<AppointmentSlot> findByDoctorId(String doctorId);
    List<AppointmentSlot> findByDoctorIdAndDate(String doctorId, LocalDate date);
    List<AppointmentSlot> findByDoctorIdAndDateAndStatus(String doctorId, LocalDate date, SlotStatus status);
    List<AppointmentSlot> findByDoctorIdAndStatus(String doctorId, SlotStatus status);
}
