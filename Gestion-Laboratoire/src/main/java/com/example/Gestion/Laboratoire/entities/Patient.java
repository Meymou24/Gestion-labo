package com.example.Gestion.Laboratoire.entities;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;
@Entity
@Data
public class Patient {
    @Id
    @GeneratedValue
    private long id;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String sexe;
    private Double tel;

}
