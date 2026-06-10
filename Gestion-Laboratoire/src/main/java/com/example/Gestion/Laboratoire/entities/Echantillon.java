package com.example.Gestion.Laboratoire.entities;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;
@Entity
@Data
public class Echantillon {
    @Id
    @GeneratedValue
    long id;
    private String code;
    private String type;
    private String etat;
    private LocalDate datePrelevement;
    @ManyToOne
    private DemandeAnalyse demandeAn;
}
