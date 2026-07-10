package com.example.Gestion.Laboratoire.controllers;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import com.example.Gestion.Laboratoire.entities.Patient;
import com.example.Gestion.Laboratoire.dto.PatientHistoriqueEntry;
import com.example.Gestion.Laboratoire.services.PatientService;
import com.example.Gestion.Laboratoire.services.PatientHistoriqueService;

@RestController
@RequestMapping("/patients")
public class PatientController {
     private final PatientService patientService;
     private final PatientHistoriqueService patientHistoriqueService;

     public PatientController(PatientService patientService, PatientHistoriqueService patientHistoriqueService) {
        this.patientService = patientService;
        this.patientHistoriqueService = patientHistoriqueService;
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
   @PutMapping("/{id}")
    public Patient updatePatient(@PathVariable Long id, @RequestBody Patient patient) {
    return patientService.updatePatient(id, patient);
}
   @DeleteMapping("/{id}")
   public void delete(@PathVariable Long id){
    patientService.delete(id);
   }

   @GetMapping("/{id}/historique")
   public List<PatientHistoriqueEntry> getPatientHistorique(@PathVariable Long id) {
    patientService.findById(id);
    return patientHistoriqueService.getHistoriquePatient(id);
   }
}
