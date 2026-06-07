package com.example.Gestion.Laboratoire.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.Gestion.Laboratoire.entities.Analyse;
import com.example.Gestion.Laboratoire.repositories.AnalyseRepository;

@Service
public class AnalyseService { 
    final AnalyseRepository analyseRepo;
    public AnalyseService(AnalyseRepository analyseRepo){
        this.analyseRepo=analyseRepo;
    } 
    public Analyse saveAnalyse(Analyse analyse){
        return analyseRepo.save(analyse);
    }
    public List<Analyse> getAnalyses(){
        return analyseRepo.findAll();
    } 
    public void deleteAnalyse(Long id){
        analyseRepo.deleteById(id);
    }
}
