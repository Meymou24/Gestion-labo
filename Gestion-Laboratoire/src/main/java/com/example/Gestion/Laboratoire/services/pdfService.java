package com.example.Gestion.Laboratoire.services;

import com.example.Gestion.Laboratoire.entities.Resultat;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.awt.Color;

@Service
public class pdfService {

    public ByteArrayInputStream genererPdfResultat(Resultat resultat) {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font fontEntete = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLUE);
            Paragraph titre = new Paragraph("LABORATOIRE D'ANALYSES MÉDICALES", fontEntete);
            titre.setAlignment(Element.ALIGN_CENTER);
            document.add(titre);

            Paragraph sousTitre = new Paragraph("Rapport de Résultats", FontFactory.getFont(FontFactory.HELVETICA, 12, Color.GRAY));
            sousTitre.setAlignment(Element.ALIGN_CENTER);
            document.add(sousTitre);
            
            document.add(new Paragraph("\n--------------------------------------------------------------------------------------------------------\n\n"));
            Font fontBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 11);

            document.add(new Paragraph("Informations du Patient :", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY)));
            document.add(new Paragraph("Nom Complet : " + resultat.getDemandeAnalyse().getPatient().getNom() + " " + resultat.getDemandeAnalyse().getPatient().getPrenom(), fontNormal));
            document.add(new Paragraph("Sexe : " + resultat.getDemandeAnalyse().getPatient().getSexe(), fontNormal));
            document.add(new Paragraph("Médecin Prescripteur : Dr. " + resultat.getDemandeAnalyse().getMedecin().getNom(), fontNormal));
            
            document.add(new Paragraph("\n"));
            PdfPTable table = new PdfPTable(4); 
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            PdfPCell cell1 = new PdfPCell(new Phrase("Analyse Demandée", fontBold));
            PdfPCell cell2 = new PdfPCell(new Phrase("Résultat Mesuré", fontBold));
            PdfPCell cell3 = new PdfPCell(new Phrase("Unités", fontBold));
            PdfPCell cell4 = new PdfPCell(new Phrase("Valeurs de Référence", fontBold));
            
            Color couleurEnteteTableau = new Color(230, 240, 250);
            cell1.setBackgroundColor(couleurEnteteTableau);
            cell2.setBackgroundColor(couleurEnteteTableau);
            cell3.setBackgroundColor(couleurEnteteTableau);
            cell4.setBackgroundColor(couleurEnteteTableau);

            table.addCell(cell1);
            table.addCell(cell2);
            table.addCell(cell3);
            table.addCell(cell4);

            String nomAnalyse = "";
            if (resultat.getDemandeAnalyse().getAnalyses() != null && !resultat.getDemandeAnalyse().getAnalyses().isEmpty()) {
                nomAnalyse = resultat.getDemandeAnalyse().getAnalyses().get(0).getNomAnalyse();
            }

            table.addCell(new PdfPCell(new Phrase(nomAnalyse, fontNormal))); 
            table.addCell(new PdfPCell(new Phrase(resultat.getValeurTrouvee(), fontNormal))); 
            table.addCell(new PdfPCell(new Phrase(resultat.getUnite(), fontNormal)));         
            table.addCell(new PdfPCell(new Phrase(resultat.getValeurNormale(), fontNormal))); 

            document.add(table);
            document.add(new Paragraph("\n\n\n"));
            Font fontSignature = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.ITALIC, Color.GRAY);
            Paragraph signature = new Paragraph("Document validé électroniquement par le Responsable du Laboratoire.", fontSignature);
            signature.setAlignment(Element.ALIGN_RIGHT);
            document.add(signature);

            document.close();

        } catch (DocumentException ex) {
            ex.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }
}