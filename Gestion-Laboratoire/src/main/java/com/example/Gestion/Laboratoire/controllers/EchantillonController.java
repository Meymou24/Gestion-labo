package com.example.Gestion.Laboratoire.controllers;

import com.example.Gestion.Laboratoire.entities.Echantillon;
import com.example.Gestion.Laboratoire.services.EchantillonService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/echantillons")
public class EchantillonController {

    private final EchantillonService echantillonService;
    public EchantillonController(EchantillonService echantillonService) {
        this.echantillonService = echantillonService;
    }
    @GetMapping
    public List<Echantillon> getAllEchantillons() {
        return echantillonService.findAll();
    }
    @PostMapping
    public Echantillon effectuerPrelevement(@RequestBody Echantillon echantillon) {
        return echantillonService.prelevement(echantillon);
    }
    @PutMapping("/{id}/etat")
    public Echantillon changerStatutTube(@PathVariable Long id, @RequestParam String nouvelEtat) {
        return echantillonService.changerEtat(id, nouvelEtat);
    }
}