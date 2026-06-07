package com.example.Gestion.Laboratoire.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
@Entity
public class Medecin {
    @Id
    @GeneratedValue
    long id;
    String nom;
    String prenom;
    double tel;
}
