package com.example.Gestion.Laboratoire.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.Gestion.Laboratoire.entities.Analyse;
import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.entities.Patient;
import com.example.Gestion.Laboratoire.repositories.AnalyseRepository;
import com.example.Gestion.Laboratoire.repositories.DemandeAnalyseRepository;
import com.example.Gestion.Laboratoire.repositories.MedecinRepository;
import com.example.Gestion.Laboratoire.repositories.PatientRepository;

@Service
public class DemandeAnalyseService {
    private final DemandeAnalyseRepository demandeAnalyseRepository;
    private final AnalyseRepository analyseRepository;
    private final PatientRepository patientRepository;
    private final MedecinRepository medecinRepository;

    public DemandeAnalyseService(
            DemandeAnalyseRepository demandeAnalyseRepository,
            AnalyseRepository analyseRepository,
            PatientRepository patientRepository,
            MedecinRepository medecinRepository) {
        this.demandeAnalyseRepository = demandeAnalyseRepository;
        this.analyseRepository = analyseRepository;
        this.patientRepository = patientRepository;
        this.medecinRepository = medecinRepository;
    }

    public DemandeAnalyse createDemande(DemandeAnalyse demande) {
        if (demande.getPatient() == null || demande.getPatient().getId() == 0) {
            throw new RuntimeException("Patient obligatoire pour la prescription.");
        }
        Patient patient = patientRepository.findById(demande.getPatient().getId())
                .orElseThrow(() -> new RuntimeException("Patient introuvable."));
        demande.setPatient(patient);

        if (demande.getMedecin() != null && demande.getMedecin().getId() != 0) {
            medecinRepository.findById(demande.getMedecin().getId())
                    .ifPresent(demande::setMedecin);
        } else {
            demande.setMedecin(null);
        }

        List<Analyse> resolvedAnalyses = new ArrayList<>();
        if (demande.getAnalyses() != null) {
            for (Analyse a : demande.getAnalyses()) {
                analyseRepository.findById(a.getId()).ifPresent(resolvedAnalyses::add);
            }
        }
        if (resolvedAnalyses.isEmpty()) {
            throw new RuntimeException("Au moins une analyse doit être sélectionnée.");
        }
        demande.setAnalyses(resolvedAnalyses);

        demande.setDateDemande(LocalDate.now());
        demande.setStatut("EN ATTENTE");
        double total = 0.0;
        for (Analyse analyse : resolvedAnalyses) {
            if (analyse.getPrix() != null) {
                total += analyse.getPrix();
            }
        }
        demande.setMontantTotale(total);
        return demandeAnalyseRepository.save(demande);
    }

    public List<DemandeAnalyse> findAll() {
        return demandeAnalyseRepository.findAll();
    }

    public DemandeAnalyse findDemandeById(Long id) {
        return demandeAnalyseRepository.findById(id).orElse(null);
    }

    public List<DemandeAnalyse> findByPatientId(Long patientId) {
        return demandeAnalyseRepository.findByPatient_IdOrderByDateDemandeDesc(patientId);
    }
}
