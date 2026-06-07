package com.example.Gestion.Laboratoire.controllers;

import com.example.Gestion.Laboratoire.entities.Analyse;
import com.example.Gestion.Laboratoire.services.AnalyseService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/analyses")
public class AnalyseController {

    private final AnalyseService analyseService;

    public AnalyseController(AnalyseService analyseService) {
        this.analyseService = analyseService;
    }
    @PostMapping
    public Analyse saveAnalyse(@RequestBody Analyse analyse) {
        return analyseService.saveAnalyse(analyse);
    }
    @GetMapping
    public List<Analyse> getAllAnalyses() {
        return analyseService.getAnalyses();
    }
}