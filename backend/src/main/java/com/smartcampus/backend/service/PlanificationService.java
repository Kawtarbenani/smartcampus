package com.smartcampus.backend.service;

import com.smartcampus.backend.Repository.*;
import com.smartcampus.backend.dto.SeanceRequest;
import com.smartcampus.backend.dto.SeanceResponse;
import com.smartcampus.backend.entity.*;
import com.smartcampus.backend.entity.Module;
import com.smartcampus.backend.exception.ConflitPlanificationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanificationService {

    private final SeanceRepository seanceRepository;
    private final SalleRepository salleRepository;
    private final ModuleRepository moduleRepository;
    private final EnseignantRepository enseignantRepository;
    private final UserRepository userRepository;
    private final EtudiantRepository etudiantRepository;

    // --- SALLES ---
    public List<Salle> getAllSalles() {
        return salleRepository.findAll();
    }

    public Salle createSalle(Salle salle) {
        if (salleRepository.existsByCode(salle.getCode())) {
            throw new IllegalArgumentException("Code salle déjà utilisé");
        }
        return salleRepository.save(salle);
    }

    // --- SÉANCES & DÉTECTION DE CONFLITS ---
    public List<SeanceResponse> getAllSeances() {
        return seanceRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SeanceResponse planifierSeance(SeanceRequest req) {
        if (req.getHeureDebut() == null || req.getHeureFin() == null || !req.getHeureDebut().isBefore(req.getHeureFin())) {
            throw new IllegalArgumentException("L'heure de début doit être strictement antérieure à l'heure de fin.");
        }

        if (seanceRepository.existsConflitSalle(req.getSalleId(), req.getDateSeance(), req.getHeureDebut(), req.getHeureFin())) {
            throw new ConflitPlanificationException("Conflit détecté : la salle est déjà occupée sur ce créneau.");
        }

        if (seanceRepository.existsConflitEnseignant(req.getEnseignantId(), req.getDateSeance(), req.getHeureDebut(), req.getHeureFin())) {
            throw new ConflitPlanificationException("Conflit détecté : l'enseignant assure déjà une séance sur ce créneau.");
        }

        Module module = moduleRepository.findById(req.getModuleId())
                .orElseThrow(() -> new IllegalArgumentException("Module introuvable"));
        Enseignant enseignant = enseignantRepository.findById(req.getEnseignantId())
                .orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));
        Salle salle = salleRepository.findById(req.getSalleId())
                .orElseThrow(() -> new IllegalArgumentException("Salle introuvable"));

        Seance seance = Seance.builder()
                .dateSeance(req.getDateSeance())
                .heureDebut(req.getHeureDebut())
                .heureFin(req.getHeureFin())
                .groupe(req.getGroupe())
                .module(module)
                .enseignant(enseignant)
                .salle(salle)
                .build();

        return toResponse(seanceRepository.save(seance));
    }

    @Transactional
    public void deleteSeance(Long id) {
        seanceRepository.deleteById(id);
    }

    private SeanceResponse toResponse(Seance s) {
        return SeanceResponse.builder()
                .id(s.getId())
                .dateSeance(s.getDateSeance())
                .heureDebut(s.getHeureDebut())
                .heureFin(s.getHeureFin())
                .groupe(s.getGroupe())
                .moduleId(s.getModule().getId())
                .moduleCode(s.getModule().getCode())
                .moduleNom(s.getModule().getNom())
                .enseignantId(s.getEnseignant().getId())
                .enseignantNomComplet(s.getEnseignant().getUser().getPrenom() + " " + s.getEnseignant().getUser().getNom())
                .salleId(s.getSalle().getId())
                .salleCode(s.getSalle().getCode())
                .salleNom(s.getSalle().getNom())
                .build();
    }

    public List<SeanceResponse> getEmploiDuTempsEnseignant(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));
        return seanceRepository.findByEnseignantIdOrderByDateSeanceAscHeureDebutAsc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<SeanceResponse> getEmploiDuTempsEtudiant(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable"));
        Etudiant etudiant = etudiantRepository.findById(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Fiche étudiant introuvable"));

        if (etudiant.getFiliere() == null) {
            return List.of();
        }
        return seanceRepository.findByModuleFiliereIdOrderByDateSeanceAscHeureDebutAsc(etudiant.getFiliere().getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }
}