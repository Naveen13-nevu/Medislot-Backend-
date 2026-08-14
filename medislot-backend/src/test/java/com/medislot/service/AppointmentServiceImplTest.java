package com.medislot.service;

import com.medislot.dto.request.AppointmentRequest;
import com.medislot.entity.*;
import com.medislot.exception.SlotAlreadyBookedException;
import com.medislot.repository.*;
import com.medislot.service.impl.AppointmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for appointment booking, focused on the double-booking-prevention
 * logic implemented via an atomic MongoDB findAndModify.
 */
@ExtendWith(MockitoExtension.class)
class AppointmentServiceImplTest {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private AppointmentSlotRepository slotRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private UserRepository userRepository;
    @Mock private MongoTemplate mongoTemplate;

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private Doctor doctor;
    private AppointmentSlot slot;

    @BeforeEach
    void setUp() {
        doctor = Doctor.builder().id("doc1").userId("docUser1").name("Dr. Test").build();

        slot = AppointmentSlot.builder()
                .id("slot1")
                .doctorId("doc1")
                .date(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(10, 30))
                .status(SlotStatus.AVAILABLE)
                .build();
    }

    @Test
    void book_succeeds_whenSlotAvailable() {
        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId("doc1");
        request.setSlotId("slot1");
        request.setReason("Routine checkup");

        when(doctorRepository.findById("doc1")).thenReturn(Optional.of(doctor));
        when(slotRepository.findById("slot1")).thenReturn(Optional.of(slot));
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eqClass()))
                .thenReturn(slot);
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.findById(any())).thenReturn(Optional.empty());

        var response = appointmentService.book("patient1", request);

        assertEquals("doc1", response.getDoctorId());
        assertEquals(AppointmentStatus.BOOKED, response.getStatus());
    }

    @Test
    void book_throws_whenSlotAlreadyTaken() {
        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId("doc1");
        request.setSlotId("slot1");
        request.setReason("Routine checkup");

        when(doctorRepository.findById("doc1")).thenReturn(Optional.of(doctor));
        when(slotRepository.findById("slot1")).thenReturn(Optional.of(slot));
        // findAndModify returns null when no document matched status=AVAILABLE (already booked concurrently)
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), eqClass()))
                .thenReturn(null);

        assertThrows(SlotAlreadyBookedException.class,
                () -> appointmentService.book("patient1", request));
    }

    @SuppressWarnings("unchecked")
    private Class<AppointmentSlot> eqClass() {
        return AppointmentSlot.class;
    }
}
