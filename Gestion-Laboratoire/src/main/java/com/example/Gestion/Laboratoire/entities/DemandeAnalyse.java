package com.example.Gestion.Laboratoire.entities;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;

import java.util.List;
@Entity
@Data
public class DemandeAnalyse {
    @Id
    @GeneratedValue
    private long id;
    private LocalDate dateDemande;
    private String statut;
    private Double montantTotale;
    @ManyToOne
     private Patient patient;
    @ManyToOne
    private Medecin medecin;
    @OneToMany
    private List<Resultat> resultats;
    @OneToMany
    private List<Analyse> analyses;

}
