package com.example.Gestion.Laboratoire.controllers;

import com.example.Gestion.Laboratoire.entities.Resultat;
import com.example.Gestion.Laboratoire.services.ResultatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/resultats")
public class ResultatController {

    private final ResultatService resultatService;

    public ResultatController(ResultatService resultatService) {
        this.resultatService = resultatService;
    }
    @PutMapping("/{id}/saisir")
    public Resultat saisirValeur(@PathVariable Long id, @RequestParam String valeur) {
        return resultatService.saisirValeur(id, valeur);
    }
}
