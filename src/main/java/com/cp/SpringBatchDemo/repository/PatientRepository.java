package com.cp.SpringBatchDemo.repository;

import com.cp.SpringBatchDemo.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
}
