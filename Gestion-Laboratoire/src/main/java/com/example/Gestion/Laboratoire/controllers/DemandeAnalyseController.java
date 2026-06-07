package com.example.Gestion.Laboratoire.controllers;

import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.services.DemandeAnalyseService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/demandes")
public class DemandeAnalyseController {

    private final DemandeAnalyseService demandeAnalyseService;
    public DemandeAnalyseController(DemandeAnalyseService demandeAnalyseService) {
        this.demandeAnalyseService = demandeAnalyseService;
    }
    @PostMapping
    public DemandeAnalyse enregistrerDemande(@RequestBody DemandeAnalyse demandeAnalyse) {
        return demandeAnalyseService.createDemande(demandeAnalyse);
    }
    @GetMapping
    public List<DemandeAnalyse> listerToutesLesDemandes() {
        return demandeAnalyseService.findAll();
    }
    @GetMapping("/{id}")
    public DemandeAnalyse recupererDemandeParId(@PathVariable Long id){
        return demandeAnalyseService.findDemandeById(id);
    }
}