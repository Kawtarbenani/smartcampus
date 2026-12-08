package com.smartcampus.backend.controller;

import com.smartcampus.backend.dto.EnseignantModuleResponse;
import com.smartcampus.backend.dto.NoteRequest;
import com.smartcampus.backend.dto.NoteResponse;
import com.smartcampus.backend.dto.SeanceResponse;
import com.smartcampus.backend.service.EnseignantService;
import com.smartcampus.backend.service.NoteService;
import com.smartcampus.backend.dto.EtudiantResponse;
import com.smartcampus.backend.service.PlanificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enseignant")
@RequiredArgsConstructor
public class EnseignantController {

    private final EnseignantService enseignantService;
    private final NoteService noteService;
    private final PlanificationService planificationService;

    @GetMapping("/modules")
    public List<EnseignantModuleResponse> getMesModules(Authentication authentication) {
        return enseignantService.getMesModules(authentication.getName());
    }

    @PostMapping("/notes")
    public NoteResponse saisirNote(Authentication authentication, @RequestBody NoteRequest request) {
        return noteService.saisirOuModifierNote(authentication.getName(), request);
    }

    @GetMapping("/notes/module/{moduleId}")
    public List<NoteResponse> getNotesByModule(@PathVariable Long moduleId) {
        return noteService.getNotesByModule(moduleId);
    }

    @GetMapping("/emploi-du-temps")
    public List<SeanceResponse> getMonEmploiDuTemps(Authentication authentication) {
        return planificationService.getEmploiDuTempsEnseignant(authentication.getName());
    }
    @GetMapping("/modules/{moduleId}/etudiants")
    public List<EtudiantResponse> getEtudiantsByModule(Authentication authentication, @PathVariable Long moduleId) {
        return enseignantService.getEtudiantsByModule(authentication.getName(), moduleId);
    }
}