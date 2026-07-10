package com.example.Gestion.Laboratoire.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import com.example.Gestion.Laboratoire.entities.Patient;

@Repository
public interface PatientRepository extends JpaRepository<Patient,Long>{
    List<Patient> findByNomContainingIgnoreCase(String nom);
    List<Patient> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
}
