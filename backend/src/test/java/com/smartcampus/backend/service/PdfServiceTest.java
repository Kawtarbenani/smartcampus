package com.smartcampus.backend.service;

import com.smartcampus.backend.Repository.DeliberationRepository;
import com.smartcampus.backend.Repository.EtudiantRepository;
import com.smartcampus.backend.Repository.NoteRepository;
import com.smartcampus.backend.Repository.UserRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PdfServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private EtudiantRepository etudiantRepository;
    @Mock
    private NoteRepository noteRepository;
    @Mock
    private DeliberationRepository deliberationRepository;

    @InjectMocks
    private PdfService pdfService;

    @Test
    void genererReleveNotesPdf_generatesValidPdfWithNotesAndDeliberations() {
        User u = User.builder().id(1L).nom("Tazi").prenom("Amine").email("amine@test.com").build();
        Filiere f = new Filiere();
        f.setCode("INFO");
        f.setNom("Informatique");
        Etudiant e = Etudiant.builder().id(1L).user(u).matricule("MAT01").annee(2).filiere(f).build();

        Semestre s = new Semestre();
        s.setCode("S1");
        s.setAnneeUniversitaire("2026-2027");
        Module m = Module.builder().code("M1").nom("Java").credits(4).semestre(s).build();
        Note note = Note.builder().etudiant(e).module(m).noteCc(12.0).noteExamen(14.0).moyenneModule(13.2).build();
        Deliberation delib = Deliberation.builder()
                .etudiant(e).semestre(s).moyenneGenerale(13.2).statut("ADMIS").validee(true).build();

        when(userRepository.findByEmail("amine@test.com")).thenReturn(Optional.of(u));
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(e));
        when(noteRepository.findByEtudiantId(1L)).thenReturn(List.of(note));
        when(deliberationRepository.findByEtudiantId(1L)).thenReturn(List.of(delib));

        byte[] pdf = pdfService.genererReleveNotesPdf("amine@test.com");

        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
        assertEquals("%PDF", new String(pdf, 0, 4));
    }

    @Test
    void genererReleveNotesPdf_generatesValidPdfWhenEmptyNotesAndNoFiliere() {
        User u = User.builder().id(1L).nom("Tazi").prenom("Amine").email("amine@test.com").build();
        Etudiant e = Etudiant.builder().id(1L).user(u).matricule("MAT01").annee(1).filiere(null).build();

        when(userRepository.findByEmail("amine@test.com")).thenReturn(Optional.of(u));
        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(e));
        when(noteRepository.findByEtudiantId(1L)).thenReturn(List.of());
        when(deliberationRepository.findByEtudiantId(1L)).thenReturn(List.of());

        byte[] pdf = pdfService.genererReleveNotesPdf("amine@test.com");

        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }

    @Test
    void genererReleveNotesPdf_throwsWhenUserNotFound() {
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> pdfService.genererReleveNotesPdf("unknown@test.com"));
    }
}
