package com.example.Gestion.Laboratoire.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.Gestion.Laboratoire.entities.Medecin;
import com.example.Gestion.Laboratoire.repositories.MedecinRepository;

@Service
public class MedecinService {
    private final MedecinRepository medecinRepo;
    public MedecinService(MedecinRepository medecinRepo){
        this.medecinRepo=medecinRepo;
    } 
    public Medecin SaveMedecin(Medecin medecin){
        return medecinRepo.save(medecin);
    }
    // public List<Medecin> findByName(String nom){
    //     return medecinRepo.findByNomContainingIgnoreCase(nom);
    // } 
    public List<Medecin> findAll(){
        return medecinRepo.findAll();
    } 
    public void deleteMedecin(Long id){
        medecinRepo.deleteById(id);
    }

}
