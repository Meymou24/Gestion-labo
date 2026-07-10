package com.example.Gestion.Laboratoire.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Gestion.Laboratoire.dto.PatientHistoriqueEntry;
import com.example.Gestion.Laboratoire.entities.Analyse;
import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.entities.Resultat;
import com.example.Gestion.Laboratoire.repositories.DemandeAnalyseRepository;
import com.example.Gestion.Laboratoire.repositories.ResultatRepository;

@Service
public class PatientHistoriqueService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DemandeAnalyseRepository demandeAnalyseRepository;
    private final ResultatRepository resultatRepository;

    public PatientHistoriqueService(
            DemandeAnalyseRepository demandeAnalyseRepository,
            ResultatRepository resultatRepository) {
        this.demandeAnalyseRepository = demandeAnalyseRepository;
        this.resultatRepository = resultatRepository;
    }

    @Transactional(readOnly = true)
    public List<PatientHistoriqueEntry> getHistoriquePatient(Long patientId) {
        List<DemandeAnalyse> demandes =
                demandeAnalyseRepository.findByPatient_IdOrderByDateDemandeDesc(patientId);
        List<PatientHistoriqueEntry> entries = new ArrayList<>();

        for (DemandeAnalyse demande : demandes) {
            List<Resultat> resultats = resultatRepository.findByDemandeAnalyseId(demande.getId());
            resultats.sort(Comparator.comparingLong(Resultat::getId));

            boolean rapportDisponible = isRapportDisponible(demande, resultats);
            String dateAnalyse = formatDateAnalyse(demande);
            String statut = formatStatut(demande.getStatut());

            if (demande.getAnalyses() == null || demande.getAnalyses().isEmpty()) {
                entries.add(new PatientHistoriqueEntry(
                        demande.getId(),
                        null,
                        "Analyse non spécifiée",
                        dateAnalyse,
                        statut,
                        null,
                        null,
                        null,
                        rapportDisponible
                ));
                continue;
            }

            List<Analyse> analyses = demande.getAnalyses();
            for (int i = 0; i < analyses.size(); i++) {
                Analyse analyse = analyses.get(i);
                Resultat resultat = trouverResultat(resultats, analyse, i);

                entries.add(new PatientHistoriqueEntry(
                        demande.getId(),
                        analyse.getId(),
                        formatNomAnalyse(analyse),
                        dateAnalyse,
                        statut,
                        resultat != null ? resultat.getValeurTrouvee() : null,
                        resultat != null ? resultat.getUnite() : analyse.getUnite(),
                        resultat != null ? resultat.getValeurNormale() : analyse.getValeurNormale(),
                        rapportDisponible
                ));
            }
        }

        return entries;
    }

    private boolean isRapportDisponible(DemandeAnalyse demande, List<Resultat> resultats) {
        if (resultats.isEmpty()) {
            return false;
        }
        String statut = demande.getStatut() != null ? demande.getStatut().toUpperCase() : "";
        boolean termine = statut.contains("TERMINE");
        boolean allFilled = resultats.stream()
                .allMatch(r -> r.getValeurTrouvee() != null && !r.getValeurTrouvee().isBlank());
        return termine && allFilled;
    }

    private Resultat trouverResultat(List<Resultat> resultats, Analyse analyse, int index) {
        for (Resultat resultat : resultats) {
            if (resultat.getAnalyse() != null && resultat.getAnalyse().getId() == analyse.getId()) {
                return resultat;
            }
        }

        for (Resultat resultat : resultats) {
            if (Objects.equals(resultat.getValeurNormale(), analyse.getValeurNormale())
                    && Objects.equals(resultat.getUnite(), analyse.getUnite())) {
                return resultat;
            }
        }

        if (index < resultats.size()) {
            return resultats.get(index);
        }

        return null;
    }

    private String formatDateAnalyse(DemandeAnalyse demande) {
        LocalDate date = demande.getDateAnalyse() != null
                ? demande.getDateAnalyse()
                : demande.getDateDemande();
        return date != null ? date.format(DATE_FORMAT) : "-";
    }

    private String formatStatut(String statut) {
        if (statut == null || statut.isBlank()) {
            return "En attente";
        }
        String s = statut.trim().toUpperCase();
        if (s.contains("TERMINE")) {
            return "Terminé";
        }
        if (s.contains("COURS")) {
            return "En cours";
        }
        return "En attente";
    }

    private String formatNomAnalyse(Analyse analyse) {
        if (analyse.getNomAnalyse() != null && !analyse.getNomAnalyse().isBlank()) {
            return analyse.getNomAnalyse();
        }
        if (analyse.getCategorie() != null && !analyse.getCategorie().isBlank()) {
            return analyse.getCategorie();
        }
        return "Analyse";
    }
}
