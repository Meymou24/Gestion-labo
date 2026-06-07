package com.example.Gestion.Laboratoire.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.Gestion.Laboratoire.entities.Analyse;
import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.repositories.AnalyseRepository;
import com.example.Gestion.Laboratoire.repositories.DemandeAnalyseRepository;

@Service
public class DemandeAnalyseService {
    private final DemandeAnalyseRepository demandeAnalyseRepository ;
    private final AnalyseRepository analyseRepository;
    public DemandeAnalyseService(DemandeAnalyseRepository demandeAnalyseRepository,AnalyseRepository analyseRepository){
        this.demandeAnalyseRepository=demandeAnalyseRepository;
        this.analyseRepository=analyseRepository;
    } 
    public DemandeAnalyse createDemande(DemandeAnalyse demande){
        demande.setDateDemande(LocalDate.now());
        demande.setStatus("EN ETTENTE ");
        Double total= 0.0;
        if(demande.getAnalyses()!=null){
            for(Analyse a : demande.getAnalyses()){
                Analyse analyseComplete=analyseRepository.findById(a.getId()).orElse(null);
                if (analyseComplete!=null){
                    total+=analyseComplete.getPrix();
                } 
            } 
        } 
        demande.setMontantTotale(total);
        return demandeAnalyseRepository.save(demande);
    } 
    public List<DemandeAnalyse> findAll(){
        return demandeAnalyseRepository.findAll();
    } 
    public DemandeAnalyse findDemandeById(Long id){
        return demandeAnalyseRepository.findById(id).orElse(null);
    }

}
