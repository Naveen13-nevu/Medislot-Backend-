package com.medislot.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "appointment_slots")
public class AppointmentSlot {

    @Id
    private String id;

    @Indexed
    private String doctorId;

    @Indexed
    private LocalDate date;

    private LocalTime startTime;

    private LocalTime endTime;

    private SlotStatus status;

    @CreatedDate
    private Instant createdAt;
}
