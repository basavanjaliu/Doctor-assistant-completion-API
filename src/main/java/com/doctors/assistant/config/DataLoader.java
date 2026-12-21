package com.doctors.assistant.config;

import com.doctors.assistant.entity.Doctor;
import com.doctors.assistant.repository.DoctorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(DoctorRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Doctor("Dr. Smith", "Cardiology", "09:00 - 17:00"));
                repository.save(new Doctor("Dr. Jones", "Dermatology", "10:00 - 16:00"));
                repository.save(new Doctor("Dr. Emily", "Pediatrics", "08:00 - 14:00"));
                repository.save(new Doctor("Dr. Bone", "Orthopedics", "09:00 - 15:00"));
                System.out.println("Doctors data loaded.");
            }
        };
    }
}