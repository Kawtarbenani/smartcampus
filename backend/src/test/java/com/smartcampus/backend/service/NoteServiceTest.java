package com.smartcampus.backend.service;

import com.smartcampus.backend.Repository.*;
import com.smartcampus.backend.dto.DeliberationResponse;
import com.smartcampus.backend.dto.NoteRequest;
import com.smartcampus.backend.dto.NoteResponse;
import com.smartcampus.backend.entity.*;
import com.smartcampus.backend.entity.Module;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;
    @Mock
    private DeliberationRepository deliberationRepository;
    @Mock
    private EtudiantRepository etudiantRepository;
    @Mock
    private ModuleRepository moduleRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AffectationRepository affectationRepository;

    @InjectMocks
    private NoteService noteService;

    private Etudiant buildEtudiant() {
        Filiere f = new Filiere();
        f.setId(1L);
        f.setCode("INFO");
        User u = User.builder().id(5L).nom("Ben").prenom("Yassine").email("yassine@test.com").build();
        return Etudiant.builder().id(5L).user(u).matricule("MAT05").filiere(f).build();
    }

    private Module buildModule() {
        Semestre s = new Semestre();
        s.setId(2L);
        s.setCode("S1");
        s.setLibelle("Semestre 1");
        s.setAnneeUniversitaire("2026-2027");
        return Module.builder().id(10L).code("M10").nom("BD").credits(4).semestre(s).build();
    }

    @Test
    void saisirOuModifierNote_throwsWhenNotesOutOfRange() {
        NoteRequest req = new NoteRequest();
        req.setNoteCc(22.0);
        req.setNoteExamen(15.0);

        assertThrows(IllegalArgumentException.class,
                () -> noteService.saisirOuModifierNote("prof@test.com", req));
    }

    @Test
    void saisirOuModifierNote_throwsWhenModuleNotAssigned() {
        NoteRequest req = new NoteRequest();
        req.setNoteCc(12.0);
        req.setNoteExamen(14.0);
        req.setModuleId(10L);

        User prof = User.builder().id(2L).email("prof@test.com").build();
        when(userRepository.findByEmail("prof@test.com")).thenReturn(Optional.of(prof));
        when(affectationRepository.findByEnseignantId(2L)).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class,
                () -> noteService.saisirOuModifierNote("prof@test.com", req));
    }

    @Test
    void saisirOuModifierNote_computesAverageAndDeliberation() {
        NoteRequest req = new NoteRequest();
        req.setEtudiantId(5L);
        req.setModuleId(10L);
        req.setNoteCc(10.0);
        req.setNoteExamen(15.0); // 10*0.4 + 15*0.6 = 13.0

        User prof = User.builder().id(2L).email("prof@test.com").build();
        Etudiant etu = buildEtudiant();
        Module mod = buildModule();
        Affectation aff = Affectation.builder().id(1L).module(mod).build();

        Note savedNote = Note.builder()
                .id(100L).etudiant(etu).module(mod)
                .noteCc(10.0).noteExamen(15.0).moyenneModule(13.0)
                .build();

        when(userRepository.findByEmail("prof@test.com")).thenReturn(Optional.of(prof));
        when(affectationRepository.findByEnseignantId(2L)).thenReturn(List.of(aff));
        when(etudiantRepository.findById(5L)).thenReturn(Optional.of(etu));
        when(moduleRepository.findById(10L)).thenReturn(Optional.of(mod));
        when(noteRepository.findByEtudiantIdAndModuleId(5L, 10L)).thenReturn(Optional.empty());
        when(noteRepository.save(any(Note.class))).thenReturn(savedNote);
        when(noteRepository.findByEtudiantIdAndModuleSemestreId(5L, 2L)).thenReturn(List.of(savedNote));
        when(deliberationRepository.findByEtudiantIdAndSemestreId(5L, 2L)).thenReturn(Optional.empty());

        NoteResponse res = noteService.saisirOuModifierNote("prof@test.com", req);

        assertEquals(13.0, res.getMoyenneModule());
        verify(deliberationRepository).save(argThat(d ->
                d.getMoyenneGenerale() == 13.0 && "ADMIS".equals(d.getStatut())));
    }

    @Test
    void getNotesByModule_returnsList() {
        Note n = Note.builder().id(1L).etudiant(buildEtudiant()).module(buildModule())
                .noteCc(10.0).noteExamen(10.0).moyenneModule(10.0).build();
        when(noteRepository.findByModuleId(10L)).thenReturn(List.of(n));

        assertEquals(1, noteService.getNotesByModule(10L).size());
    }

    @Test
    void getMesNotesEtudiant_returnsList() {
        Etudiant etu = buildEtudiant();
        Note n = Note.builder().id(1L).etudiant(etu).module(buildModule())
                .noteCc(10.0).noteExamen(10.0).moyenneModule(10.0).build();
        when(userRepository.findByEmail("yassine@test.com")).thenReturn(Optional.of(etu.getUser()));
        when(noteRepository.findByEtudiantId(5L)).thenReturn(List.of(n));

        assertEquals(1, noteService.getMesNotesEtudiant("yassine@test.com").size());
    }

    @Test
    void getMesDeliberationsEtudiant_returnsList() {
        Etudiant etu = buildEtudiant();
        Module mod = buildModule();
        Deliberation d = Deliberation.builder()
                .id(1L).etudiant(etu).semestre(mod.getSemestre())
                .moyenneGenerale(12.5).statut("ADMIS").build();
        when(userRepository.findByEmail("yassine@test.com")).thenReturn(Optional.of(etu.getUser()));
        when(deliberationRepository.findByEtudiantId(5L)).thenReturn(List.of(d));

        List<DeliberationResponse> res = noteService.getMesDeliberationsEtudiant("yassine@test.com");
        assertEquals(1, res.size());
        assertEquals("ADMIS", res.get(0).getStatut());
    }

    @Test
    void getDeliberationsBySemestre_returnsList() {
        Etudiant etu = buildEtudiant();
        Module mod = buildModule();
        Deliberation d = Deliberation.builder()
                .id(1L).etudiant(etu).semestre(mod.getSemestre())
                .moyenneGenerale(9.0).statut("RATTRAPAGE").validee(false).build();
        when(deliberationRepository.findBySemestreId(2L)).thenReturn(List.of(d));

        List<DeliberationResponse> res = noteService.getDeliberationsBySemestre(2L);
        assertEquals(1, res.size());
        assertEquals("INFO", res.get(0).getFiliereCode());
    }

    @Test
    void validerSemestre_validatesAllDeliberations() {
        Etudiant etu = buildEtudiant();
        Module mod = buildModule();
        Deliberation d = Deliberation.builder()
                .id(1L).etudiant(etu).semestre(mod.getSemestre())
                .moyenneGenerale(14.0).statut("ADMIS").validee(false).build();
        when(deliberationRepository.findBySemestreId(2L)).thenReturn(List.of(d));
        when(deliberationRepository.saveAll(anyList())).thenReturn(List.of(d));

        List<DeliberationResponse> res = noteService.validerSemestre(2L);

        assertEquals(1, res.size());
        assertTrue(res.get(0).getValidee());
        assertNotNull(res.get(0).getDateValidation());
    }

    @Test
    void validerSemestre_throwsWhenEmpty() {
        when(deliberationRepository.findBySemestreId(2L)).thenReturn(List.of());
        assertThrows(IllegalArgumentException.class, () -> noteService.validerSemestre(2L));
    }
}
