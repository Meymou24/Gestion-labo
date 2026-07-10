package com.example.Gestion.Laboratoire.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;

import java.util.List;

@Repository
public interface DemandeAnalyseRepository extends JpaRepository<DemandeAnalyse,Long> {
    List<DemandeAnalyse> findByPatient_IdOrderByDateDemandeDesc(Long patientId);
}
