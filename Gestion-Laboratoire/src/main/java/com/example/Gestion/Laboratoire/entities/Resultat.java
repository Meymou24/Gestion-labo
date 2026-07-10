package com.example.Gestion.Laboratoire.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;
@Entity
@Data
public class Resultat {
    @Id
    @GeneratedValue
    private long id;
    private float resultat;
    private String valeurNormale;
    private String valeurTrouvee;
    private String unite;
    @ManyToOne
    private DemandeAnalyse demandeAnalyse;
    @ManyToOne
    private Analyse analyse;
}
