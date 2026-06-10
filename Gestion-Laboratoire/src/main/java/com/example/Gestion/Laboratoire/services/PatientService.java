package com.example.Gestion.Laboratoire.services;

import com.example.Gestion.Laboratoire.entities.Patient;
import com.example.Gestion.Laboratoire.repositories.PatientRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }
    public Patient SavePatient(Patient patient) {
        return patientRepository.save(patient);
    }
    public List<Patient> listAllPatients() {
        return patientRepository.findAll();
    }

    public List<Patient> findByName(String nom) {
        return patientRepository.findByNomContainingIgnoreCase(nom);
    } 
    public Patient updatePatient(Long id, Patient newPatient) {
    return patientRepository.findById(id)
            .map(oldPatient -> {
                oldPatient.setNom(newPatient.getNom());
                oldPatient.setPrenom(newPatient.getPrenom());
                oldPatient.setTel(newPatient.getTel());
                oldPatient.setSexe(newPatient.getSexe());
                return patientRepository.save(oldPatient);
            })
            .orElseThrow(() -> new RuntimeException("Patient introuvable avec l'id : " + id));
} 
    public void delete(Long id){
        patientRepository.deleteById(id);
    }
    
}