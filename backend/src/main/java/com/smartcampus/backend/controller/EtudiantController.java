package com.smartcampus.backend.controller;

import com.smartcampus.backend.dto.EtudiantResponse;
import com.smartcampus.backend.service.EtudiantService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/etudiant")
@RequiredArgsConstructor
public class EtudiantController {

    private final EtudiantService etudiantService;

    @GetMapping("/fiche")
    public EtudiantResponse getMaFiche(Authentication authentication) {
        return etudiantService.getMaFiche(authentication.getName());
    }
}