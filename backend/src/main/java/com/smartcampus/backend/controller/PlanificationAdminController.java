package com.smartcampus.backend.controller;

import com.smartcampus.backend.dto.SeanceRequest;
import com.smartcampus.backend.dto.SeanceResponse;
import com.smartcampus.backend.entity.Salle;
import com.smartcampus.backend.service.PlanificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class PlanificationAdminController {

    private final PlanificationService planificationService;

    // --- SALLES ---
    @GetMapping("/salles")
    public List<Salle> getAllSalles() {
        return planificationService.getAllSalles();
    }

    @PostMapping("/salles")
    public ResponseEntity<Salle> createSalle(@RequestBody Salle salle) {
        return ResponseEntity.status(HttpStatus.CREATED).body(planificationService.createSalle(salle));
    }

    // --- SÉANCES ---
    @GetMapping("/seances")
    public List<SeanceResponse> getAllSeances() {
        return planificationService.getAllSeances();
    }

    @PostMapping("/seances")
    public ResponseEntity<SeanceResponse> planifierSeance(@RequestBody SeanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(planificationService.planifierSeance(request));
    }

    @DeleteMapping("/seances/{id}")
    public ResponseEntity<Void> deleteSeance(@PathVariable Long id) {
        planificationService.deleteSeance(id);
        return ResponseEntity.noContent().build();
    }
}