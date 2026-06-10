package com.example.Gestion.Laboratoire.services;

import com.example.Gestion.Laboratoire.entities.Echantillon;
import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.repositories.EchantillonRepository;
import com.example.Gestion.Laboratoire.repositories.DemandeAnalyseRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;

@Service
public class EchantillonService {

    private final EchantillonRepository echantillonRepository;
    private final DemandeAnalyseRepository demandeAnalyseRepository; 

    public EchantillonService(EchantillonRepository echantillonRepository, DemandeAnalyseRepository demandeAnalyseRepository) {
        this.echantillonRepository = echantillonRepository;
        this.demandeAnalyseRepository = demandeAnalyseRepository;
    } 

    public Echantillon prelevement(Echantillon echantillon) {
        echantillon.setDatePrelevement(LocalDate.now());
        echantillon.setEtat("Prelevé");
        Echantillon echantillonSauvegarde = echantillonRepository.save(echantillon);

        if (echantillonSauvegarde.getDemandeAn() != null) {
            DemandeAnalyse demande = echantillonSauvegarde.getDemandeAn();
            demande.setStatut("EN_COURS"); 
            demandeAnalyseRepository.save(demande);
        }

        return echantillonSauvegarde;
    }

    public Echantillon changerEtat(Long id, String nouvelEtat) {
        Echantillon echantillon = echantillonRepository.findById(id).orElse(null);
        
        if (echantillon != null) {
            echantillon.setEtat(nouvelEtat);
            
           
            if ("Analysé".equalsIgnoreCase(nouvelEtat) && echantillon.getDemandeAn() != null) {
                DemandeAnalyse demande = echantillon.getDemandeAn();
                demande.setStatut("TERMINE");
                demandeAnalyseRepository.save(demande);
            }
            
            return echantillonRepository.save(echantillon);
        }
        return null;
    }
}