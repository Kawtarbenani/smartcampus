package com.smartcampus.backend.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.smartcampus.backend.Repository.*;
import com.smartcampus.backend.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfService {

    private final UserRepository userRepository;
    private final EtudiantRepository etudiantRepository;
    private final NoteRepository noteRepository;
    private final DeliberationRepository deliberationRepository;

    public byte[] genererReleveNotesPdf(String etudiantEmail) {
        User user = userRepository.findByEmail(etudiantEmail)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
        Etudiant etudiant = etudiantRepository.findById(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable"));

        List<Note> notes = noteRepository.findByEtudiantId(etudiant.getId());
        List<Deliberation> deliberations = deliberationRepository.findByEtudiantId(etudiant.getId());

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(25, 118, 210));
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

            // En-tête
            Paragraph title = new Paragraph("SMARTCAMPUS — RELEVÉ DE NOTES", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph datePara = new Paragraph("Édité le : " + LocalDate.now(), normalFont);
            datePara.setAlignment(Element.ALIGN_CENTER);
            datePara.setSpacingAfter(20);
            document.add(datePara);

            // Informations Étudiant
            document.add(new Paragraph("Informations de l'étudiant", subtitleFont));
            document.add(new Paragraph("Nom complet : " + user.getPrenom() + " " + user.getNom(), normalFont));
            document.add(new Paragraph("Matricule : " + etudiant.getMatricule(), normalFont));
            document.add(new Paragraph("Email : " + user.getEmail(), normalFont));
            String filiereTxt = etudiant.getFiliere() != null
                    ? etudiant.getFiliere().getCode() + " - " + etudiant.getFiliere().getNom()
                    : "Non affectée";
            document.add(new Paragraph("Filière : " + filiereTxt + " | Année : " + etudiant.getAnnee() + "A", normalFont));
            document.add(Chunk.NEWLINE);

            // Tableau des notes
            document.add(new Paragraph("Détail des Notes par Module", subtitleFont));
            PdfPTable table = new PdfPTable(new float[]{1.5f, 3.5f, 1.2f, 1.2f, 1.3f, 1.5f});
            table.setWidthPercentage(100);
            table.setSpacingBefore(8);
            table.setSpacingAfter(16);

            String[] headers = {"Code", "Module", "Crédits", "CC", "Examen", "Moyenne"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(25, 118, 210));
                cell.setPadding(6);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            if (notes.isEmpty()) {
                PdfPCell emptyCell = new PdfPCell(new Phrase("Aucune note enregistrée.", normalFont));
                emptyCell.setColspan(6);
                emptyCell.setPadding(8);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(emptyCell);
            } else {
                for (Note n : notes) {
                    table.addCell(cell(n.getModule().getCode(), normalFont));
                    table.addCell(cell(n.getModule().getNom(), normalFont));
                    table.addCell(cell(String.valueOf(n.getModule().getCredits()), normalFont));
                    table.addCell(cell(String.valueOf(n.getNoteCc()), normalFont));
                    table.addCell(cell(String.valueOf(n.getNoteExamen()), normalFont));
                    table.addCell(cell(n.getMoyenneModule() + " / 20", boldFont));
                }
            }
            document.add(table);

            // Délibérations semestrielles
            document.add(new Paragraph("Résultats Semestriels (Délibérations)", subtitleFont));
            if (deliberations.isEmpty()) {
                document.add(new Paragraph("Aucune délibération disponible.", normalFont));
            } else {
                for (Deliberation d : deliberations) {
                    String etat = Boolean.TRUE.equals(d.getValidee()) ? "Validé" : "En attente de validation";
                    document.add(new Paragraph(
                            d.getSemestre().getCode() + " (" + d.getSemestre().getAnneeUniversitaire() + ") : "
                                    + "Moyenne = " + d.getMoyenneGenerale() + " / 20 | "
                                    + "Décision : " + d.getStatut() + " (" + etat + ")",
                            boldFont
                    ));
                }
            }

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la génération du PDF", e);
        }
    }

    private PdfPCell cell(String text, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setPadding(5);
        return c;
    }
}