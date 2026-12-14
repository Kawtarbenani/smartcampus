package com.smartcampus.backend.controller;

import com.smartcampus.backend.dto.DeliberationResponse;
import com.smartcampus.backend.dto.EtudiantResponse;
import com.smartcampus.backend.dto.NoteResponse;
import com.smartcampus.backend.dto.SeanceResponse;
import com.smartcampus.backend.service.EtudiantService;
import com.smartcampus.backend.service.NoteService;
import com.smartcampus.backend.service.PlanificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.smartcampus.backend.service.PdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/etudiant")
@RequiredArgsConstructor
public class EtudiantController {

    private final EtudiantService etudiantService;
    private final NoteService noteService;
    private final PlanificationService planificationService;
    private final PdfService pdfService;

    @GetMapping("/fiche")
    public EtudiantResponse getMaFiche(Authentication authentication) {
        return etudiantService.getMaFiche(authentication.getName());
    }

    @GetMapping("/notes")
    public List<NoteResponse> getMesNotes(Authentication authentication) {
        return noteService.getMesNotesEtudiant(authentication.getName());
    }

    @GetMapping("/deliberations")
    public List<DeliberationResponse> getMesDeliberations(Authentication authentication) {
        return noteService.getMesDeliberationsEtudiant(authentication.getName());
    }

    @GetMapping("/emploi-du-temps")
    public List<SeanceResponse> getMonEmploiDuTemps(Authentication authentication) {
        return planificationService.getEmploiDuTempsEtudiant(authentication.getName());
    }

    @GetMapping("/releve-notes/pdf")
    public ResponseEntity<byte[]> downloadReleveNotesPdf(Authentication authentication) {
        byte[] pdfBytes = pdfService.genererReleveNotesPdf(authentication.getName());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=releve_notes.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}