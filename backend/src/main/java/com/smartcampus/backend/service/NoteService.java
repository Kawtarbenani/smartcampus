package com.smartcampus.backend.service;

import com.smartcampus.backend.Repository.*;
import com.smartcampus.backend.dto.DeliberationResponse;
import com.smartcampus.backend.dto.NoteRequest;
import com.smartcampus.backend.dto.NoteResponse;
import com.smartcampus.backend.entity.*;
import com.smartcampus.backend.entity.Module;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final DeliberationRepository deliberationRepository;
    private final EtudiantRepository etudiantRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final AffectationRepository affectationRepository;

    @Transactional
    public NoteResponse saisirOuModifierNote(String enseignantEmail, NoteRequest req) {
        if (req.getNoteCc() == null || req.getNoteExamen() == null
                || req.getNoteCc() < 0 || req.getNoteCc() > 20
                || req.getNoteExamen() < 0 || req.getNoteExamen() > 20) {
            throw new IllegalArgumentException("Notes invalides (0 a 20)");
        }

        User profUser = userRepository.findByEmail(enseignantEmail)
                .orElseThrow(() -> new IllegalArgumentException("Enseignant introuvable"));

        boolean estAffecte = affectationRepository.findByEnseignantId(profUser.getId()).stream()
                .anyMatch(a -> a.getModule().getId().equals(req.getModuleId()));
        if (!estAffecte) {
            throw new IllegalArgumentException("Module non affecte a cet enseignant");
        }

        Etudiant etudiant = etudiantRepository.findById(req.getEtudiantId())
                .orElseThrow(() -> new IllegalArgumentException("Etudiant introuvable"));
        Module module = moduleRepository.findById(req.getModuleId())
                .orElseThrow(() -> new IllegalArgumentException("Module introuvable"));

        double moyenneModule = arrondir(req.getNoteCc() * 0.4 + req.getNoteExamen() * 0.6);

        Note note = noteRepository.findByEtudiantIdAndModuleId(etudiant.getId(), module.getId())
                .orElse(Note.builder().etudiant(etudiant).module(module).build());

        note.setNoteCc(req.getNoteCc());
        note.setNoteExamen(req.getNoteExamen());
        note.setMoyenneModule(moyenneModule);

        Note saved = noteRepository.save(note);
        recalculerDeliberation(etudiant, module.getSemestre());

        return toNoteResponse(saved);
    }

    private void recalculerDeliberation(Etudiant etudiant, Semestre semestre) {
        List<Note> notesSemestre = noteRepository.findByEtudiantIdAndModuleSemestreId(etudiant.getId(), semestre.getId());
        if (notesSemestre.isEmpty()) return;

        double sommePonderee = 0.0;
        int totalCredits = 0;
        for (Note n : notesSemestre) {
            int credits = n.getModule().getCredits();
            sommePonderee += n.getMoyenneModule() * credits;
            totalCredits += credits;
        }

        double moyenneGenerale = totalCredits > 0 ? arrondir(sommePonderee / totalCredits) : 0.0;
        String statut = moyenneGenerale >= 10.0 ? "ADMIS" : "RATTRAPAGE";

        Deliberation delib = deliberationRepository.findByEtudiantIdAndSemestreId(etudiant.getId(), semestre.getId())
                .orElse(Deliberation.builder().etudiant(etudiant).semestre(semestre).build());

        delib.setMoyenneGenerale(moyenneGenerale);
        delib.setStatut(statut);
        deliberationRepository.save(delib);
    }

    public List<NoteResponse> getNotesByModule(Long moduleId) {
        return noteRepository.findByModuleId(moduleId).stream()
                .map(this::toNoteResponse)
                .toList();
    }

    public List<NoteResponse> getMesNotesEtudiant(String etudiantEmail) {
        User user = userRepository.findByEmail(etudiantEmail)
                .orElseThrow(() -> new IllegalArgumentException("Etudiant introuvable"));
        return noteRepository.findByEtudiantId(user.getId()).stream()
                .map(this::toNoteResponse)
                .toList();
    }

    public List<DeliberationResponse> getMesDeliberationsEtudiant(String etudiantEmail) {
        User user = userRepository.findByEmail(etudiantEmail)
                .orElseThrow(() -> new IllegalArgumentException("Etudiant introuvable"));
        return deliberationRepository.findByEtudiantId(user.getId()).stream()
                .map(d -> DeliberationResponse.builder()
                        .id(d.getId())
                        .semestreCode(d.getSemestre().getCode())
                        .semestreLibelle(d.getSemestre().getLibelle())
                        .anneeUniversitaire(d.getSemestre().getAnneeUniversitaire())
                        .moyenneGenerale(d.getMoyenneGenerale())
                        .statut(d.getStatut())
                        .build())
                .toList();
    }

    private double arrondir(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    private NoteResponse toNoteResponse(Note n) {
        return NoteResponse.builder()
                .id(n.getId())
                .etudiantId(n.getEtudiant().getId())
                .etudiantMatricule(n.getEtudiant().getMatricule())
                .etudiantNomComplet(n.getEtudiant().getUser().getPrenom() + " " + n.getEtudiant().getUser().getNom())
                .moduleId(n.getModule().getId())
                .moduleCode(n.getModule().getCode())
                .moduleNom(n.getModule().getNom())
                .credits(n.getModule().getCredits())
                .noteCc(n.getNoteCc())
                .noteExamen(n.getNoteExamen())
                .moyenneModule(n.getMoyenneModule())
                .build();
    }

    public List<DeliberationResponse> getDeliberationsBySemestre(Long semestreId) {
        return deliberationRepository.findBySemestreId(semestreId).stream()
                .map(this::toDeliberationResponse)
                .toList();
    }

    @Transactional
    public List<DeliberationResponse> validerSemestre(Long semestreId) {
        List<Deliberation> delibs = deliberationRepository.findBySemestreId(semestreId);
        if (delibs.isEmpty()) {
            throw new IllegalArgumentException("Aucune délibération trouvée pour ce semestre.");
        }

        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (Deliberation d : delibs) {
            d.setValidee(true);
            d.setDateValidation(now);
        }

        return deliberationRepository.saveAll(delibs).stream()
                .map(this::toDeliberationResponse)
                .toList();
    }

    private DeliberationResponse toDeliberationResponse(Deliberation d) {
        return DeliberationResponse.builder()
                .id(d.getId())
                .etudiantId(d.getEtudiant().getId())
                .etudiantMatricule(d.getEtudiant().getMatricule())
                .etudiantNomComplet(d.getEtudiant().getUser().getPrenom() + " " + d.getEtudiant().getUser().getNom())
                .filiereCode(d.getEtudiant().getFiliere() != null ? d.getEtudiant().getFiliere().getCode() : "-")
                .semestreCode(d.getSemestre().getCode())
                .semestreLibelle(d.getSemestre().getLibelle())
                .anneeUniversitaire(d.getSemestre().getAnneeUniversitaire())
                .moyenneGenerale(d.getMoyenneGenerale())
                .statut(d.getStatut())
                .validee(d.getValidee())
                .dateValidation(d.getDateValidation())
                .build();
    }
}