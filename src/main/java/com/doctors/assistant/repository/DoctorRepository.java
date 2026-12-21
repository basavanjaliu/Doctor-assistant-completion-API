package com.doctors.assistant.repository;

import com.doctors.assistant.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Doctor findByNameIgnoreCase(String name);
}