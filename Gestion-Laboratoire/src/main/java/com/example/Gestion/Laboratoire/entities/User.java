package com.example.Gestion.Laboratoire.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
@Entity
public class User {
    @Id
    @GeneratedValue
    long id;
    String nom;
    String email;
    String password;
    @ManyToOne
    private Role role;
}
