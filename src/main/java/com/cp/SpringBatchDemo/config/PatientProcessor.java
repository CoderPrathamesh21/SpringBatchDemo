package com.cp.SpringBatchDemo.config;

import com.cp.SpringBatchDemo.entity.Patient;
import org.springframework.batch.item.ItemProcessor;

public class PatientProcessor implements ItemProcessor<Patient, Patient> {


    @Override
    public Patient process(Patient patient) throws Exception {

        patient.setFirstName(patient.getFirstName().toUpperCase());
        patient.setLastName(patient.getLastName().toUpperCase());
        patient.setBloodGroup(patient.getBloodGroup().toUpperCase());

        return patient;
    }
}
