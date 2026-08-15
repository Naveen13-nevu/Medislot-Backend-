package com.medislot.config;

import com.medislot.entity.*;
import com.medislot.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Seeds the database with sample data on first startup so the application is immediately
 * usable in development and demo environments. Controlled by app.seed.enabled (default true).
 *
 * Sample accounts (development password: "Password123"):
 *   admin@medislot.com   / Password123  (ADMIN)
 *   doctor@medislot.com  / Password123  (DOCTOR)
 *   patient@medislot.com / Password123  (PATIENT)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final SpecializationRepository specializationRepository;
    private final AppointmentSlotRepository slotRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    private static final String DEV_PASSWORD = "Naveenkumar@13";

    @Override
    public void run(String... args) {
        if (!seedEnabled) {
            return;
        }
        if (userRepository.count() > 0) {
            log.info("MediSlot: data already present, skipping seed.");
            return;
        }

        log.info("MediSlot: seeding sample data...");

        // --- Specializations ---
        Specialization cardiology = specializationRepository.save(Specialization.builder()
                .name("Cardiology").description("Heart and cardiovascular system").build());
        Specialization dermatology = specializationRepository.save(Specialization.builder()
                .name("Dermatology").description("Skin, hair and nail conditions").build());
        Specialization pediatrics = specializationRepository.save(Specialization.builder()
                .name("Pediatrics").description("Medical care for infants, children and adolescents").build());
        Specialization orthopedics = specializationRepository.save(Specialization.builder()
                .name("Orthopedics").description("Bones, joints, ligaments, tendons and muscles").build());
        Specialization neurology = specializationRepository.save(Specialization.builder()
                .name("Neurology").description("Disorders of the nervous system").build());

        // --- Admin ---
        userRepository.save(User.builder()
                .firstName("Ava").lastName("Admin")
                .email("admin@medislot.com")
                .password(passwordEncoder.encode(DEV_PASSWORD))
                .phone("+1-202-555-0100")
                .role(Role.ADMIN)
                .active(true)
                .build());

        // --- Sample Patient ---
        userRepository.save(User.builder()
                .firstName("Priya").lastName("Patient")
                .email("patient@medislot.com")
                .password(passwordEncoder.encode(DEV_PASSWORD))
                .phone("+1-202-555-0101")
                .role(Role.PATIENT)
                .gender(Gender.FEMALE)
                .dateOfBirth(LocalDate.of(1994, 5, 12))
                .address("221B Baker Street")
                .active(true)
                .build());

        // --- Doctor users + profiles ---
        User doctorUser1 = userRepository.save(User.builder()
                .firstName("Daniel").lastName("Doctor")
                .email("doctor@medislot.com")
                .password(passwordEncoder.encode(DEV_PASSWORD))
                .phone("+1-202-555-0102")
                .role(Role.DOCTOR)
                .gender(Gender.MALE)
                .active(true)
                .build());

        Doctor doctor1 = doctorRepository.save(Doctor.builder()
                .userId(doctorUser1.getId())
                .name("Dr. Daniel Doctor")
                .specializationId(cardiology.getId())
                .specializationName(cardiology.getName())
                .qualification("MD, DM Cardiology")
                .experience(12)
                .consultationFee(75.0)
                .hospital("MediSlot General Hospital")
                .description("Experienced cardiologist specializing in preventive heart care and interventional cardiology.")
                .build());

        User doctorUser2 = userRepository.save(User.builder()
                .firstName("Sarah").lastName("Kim")
                .email("dr.kim@medislot.com")
                .password(passwordEncoder.encode(DEV_PASSWORD))
                .phone("+1-202-555-0103")
                .role(Role.DOCTOR)
                .gender(Gender.FEMALE)
                .active(true)
                .build());

        Doctor doctor2 = doctorRepository.save(Doctor.builder()
                .userId(doctorUser2.getId())
                .name("Dr. Sarah Kim")
                .specializationId(dermatology.getId())
                .specializationName(dermatology.getName())
                .qualification("MD Dermatology")
                .experience(8)
                .consultationFee(60.0)
                .hospital("MediSlot Skin & Care Clinic")
                .description("Board-certified dermatologist focused on medical and cosmetic dermatology.")
                .build());

        User doctorUser3 = userRepository.save(User.builder()
                .firstName("James").lastName("Okafor")
                .email("dr.okafor@medislot.com")
                .password(passwordEncoder.encode(DEV_PASSWORD))
                .phone("+1-202-555-0104")
                .role(Role.DOCTOR)
                .gender(Gender.MALE)
                .active(true)
                .build());

        Doctor doctor3 = doctorRepository.save(Doctor.builder()
                .userId(doctorUser3.getId())
                .name("Dr. James Okafor")
                .specializationId(pediatrics.getId())
                .specializationName(pediatrics.getName())
                .qualification("MD Pediatrics")
                .experience(15)
                .consultationFee(55.0)
                .hospital("MediSlot Children's Hospital")
                .description("Compassionate pediatrician with 15 years of experience caring for children of all ages.")
                .build());

        User doctorUser4 = userRepository.save(User.builder()
                .firstName("Elena").lastName("Rossi")
                .email("dr.rossi@medislot.com")
                .password(passwordEncoder.encode(DEV_PASSWORD))
                .phone("+1-202-555-0105")
                .role(Role.DOCTOR)
                .gender(Gender.FEMALE)
                .active(true)
                .build());

        Doctor doctor4 = doctorRepository.save(Doctor.builder()
                .userId(doctorUser4.getId())
                .name("Dr. Elena Rossi")
                .specializationId(orthopedics.getId())
                .specializationName(orthopedics.getName())
                .qualification("MS Orthopedics")
                .experience(10)
                .consultationFee(65.0)
                .hospital("MediSlot General Hospital")
                .description("Orthopedic surgeon specializing in sports injuries and joint replacement.")
                .build());

        User doctorUser5 = userRepository.save(User.builder()
                .firstName("Marcus").lastName("Lee")
                .email("dr.lee@medislot.com")
                .password(passwordEncoder.encode(DEV_PASSWORD))
                .phone("+1-202-555-0106")
                .role(Role.DOCTOR)
                .gender(Gender.MALE)
                .active(true)
                .build());

        Doctor doctor5 = doctorRepository.save(Doctor.builder()
                .userId(doctorUser5.getId())
                .name("Dr. Marcus Lee")
                .specializationId(neurology.getId())
                .specializationName(neurology.getName())
                .qualification("MD, DM Neurology")
                .experience(18)
                .consultationFee(90.0)
                .hospital("MediSlot Neuro Institute")
                .description("Senior neurologist with expertise in stroke care and movement disorders.")
                .build());

        // --- Sample available slots for the next 5 days for each doctor ---
        List<Doctor> doctors = List.of(doctor1, doctor2, doctor3, doctor4, doctor5);
        LocalTime[] slotTimes = {
                LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0),
                LocalTime.of(14, 0), LocalTime.of(15, 0), LocalTime.of(16, 0)
        };

        for (Doctor doctor : doctors) {
            for (int dayOffset = 1; dayOffset <= 5; dayOffset++) {
                LocalDate date = LocalDate.now().plusDays(dayOffset);
                for (LocalTime start : slotTimes) {
                    slotRepository.save(AppointmentSlot.builder()
                            .doctorId(doctor.getId())
                            .date(date)
                            .startTime(start)
                            .endTime(start.plusMinutes(30))
                            .status(SlotStatus.AVAILABLE)
                            .build());
                }
            }
        }

        log.info("MediSlot: seed complete. Sample accounts use password '{}'.", DEV_PASSWORD);
    }
}
