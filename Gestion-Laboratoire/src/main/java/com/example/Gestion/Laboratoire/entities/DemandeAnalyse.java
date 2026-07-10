package com.example.Gestion.Laboratoire.entities;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Entity
@Data
public class DemandeAnalyse {
    @Id
    @GeneratedValue
    private long id;
    private LocalDate dateDemande;
    private LocalDate dateAnalyse;
    private String statut;
    private Double montantTotale;
    @ManyToOne
    private Patient patient;
    @ManyToOne
    private Medecin medecin;
    @OneToMany
    @JsonIgnore
    private List<Resultat> resultats;
    @ManyToMany
    @JoinTable(
        name = "demande_analyse_analyses",
        joinColumns = @JoinColumn(name = "demande_analyse_id"),
        inverseJoinColumns = @JoinColumn(name = "analyses_id")
    )
    private List<Analyse> analyses;
}
