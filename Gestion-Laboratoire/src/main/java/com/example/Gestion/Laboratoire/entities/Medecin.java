package com.example.Gestion.Laboratoire.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;
@Entity
@Data
public class Medecin {
    @Id
    @GeneratedValue
    private long id;
    private String nom;
    private String prenom;
    private double tel;
}
