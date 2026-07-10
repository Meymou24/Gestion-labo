package com.example.Gestion.Laboratoire.controllers;

import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.services.DemandeAnalyseService;
import com.example.Gestion.Laboratoire.services.pdfService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;

@RestController
@RequestMapping("/demandes")
public class DemandeAnalyseController {

    private final DemandeAnalyseService demandeAnalyseService;
    private final pdfService pdfService;

    public DemandeAnalyseController(DemandeAnalyseService demandeAnalyseService, pdfService pdfService) {
        this.demandeAnalyseService = demandeAnalyseService;
        this.pdfService = pdfService;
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
    public DemandeAnalyse recupererDemandeParId(@PathVariable Long id) {
        return demandeAnalyseService.findDemandeById(id);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<InputStreamResource> telechargerPdfDemande(@PathVariable Long id) {
        ByteArrayInputStream pdfFlux = pdfService.genererPdfDemande(id);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=Rapport_Demande_" + id + ".pdf");
        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(pdfFlux));
    }
}
