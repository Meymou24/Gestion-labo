package com.example.Gestion.Laboratoire.entities;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
@Entity
public class Patient {
    @Id
    @GeneratedValue
    long id;
    String nom;
    String prenom;
    LocalDate dateNaissance;
    Double tel;

}
