package com.smartcampus.backend.service;

import com.smartcampus.backend.Repository.*;
import com.smartcampus.backend.dto.*;
import com.smartcampus.backend.entity.*;
import com.smartcampus.backend.entity.Module;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnseignantServiceTest {

    @Mock
    private EnseignantRepository enseignantRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ModuleRepository moduleRepository;
    @Mock
    private AffectationRepository affectationRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EtudiantRepository etudiantRepository;

    @InjectMocks
    private EnseignantService enseignantService;

    private Enseignant buildEnseignant() {
        User u = User.builder().id(2L).nom("Alaoui").prenom("Karim").email("karim@test.com").role(Role.ENSEIGNANT).build();
        return Enseignant.builder().id(2L).user(u).specialite("IA").grade("Professeur").build();
    }

    private Module buildModule() {
        Filiere f = new Filiere();
        f.setId(1L);
        f.setCode("INFO");
        f.setNom("Informatique");
        Semestre s = new Semestre();
        s.setId(1L);
        s.setCode("S1");
        return Module.builder().id(10L).code("M10").nom("ML").credits(4).volumeHoraire(40).filiere(f).semestre(s).build();
    }

    @Test
    void getAllEnseignants_returnsList() {
        when(enseignantRepository.findAll()).thenReturn(List.of(buildEnseignant()));
        List<EnseignantResponse> res = enseignantService.getAllEnseignants();
        assertEquals(1, res.size());
        assertEquals("IA", res.get(0).getSpecialite());
    }

    @Test
    void createEnseignant_usesDefaultPasswordWhenBlank() {
        EnseignantRequest req = new EnseignantRequest();
        req.setNom("Alaoui");
        req.setPrenom("Karim");
        req.setEmail("karim@test.com");
        req.setSpecialite("IA");
        req.setGrade("MC");

        when(userRepository.existsByEmail("karim@test.com")).thenReturn(false);
        when(passwordEncoder.encode("prof123")).thenReturn("encProf");
        when(enseignantRepository.save(any(Enseignant.class))).thenAnswer(inv -> inv.getArgument(0));

        EnseignantResponse res = enseignantService.createEnseignant(req);

        assertEquals("karim@test.com", res.getEmail());
        verify(passwordEncoder).encode("prof123");
    }

    @Test
    void createEnseignant_throwsWhenEmailExists() {
        EnseignantRequest req = new EnseignantRequest();
        req.setEmail("dup@test.com");
        when(userRepository.existsByEmail("dup@test.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> enseignantService.createEnseignant(req));
    }

    @Test
    void deleteEnseignant_callsRepository() {
        enseignantService.deleteEnseignant(2L);
        verify(enseignantRepository).deleteById(2L);
    }

    @Test
    void getAllAffectations_returnsList() {
        Affectation a = Affectation.builder()
                .id(1L).enseignant(buildEnseignant()).module(buildModule()).anneeUniversitaire("2026-2027").build();
        when(affectationRepository.findAll()).thenReturn(List.of(a));

        List<AffectationResponse> res = enseignantService.getAllAffectations();
        assertEquals(1, res.size());
        assertEquals("Karim Alaoui", res.get(0).getEnseignantNomComplet());
    }

    @Test
    void affecterModule_succeedsWithDefaultAnnee() {
        AffectationRequest req = new AffectationRequest();
        req.setEnseignantId(2L);
        req.setModuleId(10L);

        when(affectationRepository.existsByEnseignantIdAndModuleIdAndAnneeUniversitaire(2L, 10L, "2026-2027"))
                .thenReturn(false);
        when(enseignantRepository.findById(2L)).thenReturn(Optional.of(buildEnseignant()));
        when(moduleRepository.findById(10L)).thenReturn(Optional.of(buildModule()));
        when(affectationRepository.save(any(Affectation.class))).thenAnswer(inv -> inv.getArgument(0));

        AffectationResponse res = enseignantService.affecterModule(req);
        assertEquals("2026-2027", res.getAnneeUniversitaire());
    }

    @Test
    void affecterModule_throwsWhenAlreadyAssigned() {
        AffectationRequest req = new AffectationRequest();
        req.setEnseignantId(2L);
        req.setModuleId(10L);
        req.setAnneeUniversitaire("2025-2026");

        when(affectationRepository.existsByEnseignantIdAndModuleIdAndAnneeUniversitaire(2L, 10L, "2025-2026"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> enseignantService.affecterModule(req));
    }

    @Test
    void deleteAffectation_callsRepository() {
        enseignantService.deleteAffectation(5L);
        verify(affectationRepository).deleteById(5L);
    }

    @Test
    void getMesModules_returnsMappedModules() {
        Enseignant ens = buildEnseignant();
        Affectation a = Affectation.builder()
                .id(1L).enseignant(ens).module(buildModule()).anneeUniversitaire("2026-2027").build();
        when(userRepository.findByEmail("karim@test.com")).thenReturn(Optional.of(ens.getUser()));
        when(affectationRepository.findByEnseignantId(2L)).thenReturn(List.of(a));

        List<EnseignantModuleResponse> res = enseignantService.getMesModules("karim@test.com");
        assertEquals(1, res.size());
        assertEquals("M10", res.get(0).getCode());
    }

    @Test
    void getEtudiantsByModule_returnsEtudiantsWhenAssigned() {
        Enseignant ens = buildEnseignant();
        Module mod = buildModule();
        Affectation a = Affectation.builder().id(1L).enseignant(ens).module(mod).build();
        User etuUser = User.builder().id(9L).nom("Etu").prenom("Sara").email("sara@test.com").build();
        Etudiant etu = Etudiant.builder().id(9L).user(etuUser).matricule("M99").annee(1).filiere(mod.getFiliere()).build();

        when(userRepository.findByEmail("karim@test.com")).thenReturn(Optional.of(ens.getUser()));
        when(affectationRepository.findByEnseignantId(2L)).thenReturn(List.of(a));
        when(moduleRepository.findById(10L)).thenReturn(Optional.of(mod));
        when(etudiantRepository.searchEtudiants(null, 1L)).thenReturn(List.of(etu));

        List<EtudiantResponse> res = enseignantService.getEtudiantsByModule("karim@test.com", 10L);
        assertEquals(1, res.size());
        assertEquals("M99", res.get(0).getMatricule());
    }

    @Test
    void getEtudiantsByModule_throwsWhenNotAssigned() {
        User u = User.builder().id(2L).email("karim@test.com").build();
        when(userRepository.findByEmail("karim@test.com")).thenReturn(Optional.of(u));
        when(affectationRepository.findByEnseignantId(2L)).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class,
                () -> enseignantService.getEtudiantsByModule("karim@test.com", 10L));
    }
}
