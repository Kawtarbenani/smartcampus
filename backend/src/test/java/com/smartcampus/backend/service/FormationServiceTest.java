package com.smartcampus.backend.service;

import com.smartcampus.backend.Repository.FiliereRepository;
import com.smartcampus.backend.Repository.ModuleRepository;
import com.smartcampus.backend.Repository.SemestreRepository;
import com.smartcampus.backend.dto.ModuleRequest;
import com.smartcampus.backend.entity.Filiere;
import com.smartcampus.backend.entity.Module;
import com.smartcampus.backend.entity.Semestre;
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
class FormationServiceTest {

    @Mock
    private FiliereRepository filiereRepository;
    @Mock
    private SemestreRepository semestreRepository;
    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private FormationService formationService;

    @Test
    void getAllFilieres_returnsList() {
        Filiere f = new Filiere();
        f.setCode("INFO");
        when(filiereRepository.findAll()).thenReturn(List.of(f));

        List<Filiere> result = formationService.getAllFilieres();

        assertEquals(1, result.size());
        assertEquals("INFO", result.get(0).getCode());
    }

    @Test
    void createFiliere_succeedsWhenCodeUnique() {
        Filiere f = new Filiere();
        f.setCode("INFO");
        when(filiereRepository.existsByCode("INFO")).thenReturn(false);
        when(filiereRepository.save(f)).thenReturn(f);

        Filiere saved = formationService.createFiliere(f);

        assertEquals("INFO", saved.getCode());
        verify(filiereRepository).save(f);
    }

    @Test
    void createFiliere_throwsWhenCodeExists() {
        Filiere f = new Filiere();
        f.setCode("INFO");
        when(filiereRepository.existsByCode("INFO")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> formationService.createFiliere(f));
        verify(filiereRepository, never()).save(any());
    }

    @Test
    void updateFiliere_updatesFields() {
        Filiere existing = new Filiere();
        existing.setId(1L);
        existing.setCode("OLD");
        Filiere updated = new Filiere();
        updated.setCode("NEW");
        updated.setNom("Informatique");
        updated.setDescription("Desc");

        when(filiereRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(filiereRepository.save(existing)).thenReturn(existing);

        Filiere res = formationService.updateFiliere(1L, updated);

        assertEquals("NEW", res.getCode());
        assertEquals("Informatique", res.getNom());
        assertEquals("Desc", res.getDescription());
    }

    @Test
    void updateFiliere_throwsWhenNotFound() {
        when(filiereRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> formationService.updateFiliere(1L, new Filiere()));
    }

    @Test
    void deleteFiliere_callsRepository() {
        formationService.deleteFiliere(1L);
        verify(filiereRepository).deleteById(1L);
    }

    @Test
    void getAllSemestres_returnsList() {
        when(semestreRepository.findAll()).thenReturn(List.of(new Semestre()));
        assertEquals(1, formationService.getAllSemestres().size());
    }

    @Test
    void createSemestre_succeedsWhenCodeUnique() {
        Semestre s = new Semestre();
        s.setCode("S1");
        when(semestreRepository.existsByCode("S1")).thenReturn(false);
        when(semestreRepository.save(s)).thenReturn(s);

        assertEquals("S1", formationService.createSemestre(s).getCode());
    }

    @Test
    void createSemestre_throwsWhenCodeExists() {
        Semestre s = new Semestre();
        s.setCode("S1");
        when(semestreRepository.existsByCode("S1")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> formationService.createSemestre(s));
    }

    @Test
    void deleteSemestre_callsRepository() {
        formationService.deleteSemestre(2L);
        verify(semestreRepository).deleteById(2L);
    }

    @Test
    void getAllModules_returnsList() {
        when(moduleRepository.findAll()).thenReturn(List.of(new Module()));
        assertEquals(1, formationService.getAllModules().size());
    }

    @Test
    void createModule_succeeds() {
        ModuleRequest req = new ModuleRequest();
        req.setCode("M101");
        req.setNom("Java");
        req.setCredits(4);
        req.setVolumeHoraire(40);
        req.setFiliereId(1L);
        req.setSemestreId(2L);

        Filiere filiere = new Filiere();
        filiere.setId(1L);
        Semestre semestre = new Semestre();
        semestre.setId(2L);

        when(moduleRepository.existsByCode("M101")).thenReturn(false);
        when(filiereRepository.findById(1L)).thenReturn(Optional.of(filiere));
        when(semestreRepository.findById(2L)).thenReturn(Optional.of(semestre));
        when(moduleRepository.save(any(Module.class))).thenAnswer(inv -> inv.getArgument(0));

        Module saved = formationService.createModule(req);

        assertEquals("M101", saved.getCode());
        assertEquals("Java", saved.getNom());
        assertEquals(filiere, saved.getFiliere());
        assertEquals(semestre, saved.getSemestre());
    }

    @Test
    void createModule_throwsWhenCodeExists() {
        ModuleRequest req = new ModuleRequest();
        req.setCode("M101");
        when(moduleRepository.existsByCode("M101")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> formationService.createModule(req));
    }

    @Test
    void createModule_throwsWhenFiliereNotFound() {
        ModuleRequest req = new ModuleRequest();
        req.setCode("M101");
        req.setFiliereId(1L);
        when(moduleRepository.existsByCode("M101")).thenReturn(false);
        when(filiereRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> formationService.createModule(req));
    }

    @Test
    void createModule_throwsWhenSemestreNotFound() {
        ModuleRequest req = new ModuleRequest();
        req.setCode("M101");
        req.setFiliereId(1L);
        req.setSemestreId(2L);
        when(moduleRepository.existsByCode("M101")).thenReturn(false);
        when(filiereRepository.findById(1L)).thenReturn(Optional.of(new Filiere()));
        when(semestreRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> formationService.createModule(req));
    }

    @Test
    void deleteModule_callsRepository() {
        formationService.deleteModule(3L);
        verify(moduleRepository).deleteById(3L);
    }
}
