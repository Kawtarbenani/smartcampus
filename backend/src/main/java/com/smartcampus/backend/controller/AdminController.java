package com.smartcampus.backend.controller;

import com.smartcampus.backend.Repository.*;
import com.smartcampus.backend.dto.AdminDashboardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final FiliereRepository filiereRepository;
    private final ModuleRepository moduleRepository;
    private final SeanceRepository seanceRepository;
    private final SalleRepository salleRepository;
    private final DeliberationRepository deliberationRepository;

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() {
        return AdminDashboardResponse.builder()
                .totalEtudiants(etudiantRepository.count())
                .totalEnseignants(enseignantRepository.count())
                .totalFilieres(filiereRepository.count())
                .totalModules(moduleRepository.count())
                .totalSeances(seanceRepository.count())
                .totalSalles(salleRepository.count())
                .totalDeliberations(deliberationRepository.count())
                .build();
    }
}