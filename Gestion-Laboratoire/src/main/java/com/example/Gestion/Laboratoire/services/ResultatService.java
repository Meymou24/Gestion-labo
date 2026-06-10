package com.example.Gestion.Laboratoire.services;

import org.springframework.stereotype.Service;

import com.example.Gestion.Laboratoire.entities.Resultat;
import com.example.Gestion.Laboratoire.repositories.ResultatRepository;

@Service
public class ResultatService {
    private final ResultatRepository resultatRepository ;
    public ResultatService(ResultatRepository resultatRepository){
        this.resultatRepository=resultatRepository;
    }
    public Resultat saisirValeur(Long id, String valeurTrouvee) {
        
        Resultat resultat = resultatRepository.findById(id).orElse(null);

        if (resultat != null) {
            resultat.setValeurTrouvee(valeurTrouvee); 
            return resultatRepository.save(resultat);
        }
        return null; 
    }
    public Resultat trouverParId(Long id){
        return resultatRepository.findById(id).orElseThrow(() -> new RuntimeException("Resultat introuvable avec l'id : " + id));
    }

}

