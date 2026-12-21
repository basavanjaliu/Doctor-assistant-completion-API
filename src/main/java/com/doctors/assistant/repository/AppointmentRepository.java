package com.doctors.assistant.repository;

import com.doctors.assistant.entity.Appointment;
import com.doctors.assistant.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    boolean existsByDoctorAndAppointmentTimeAndIsBookedTrue(Doctor doctor, LocalDateTime appointmentTime);
}