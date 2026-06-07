package com.example.Gestion.Laboratoire.services;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.example.Gestion.Laboratoire.entities.Echantillon;
import com.example.Gestion.Laboratoire.repositories.EchantillonRepository;

@Service
public class EchantillonService {
    private final EchantillonRepository echantillonRepository ;
    public EchantillonService(EchantillonRepository echantillonRepository){
        this.echantillonRepository=echantillonRepository;
    } 
    public Echantillon prelevement(Echantillon echantillon){
        echantillon.setDatePrelevement(LocalDate.now());
        echantillon.setEtat("Prelevé");
        return echantillonRepository.save(echantillon);
    }
    public Echantillon changerEtat(Long id, String nouvelEtat) {
        Echantillon echantillon = echantillonRepository.findById(id).orElse(null);
        if (echantillon != null) {
            echantillon.setEtat(nouvelEtat);             
         return echantillonRepository.save(echantillon);}
         return null;
}}
