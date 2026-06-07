package com.example.Gestion.Laboratoire.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Gestion.Laboratoire.entities.Echantillon;

@Repository
public interface EchantillonRepository  extends JpaRepository<Echantillon,Long>{
     
}
