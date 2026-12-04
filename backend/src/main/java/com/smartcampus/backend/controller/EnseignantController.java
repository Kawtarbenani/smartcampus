package com.smartcampus.backend.controller;

import com.smartcampus.backend.dto.EnseignantModuleResponse;
import com.smartcampus.backend.dto.NoteRequest;
import com.smartcampus.backend.dto.NoteResponse;
import com.smartcampus.backend.service.EnseignantService;
import com.smartcampus.backend.service.NoteService;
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
}