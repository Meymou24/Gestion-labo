package com.example.Gestion.Laboratoire.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Gestion.Laboratoire.entities.Medecin;

@Repository
public interface MedecinRepository  extends JpaRepository<Medecin ,Long>{
    
}
