package com.example.Gestion.Laboratoire.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientHistoriqueEntry {
    private Long demandeId;
    private Long analyseId;
    private String nomAnalyse;
    private String dateAnalyse;
    private String statut;
    private String resultat;
    private String unite;
    private String valeurReference;
    private boolean rapportDisponible;
}
