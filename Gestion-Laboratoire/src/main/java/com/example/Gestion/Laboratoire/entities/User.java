package com.example.Gestion.Laboratoire.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;
@Entity
@Data
public class User {
    @Id
    @GeneratedValue
     private long id;
    private String nom;
    private String email;
    private String password;
    @ManyToOne
    private Role role;
}
