package com.example.Gestion.Laboratoire.services;

import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.entities.Echantillon;
import com.example.Gestion.Laboratoire.entities.Patient;
import com.example.Gestion.Laboratoire.entities.Resultat;
import com.example.Gestion.Laboratoire.repositories.DemandeAnalyseRepository;
import com.example.Gestion.Laboratoire.repositories.EchantillonRepository;
import com.example.Gestion.Laboratoire.repositories.PatientRepository;
import com.example.Gestion.Laboratoire.repositories.ResultatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final DemandeAnalyseRepository demandeAnalyseRepository;
    private final ResultatRepository resultatRepository;
    private final EchantillonRepository echantillonRepository;

    public PatientService(
            PatientRepository patientRepository,
            DemandeAnalyseRepository demandeAnalyseRepository,
            ResultatRepository resultatRepository,
            EchantillonRepository echantillonRepository) {
        this.patientRepository = patientRepository;
        this.demandeAnalyseRepository = demandeAnalyseRepository;
        this.resultatRepository = resultatRepository;
        this.echantillonRepository = echantillonRepository;
    }

    public Patient SavePatient(Patient patient) {
        return patientRepository.save(patient);
    }

    public List<Patient> listAllPatients() {
        return patientRepository.findAll();
    }

    public List<Patient> findByName(String terme) {
        return patientRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(terme, terme);
    }

    public Patient updatePatient(Long id, Patient newPatient) {
        return patientRepository.findById(id)
                .map(oldPatient -> {
                    oldPatient.setNom(newPatient.getNom());
                    oldPatient.setPrenom(newPatient.getPrenom());
                    oldPatient.setDateNaissance(newPatient.getDateNaissance());
                    oldPatient.setTel(newPatient.getTel());
                    oldPatient.setSexe(newPatient.getSexe());
                    return patientRepository.save(oldPatient);
                })
                .orElseThrow(() -> new RuntimeException("Patient introuvable avec l'id : " + id));
    }

    @Transactional
    public void delete(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable avec l'id : " + id));

        List<DemandeAnalyse> demandes =
                demandeAnalyseRepository.findByPatient_IdOrderByDateDemandeDesc(id);

        for (DemandeAnalyse demande : demandes) {
            List<Resultat> resultats = resultatRepository.findByDemandeAnalyseId(demande.getId());
            if (!resultats.isEmpty()) {
                resultatRepository.deleteAll(resultats);
            }

            List<Echantillon> echantillons = echantillonRepository.findByDemandeAn_Id(demande.getId());
            if (!echantillons.isEmpty()) {
                echantillonRepository.deleteAll(echantillons);
            }

            if (demande.getAnalyses() != null) {
                demande.getAnalyses().clear();
            }
            if (demande.getResultats() != null) {
                demande.getResultats().clear();
            }
            demandeAnalyseRepository.save(demande);
            demandeAnalyseRepository.delete(demande);
        }

        patientRepository.delete(patient);
    }

    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient introuvable avec l'id : " + id));
    }
}
