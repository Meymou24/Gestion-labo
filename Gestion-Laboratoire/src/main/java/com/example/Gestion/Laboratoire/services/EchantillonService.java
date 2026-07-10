package com.example.Gestion.Laboratoire.services;

import com.example.Gestion.Laboratoire.entities.Echantillon;
import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.repositories.EchantillonRepository;
import com.example.Gestion.Laboratoire.repositories.DemandeAnalyseRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class EchantillonService {

    private final EchantillonRepository echantillonRepository;
    private final DemandeAnalyseRepository demandeAnalyseRepository;
    private final ResultatService resultatService;

    public EchantillonService(
            EchantillonRepository echantillonRepository,
            DemandeAnalyseRepository demandeAnalyseRepository,
            ResultatService resultatService) {
        this.echantillonRepository = echantillonRepository;
        this.demandeAnalyseRepository = demandeAnalyseRepository;
        this.resultatService = resultatService;
    }

    public Echantillon prelevement(Echantillon echantillon) {
        if (echantillon.getDemandeAn() == null) {
            throw new RuntimeException("La demande d'analyse est obligatoire.");
        }

        DemandeAnalyse demande = demandeAnalyseRepository.findById(echantillon.getDemandeAn().getId())
                .orElseThrow(() -> new RuntimeException("Demande introuvable."));

        echantillon.setDemandeAn(demande);

        if (echantillon.getCode() == null || echantillon.getCode().isBlank()) {
            echantillon.setCode("LAB-" + demande.getId() + "-" + System.currentTimeMillis());
        }

        echantillon.setDatePrelevement(LocalDate.now());
        echantillon.setEtat("Prelevé");
        Echantillon echantillonSauvegarde = echantillonRepository.save(echantillon);

        demande.setStatut("EN_COURS");
        demandeAnalyseRepository.save(demande);
        resultatService.createResultatsForDemande(demande);

        return echantillonSauvegarde;
    }

    public Echantillon changerEtat(Long id, String nouvelEtat) {
        Echantillon echantillon = echantillonRepository.findById(id).orElse(null);

        if (echantillon != null) {
            echantillon.setEtat(nouvelEtat);
            return echantillonRepository.save(echantillon);
        }
        return null;
    }

    public List<Echantillon> findAll() {
        return echantillonRepository.findAll();
    }
}
