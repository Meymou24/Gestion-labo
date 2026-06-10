package com.example.Gestion.Laboratoire.controllers;

import com.example.Gestion.Laboratoire.entities.Resultat;
import com.example.Gestion.Laboratoire.services.pdfService;
import com.example.Gestion.Laboratoire.services.ResultatService;
import com.example.Gestion.Laboratoire.services.pdfService;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;

@RestController
@RequestMapping("/resultats") 
public class ResultatController {

    private final pdfService pdfService;
    private final ResultatService resultatService;
    public ResultatController(ResultatService resultatService, pdfService pdfService) {
        this.resultatService = resultatService;
        this.pdfService = pdfService;
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<InputStreamResource> telechargerPdfResultat(@PathVariable long id) {
       
        Resultat resultat = resultatService.trouverParId(id); 
        ByteArrayInputStream pdfFlux = pdfService.genererPdfResultat(resultat);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=Rapport_Resultat_" + id + ".pdf");
        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(pdfFlux));
    }

    @PutMapping("/{id}/saisir")
    public Resultat saisirValeur(@PathVariable Long id, @RequestParam String valeur) {
        return resultatService.saisirValeur(id, valeur);
    }
}