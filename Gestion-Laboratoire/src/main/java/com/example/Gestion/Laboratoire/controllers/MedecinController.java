package com.example.Gestion.Laboratoire.controllers;

import com.example.Gestion.Laboratoire.entities.Medecin;
import com.example.Gestion.Laboratoire.services.MedecinService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/medecins")
public class MedecinController {

    private final MedecinService medecinService;
    public MedecinController(MedecinService medecinService) {
        this.medecinService = medecinService;
    }
    @PostMapping
    public Medecin saveMedecin(@RequestBody Medecin medecin) {
        // @RequestBody pour intercepter le formulaire du médecin (Nom, Spécialité...)
        return medecinService.SaveMedecin(medecin);
    }
    @GetMapping
    public List<Medecin> getAllMedecins() {
        return medecinService.findAll();
    }
}