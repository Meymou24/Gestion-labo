package com.example.Gestion.Laboratoire.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.Gestion.Laboratoire.entities.Patient;
import com.example.Gestion.Laboratoire.services.PatientService;

@Controller
@RequestMapping("/patients")
public class PatientController {
     private final PatientService patientService ;
     public PatientController (PatientService patientService){
        this.patientService=patientService;
     }
    @PostMapping()
    public Patient SavePatient(@RequestBody Patient patient){
        return patientService.SavePatient(patient);
    }
    @GetMapping("/recherche")
    public List<Patient> getPatientByName(@RequestParam String nom){
        return patientService.findByName(nom);
    }
    @GetMapping
    public List<Patient> getAllPatients() {
        return patientService.listAllPatients();
    }
}
