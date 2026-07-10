package com.example.Gestion.Laboratoire.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;
@Entity
@Data
public class Analyse {
    @Id
    @GeneratedValue
    private long id;
    private String nomAnalyse;
    private  String valeurNormale;
    private String categorie;
    private String unite;
    private Double prix;
    
}
