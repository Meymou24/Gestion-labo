package com.example.Gestion.Laboratoire.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Gestion.Laboratoire.entities.Analyse;
import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.entities.Resultat;
import com.example.Gestion.Laboratoire.repositories.DemandeAnalyseRepository;
import com.example.Gestion.Laboratoire.repositories.ResultatRepository;

@Service
public class ResultatService {
    private final ResultatRepository resultatRepository;
    private final DemandeAnalyseRepository demandeAnalyseRepository;

    public ResultatService(
            ResultatRepository resultatRepository,
            DemandeAnalyseRepository demandeAnalyseRepository) {
        this.resultatRepository = resultatRepository;
        this.demandeAnalyseRepository = demandeAnalyseRepository;
    }

    public void createResultatsForDemande(DemandeAnalyse demande) {
        if (demande == null || demande.getAnalyses() == null || demande.getAnalyses().isEmpty()) {
            return;
        }

        List<Resultat> existing = resultatRepository.findByDemandeAnalyseId(demande.getId());
        if (!existing.isEmpty()) {
            return;
        }

        for (Analyse analyse : demande.getAnalyses()) {
            Resultat resultat = new Resultat();
            resultat.setDemandeAnalyse(demande);
            resultat.setAnalyse(analyse);
            resultat.setValeurNormale(analyse.getValeurNormale());
            resultat.setUnite(analyse.getUnite());
            resultatRepository.save(resultat);
        }
    }

    public Resultat saisirValeur(Long id, String valeurTrouvee) {
        Resultat resultat = resultatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resultat introuvable avec l'id : " + id));

        resultat.setValeurTrouvee(valeurTrouvee);
        Resultat saved = resultatRepository.save(resultat);

        DemandeAnalyse demande = saved.getDemandeAnalyse();
        if (demande != null) {
            List<Resultat> allResultats = resultatRepository.findByDemandeAnalyseId(demande.getId());
            boolean allFilled = allResultats.stream()
                    .allMatch(r -> r.getValeurTrouvee() != null && !r.getValeurTrouvee().isBlank());

            if (allFilled) {
                demande.setStatut("TERMINE");
                if (demande.getDateAnalyse() == null) {
                    demande.setDateAnalyse(LocalDate.now());
                }
                demandeAnalyseRepository.save(demande);
            }
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public Resultat trouverParId(Long id) {
        return resultatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resultat introuvable avec l'id : " + id));
    }

    public List<Resultat> findAll() {
        return resultatRepository.findAll();
    }
}
