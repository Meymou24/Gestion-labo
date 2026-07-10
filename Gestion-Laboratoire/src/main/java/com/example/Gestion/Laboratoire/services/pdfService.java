package com.example.Gestion.Laboratoire.services;

import com.example.Gestion.Laboratoire.entities.Analyse;
import com.example.Gestion.Laboratoire.entities.DemandeAnalyse;
import com.example.Gestion.Laboratoire.entities.Patient;
import com.example.Gestion.Laboratoire.entities.Resultat;
import com.example.Gestion.Laboratoire.repositories.DemandeAnalyseRepository;
import com.example.Gestion.Laboratoire.repositories.ResultatRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.awt.Color;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class pdfService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final Color BLUE = new Color(30, 64, 175);
    private static final Color LIGHT_BLUE = new Color(230, 240, 250);
    private static final Color BORDER = new Color(200, 210, 220);

    private final ResultatRepository resultatRepository;
    private final DemandeAnalyseRepository demandeAnalyseRepository;

    public pdfService(
            ResultatRepository resultatRepository,
            DemandeAnalyseRepository demandeAnalyseRepository) {
        this.resultatRepository = resultatRepository;
        this.demandeAnalyseRepository = demandeAnalyseRepository;
    }

    @Transactional(readOnly = true)
    public ByteArrayInputStream genererPdfDemande(Long demandeId) {
        DemandeAnalyse demande = demandeAnalyseRepository.findById(demandeId)
                .orElseThrow(() -> new RuntimeException("Demande introuvable avec l'id : " + demandeId));

        List<Resultat> resultats = resultatRepository.findByDemandeAnalyseId(demandeId);
        resultats.sort(Comparator.comparingLong(Resultat::getId));

        if (resultats.isEmpty()) {
            throw new RuntimeException("Aucun résultat disponible pour cette demande.");
        }

        boolean allFilled = resultats.stream()
                .allMatch(r -> r.getValeurTrouvee() != null && !r.getValeurTrouvee().isBlank());
        if (!allFilled) {
            throw new RuntimeException(
                    "Le rapport ne peut être généré que lorsque tous les résultats sont saisis."
            );
        }

        return construirePdf(demande, resultats);
    }

    @Transactional(readOnly = true)
    public ByteArrayInputStream genererPdfResultat(Resultat resultat) {
        DemandeAnalyse demande = resultat.getDemandeAnalyse();
        if (demande == null) {
            throw new RuntimeException("Demande introuvable pour ce résultat.");
        }
        return genererPdfDemande(demande.getId());
    }

    private ByteArrayInputStream construirePdf(DemandeAnalyse demande, List<Resultat> resultats) {
        Document document = new Document(PageSize.A4, 40, 40, 40, 50);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            ajouterEntete(document);
            ajouterMetaRapport(document, demande);
            ajouterInfosPatient(document, demande);
            ajouterTableauResultats(document, demande, resultats);
            ajouterPiedDePage(document);

            document.close();
        } catch (Exception ex) {
            throw new RuntimeException("Erreur lors de la génération du PDF : " + ex.getMessage(), ex);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private void ajouterEntete(Document document) throws Exception {
        PdfPTable header = new PdfPTable(2);
        header.setWidthPercentage(100);
        header.setWidths(new float[]{1.2f, 3f});

        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoCell.setPadding(5f);

        try {
            ClassPathResource resource = new ClassPathResource("labmanager-logo.png");
            if (resource.exists()) {
                try (InputStream stream = resource.getInputStream()) {
                    Image logo = Image.getInstance(stream.readAllBytes());
                    logo.scaleToFit(70, 70);
                    logoCell.addElement(logo);
                }
            }
        } catch (Exception ignored) {
            logoCell.addElement(new Phrase(" "));
        }

        Font titreFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BLUE);
        Font sousTitreFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
        Font infoFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);

        Paragraph blocLabo = new Paragraph();
        blocLabo.add(new Chunk("LABORATOIRE D'ANALYSES MÉDICALES\n", titreFont));
        blocLabo.add(new Chunk("LabManager — Centre d'Examens Biologiques\n", sousTitreFont));
        blocLabo.add(new Chunk("Nouakchott, Mauritanie | Tél : +222 45 00 00 00\n", infoFont));
        blocLabo.add(new Chunk("Email : contact@labmanager.mr", infoFont));

        PdfPCell infoCell = new PdfPCell(blocLabo);
        infoCell.setBorder(Rectangle.NO_BORDER);
        infoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        infoCell.setPaddingLeft(10f);

        header.addCell(logoCell);
        header.addCell(infoCell);
        header.setSpacingAfter(12f);
        document.add(header);

        Paragraph ligne = new Paragraph(" ");
        ligne.setSpacingAfter(4f);
        document.add(ligne);

        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        PdfPCell sepCell = new PdfPCell();
        sepCell.setBorder(Rectangle.BOTTOM);
        sepCell.setBorderColor(BLUE);
        sepCell.setBorderWidth(2f);
        sepCell.setFixedHeight(2f);
        separator.addCell(sepCell);
        separator.setSpacingAfter(14f);
        document.add(separator);
    }

    private void ajouterMetaRapport(Document document, DemandeAnalyse demande) throws DocumentException {
        Font titreRapport = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BLUE);
        Paragraph titre = new Paragraph("COMPTE-RENDU D'ANALYSES BIOLOGIQUES", titreRapport);
        titre.setAlignment(Element.ALIGN_CENTER);
        titre.setSpacingAfter(10f);
        document.add(titre);

        PdfPTable meta = new PdfPTable(2);
        meta.setWidthPercentage(100);
        meta.setWidths(new float[]{1f, 1f});

        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.DARK_GRAY);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

        String numeroRapport = String.format("RAPPORT-%05d", demande.getId());
        String dateEdition = LocalDateTime.now().format(DATETIME_FORMAT);

        ajouterCelluleMeta(meta, "N° de rapport :", numeroRapport, labelFont, valueFont);
        ajouterCelluleMeta(meta, "Date d'édition :", dateEdition, labelFont, valueFont);

        meta.setSpacingAfter(14f);
        document.add(meta);
    }

    private void ajouterInfosPatient(Document document, DemandeAnalyse demande) throws DocumentException {
        Patient patient = demande.getPatient();
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BLUE);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

        Paragraph section = new Paragraph("INFORMATIONS DU PATIENT", sectionFont);
        section.setSpacingAfter(10f);
        document.add(section);

        String nomComplet = formatNomPersonne(patient.getNom(), patient.getPrenom());
        String telephone = patient.getTel() != null ? String.valueOf(patient.getTel().longValue()) : "-";
        String dateNaissance = patient.getDateNaissance() != null
                ? patient.getDateNaissance().format(DATE_FORMAT)
                : "-";
        String sexe = formatSexe(patient.getSexe());

        document.add(ligneInfoPatient("Nom complet :", nomComplet, labelFont, valueFont));
        document.add(ligneInfoPatient("Téléphone :", telephone, labelFont, valueFont));
        document.add(ligneInfoPatient("Date de naissance :", dateNaissance, labelFont, valueFont));
        document.add(ligneInfoPatient("Sexe :", sexe, labelFont, valueFont));

        Paragraph espace = new Paragraph(" ");
        espace.setSpacingAfter(10f);
        document.add(espace);
    }

    private Paragraph ligneInfoPatient(String label, String value, Font labelFont, Font valueFont) {
        Paragraph ligne = new Paragraph();
        ligne.add(new Chunk(label + " ", labelFont));
        ligne.add(new Chunk(value, valueFont));
        ligne.setSpacingAfter(6f);
        return ligne;
    }

    private String formatNomPersonne(String nom, String prenom) {
        String nomFormate = formatMot(nom);
        String prenomFormate = formatMot(prenom);
        if (nomFormate.isBlank()) {
            return prenomFormate;
        }
        if (prenomFormate.isBlank()) {
            return nomFormate;
        }
        return nomFormate + " " + prenomFormate;
    }

    private String formatMot(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return "";
        }
        String lower = valeur.trim().toLowerCase();
        return lower.substring(0, 1).toUpperCase() + lower.substring(1);
    }

    private String formatSexe(String sexe) {
        if (sexe == null || sexe.isBlank()) {
            return "-";
        }
        String s = sexe.trim().toUpperCase();
        if ("M".equals(s)) {
            return "Masculin";
        }
        if ("F".equals(s)) {
            return "Féminin";
        }
        return formatMot(sexe);
    }

    private void ajouterTableauResultats(Document document, DemandeAnalyse demande, List<Resultat> resultats)
            throws DocumentException {
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BLUE);
        Paragraph section = new Paragraph("RÉSULTATS DES ANALYSES", sectionFont);
        section.setSpacingAfter(8f);
        document.add(section);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3f, 2f, 1.5f, 2.5f});

        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BLUE);
        String[] entetes = {"Analyse", "Résultat", "Unité", "Valeurs de référence"};
        for (String entete : entetes) {
            PdfPCell cell = new PdfPCell(new Phrase(entete, headerFont));
            cell.setBackgroundColor(LIGHT_BLUE);
            cell.setBorderColor(BORDER);
            cell.setPadding(8f);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
        Font dataBoldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);

        for (Resultat resultat : resultats) {
            String nomAnalyse = resoudreNomAnalyse(resultat, demande);
            String valeurMesuree = resultat.getValeurTrouvee();
            String unite = resultat.getUnite() != null ? resultat.getUnite() : "-";
            String valeurRef = resultat.getValeurNormale() != null ? resultat.getValeurNormale() : "-";

            ajouterCelluleDonnee(table, nomAnalyse, dataBoldFont, Element.ALIGN_LEFT);
            ajouterCelluleDonnee(table, valeurMesuree, dataBoldFont, Element.ALIGN_CENTER);
            ajouterCelluleDonnee(table, unite, dataFont, Element.ALIGN_CENTER);
            ajouterCelluleDonnee(table, valeurRef, dataFont, Element.ALIGN_CENTER);
        }

        table.setSpacingAfter(20f);
        document.add(table);

        Font noteFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, Color.GRAY);
        Paragraph note = new Paragraph(
                "Note : Les résultats doivent être interprétés par un professionnel de santé "
                        + "en tenant compte du contexte clinique du patient.",
                noteFont
        );
        note.setSpacingAfter(16f);
        document.add(note);
    }

    private void ajouterPiedDePage(Document document) throws DocumentException {
        PdfPTable footer = new PdfPTable(1);
        footer.setWidthPercentage(100);

        Font signatureFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
        Font italicFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);

        Paragraph bloc = new Paragraph();
        bloc.add(new Chunk("Document validé électroniquement\n", signatureFont));
        bloc.add(new Chunk("Responsable du laboratoire — LabManager\n", signatureFont));
        bloc.add(new Chunk(
                "Ce document est confidentiel et destiné exclusivement au patient et à son médecin traitant.",
                italicFont
        ));
        bloc.setAlignment(Element.ALIGN_RIGHT);

        PdfPCell cell = new PdfPCell(bloc);
        cell.setBorder(Rectangle.TOP);
        cell.setBorderColor(BORDER);
        cell.setPaddingTop(12f);
        cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        footer.addCell(cell);

        document.add(footer);
    }

    private void ajouterCelluleMeta(
            PdfPTable table,
            String label,
            String value,
            Font labelFont,
            Font valueFont
    ) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(4f);
        cell.addElement(new Phrase(label + " ", labelFont));
        cell.addElement(new Phrase(value, valueFont));
        table.addCell(cell);
    }

    private void ajouterCelluleDonnee(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorderColor(BORDER);
        cell.setPadding(8f);
        cell.setHorizontalAlignment(align);
        table.addCell(cell);
    }

    private String resoudreNomAnalyse(Resultat resultat, DemandeAnalyse demande) {
        if (resultat.getAnalyse() != null) {
            String nom = formatNomAnalyse(resultat.getAnalyse());
            if (!nom.isBlank()) {
                return nom;
            }
        }

        if (demande.getAnalyses() == null || demande.getAnalyses().isEmpty()) {
            return "Analyse non spécifiée";
        }

        List<Analyse> analyses = demande.getAnalyses();

        for (Analyse analyse : analyses) {
            if (correspondAnalyse(analyse, resultat)) {
                String nom = formatNomAnalyse(analyse);
                if (!nom.isBlank()) {
                    return nom;
                }
            }
        }

        List<Resultat> resultatsDemande = resultatRepository.findByDemandeAnalyseId(demande.getId());
        resultatsDemande.sort(Comparator.comparingLong(Resultat::getId));
        for (int i = 0; i < resultatsDemande.size(); i++) {
            if (resultatsDemande.get(i).getId() == resultat.getId() && i < analyses.size()) {
                String nom = formatNomAnalyse(analyses.get(i));
                if (!nom.isBlank()) {
                    return nom;
                }
            }
        }

        return "Analyse non spécifiée";
    }

    private boolean correspondAnalyse(Analyse analyse, Resultat resultat) {
        return Objects.equals(analyse.getValeurNormale(), resultat.getValeurNormale())
                && Objects.equals(analyse.getUnite(), resultat.getUnite());
    }

    private String formatNomAnalyse(Analyse analyse) {
        if (analyse == null) {
            return "";
        }
        if (analyse.getNomAnalyse() != null && !analyse.getNomAnalyse().isBlank()) {
            return analyse.getNomAnalyse();
        }
        if (analyse.getCategorie() != null && !analyse.getCategorie().isBlank()) {
            return analyse.getCategorie();
        }
        return "";
    }
}
