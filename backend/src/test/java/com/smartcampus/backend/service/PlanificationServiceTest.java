package com.smartcampus.backend.service;

import com.smartcampus.backend.Repository.*;
import com.smartcampus.backend.dto.SeanceRequest;
import com.smartcampus.backend.dto.SeanceResponse;
import com.smartcampus.backend.entity.*;
import com.smartcampus.backend.entity.Module;
import com.smartcampus.backend.exception.ConflitPlanificationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlanificationServiceTest {

    @Mock
    private SeanceRepository seanceRepository;
    @Mock
    private SalleRepository salleRepository;
    @Mock
    private ModuleRepository moduleRepository;
    @Mock
    private EnseignantRepository enseignantRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EtudiantRepository etudiantRepository;

    @InjectMocks
    private PlanificationService planificationService;

    private Seance buildSeance() {
        User profUser = User.builder().id(2L).nom("Prof").prenom("Ali").build();
        Enseignant ens = Enseignant.builder().id(2L).user(profUser).build();
        Module mod = Module.builder().id(3L).code("M1").nom("Algo").build();
        Salle salle = new Salle();
        salle.setId(4L);
        salle.setCode("S01");
        salle.setNom("Amphi A");

        return Seance.builder()
                .id(10L)
                .dateSeance(LocalDate.of(2026, 12, 20))
                .heureDebut(LocalTime.of(9, 0))
                .heureFin(LocalTime.of(11, 0))
                .groupe("G1")
                .module(mod)
                .enseignant(ens)
                .salle(salle)
                .build();
    }

    @Test
    void getAllSalles_returnsList() {
        when(salleRepository.findAll()).thenReturn(List.of(new Salle()));
        assertEquals(1, planificationService.getAllSalles().size());
    }

    @Test
    void createSalle_succeedsWhenCodeUnique() {
        Salle s = new Salle();
        s.setCode("S01");
        when(salleRepository.existsByCode("S01")).thenReturn(false);
        when(salleRepository.save(s)).thenReturn(s);

        assertEquals("S01", planificationService.createSalle(s).getCode());
    }

    @Test
    void createSalle_throwsWhenCodeExists() {
        Salle s = new Salle();
        s.setCode("S01");
        when(salleRepository.existsByCode("S01")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> planificationService.createSalle(s));
    }

    @Test
    void getAllSeances_returnsMappedList() {
        when(seanceRepository.findAll()).thenReturn(List.of(buildSeance()));
        List<SeanceResponse> res = planificationService.getAllSeances();
        assertEquals(1, res.size());
        assertEquals("Ali Prof", res.get(0).getEnseignantNomComplet());
    }

    @Test
    void planifierSeance_throwsWhenInvalidHours() {
        SeanceRequest req = new SeanceRequest();
        req.setHeureDebut(LocalTime.of(12, 0));
        req.setHeureFin(LocalTime.of(10, 0));

        assertThrows(IllegalArgumentException.class, () -> planificationService.planifierSeance(req));
    }

    @Test
    void planifierSeance_throwsWhenSalleConflict() {
        SeanceRequest req = new SeanceRequest();
        req.setSalleId(4L);
        req.setDateSeance(LocalDate.of(2026, 12, 20));
        req.setHeureDebut(LocalTime.of(9, 0));
        req.setHeureFin(LocalTime.of(11, 0));

        when(seanceRepository.existsConflitSalle(4L, req.getDateSeance(), req.getHeureDebut(), req.getHeureFin()))
                .thenReturn(true);

        assertThrows(ConflitPlanificationException.class, () -> planificationService.planifierSeance(req));
    }

    @Test
    void planifierSeance_throwsWhenEnseignantConflict() {
        SeanceRequest req = new SeanceRequest();
        req.setSalleId(4L);
        req.setEnseignantId(2L);
        req.setDateSeance(LocalDate.of(2026, 12, 20));
        req.setHeureDebut(LocalTime.of(9, 0));
        req.setHeureFin(LocalTime.of(11, 0));

        when(seanceRepository.existsConflitSalle(any(), any(), any(), any())).thenReturn(false);
        when(seanceRepository.existsConflitEnseignant(2L, req.getDateSeance(), req.getHeureDebut(), req.getHeureFin()))
                .thenReturn(true);

        assertThrows(ConflitPlanificationException.class, () -> planificationService.planifierSeance(req));
    }

    @Test
    void planifierSeance_succeeds() {
        Seance seance = buildSeance();
        SeanceRequest req = new SeanceRequest();
        req.setSalleId(4L);
        req.setEnseignantId(2L);
        req.setModuleId(3L);
        req.setGroupe("G1");
        req.setDateSeance(seance.getDateSeance());
        req.setHeureDebut(seance.getHeureDebut());
        req.setHeureFin(seance.getHeureFin());

        when(seanceRepository.existsConflitSalle(any(), any(), any(), any())).thenReturn(false);
        when(seanceRepository.existsConflitEnseignant(any(), any(), any(), any())).thenReturn(false);
        when(moduleRepository.findById(3L)).thenReturn(Optional.of(seance.getModule()));
        when(enseignantRepository.findById(2L)).thenReturn(Optional.of(seance.getEnseignant()));
        when(salleRepository.findById(4L)).thenReturn(Optional.of(seance.getSalle()));
        when(seanceRepository.save(any(Seance.class))).thenReturn(seance);

        SeanceResponse res = planificationService.planifierSeance(req);

        assertEquals("S01", res.getSalleCode());
        assertEquals("M1", res.getModuleCode());
    }

    @Test
    void deleteSeance_callsRepository() {
        planificationService.deleteSeance(10L);
        verify(seanceRepository).deleteById(10L);
    }

    @Test
    void getEmploiDuTempsEnseignant_returnsList() {
        User u = User.builder().id(2L).email("prof@test.com").build();
        when(userRepository.findByEmail("prof@test.com")).thenReturn(Optional.of(u));
        when(seanceRepository.findByEnseignantIdOrderByDateSeanceAscHeureDebutAsc(2L))
                .thenReturn(List.of(buildSeance()));

        assertEquals(1, planificationService.getEmploiDuTempsEnseignant("prof@test.com").size());
    }

    @Test
    void getEmploiDuTempsEtudiant_returnsEmptyWhenNoFiliere() {
        User u = User.builder().id(5L).email("etu@test.com").build();
        Etudiant e = Etudiant.builder().id(5L).user(u).filiere(null).build();
        when(userRepository.findByEmail("etu@test.com")).thenReturn(Optional.of(u));
        when(etudiantRepository.findById(5L)).thenReturn(Optional.of(e));

        assertTrue(planificationService.getEmploiDuTempsEtudiant("etu@test.com").isEmpty());
    }

    @Test
    void getEmploiDuTempsEtudiant_returnsListWhenFilierePresent() {
        Filiere f = new Filiere();
        f.setId(8L);
        User u = User.builder().id(5L).email("etu@test.com").build();
        Etudiant e = Etudiant.builder().id(5L).user(u).filiere(f).build();
        when(userRepository.findByEmail("etu@test.com")).thenReturn(Optional.of(u));
        when(etudiantRepository.findById(5L)).thenReturn(Optional.of(e));
        when(seanceRepository.findByModuleFiliereIdOrderByDateSeanceAscHeureDebutAsc(8L))
                .thenReturn(List.of(buildSeance()));

        assertEquals(1, planificationService.getEmploiDuTempsEtudiant("etu@test.com").size());
    }
}
