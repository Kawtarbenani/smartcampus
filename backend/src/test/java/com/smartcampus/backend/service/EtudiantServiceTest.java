package com.smartcampus.backend.service;

import com.smartcampus.backend.Repository.EtudiantRepository;
import com.smartcampus.backend.Repository.FiliereRepository;
import com.smartcampus.backend.Repository.UserRepository;
import com.smartcampus.backend.dto.EtudiantRequest;
import com.smartcampus.backend.dto.EtudiantResponse;
import com.smartcampus.backend.entity.Etudiant;
import com.smartcampus.backend.entity.Filiere;
import com.smartcampus.backend.entity.Role;
import com.smartcampus.backend.entity.User;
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
class EtudiantServiceTest {

    @Mock
    private EtudiantRepository etudiantRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FiliereRepository filiereRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EtudiantService etudiantService;

    private Etudiant buildEtudiant(Long id, Filiere filiere) {
        User u = User.builder().id(id).nom("Doe").prenom("John").email("john@test.com").role(Role.ETUDIANT).build();
        return Etudiant.builder().id(id).user(u).matricule("MAT01").annee(1).filiere(filiere).build();
    }

    @Test
    void getAllEtudiants_returnsMappedList() {
        Filiere f = new Filiere();
        f.setId(10L);
        f.setCode("INFO");
        f.setNom("Informatique");
        when(etudiantRepository.findAll()).thenReturn(List.of(buildEtudiant(1L, f)));

        List<EtudiantResponse> res = etudiantService.getAllEtudiants();

        assertEquals(1, res.size());
        assertEquals("MAT01", res.get(0).getMatricule());
        assertEquals("INFO", res.get(0).getFiliereCode());
    }

    @Test
    void createEtudiant_withDefaultPasswordAndNullFiliere() {
        EtudiantRequest req = new EtudiantRequest();
        req.setNom("Doe");
        req.setPrenom("Jane");
        req.setEmail("jane@test.com");
        req.setMatricule("MAT02");
        req.setAnnee(2);

        when(userRepository.existsByEmail("jane@test.com")).thenReturn(false);
        when(etudiantRepository.existsByMatricule("MAT02")).thenReturn(false);
        when(passwordEncoder.encode("etudiant123")).thenReturn("encoded");
        when(etudiantRepository.save(any(Etudiant.class))).thenAnswer(inv -> inv.getArgument(0));

        EtudiantResponse res = etudiantService.createEtudiant(req);

        assertEquals("MAT02", res.getMatricule());
        assertNull(res.getFiliereId());
        verify(passwordEncoder).encode("etudiant123");
    }

    @Test
    void createEtudiant_withCustomPasswordAndFiliere() {
        EtudiantRequest req = new EtudiantRequest();
        req.setNom("Doe");
        req.setPrenom("Jane");
        req.setEmail("jane@test.com");
        req.setMatricule("MAT02");
        req.setPassword("secret");
        req.setFiliereId(5L);

        Filiere f = new Filiere();
        f.setId(5L);
        f.setCode("GC");
        f.setNom("Génie Civil");

        when(userRepository.existsByEmail("jane@test.com")).thenReturn(false);
        when(etudiantRepository.existsByMatricule("MAT02")).thenReturn(false);
        when(filiereRepository.findById(5L)).thenReturn(Optional.of(f));
        when(passwordEncoder.encode("secret")).thenReturn("encodedSecret");
        when(etudiantRepository.save(any(Etudiant.class))).thenAnswer(inv -> inv.getArgument(0));

        EtudiantResponse res = etudiantService.createEtudiant(req);

        assertEquals(5L, res.getFiliereId());
        verify(passwordEncoder).encode("secret");
    }

    @Test
    void createEtudiant_throwsWhenEmailExists() {
        EtudiantRequest req = new EtudiantRequest();
        req.setEmail("dup@test.com");
        when(userRepository.existsByEmail("dup@test.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> etudiantService.createEtudiant(req));
    }

    @Test
    void createEtudiant_throwsWhenMatriculeExists() {
        EtudiantRequest req = new EtudiantRequest();
        req.setEmail("ok@test.com");
        req.setMatricule("DUP");
        when(userRepository.existsByEmail("ok@test.com")).thenReturn(false);
        when(etudiantRepository.existsByMatricule("DUP")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> etudiantService.createEtudiant(req));
    }

    @Test
    void updateEtudiant_updatesWithPasswordAndFiliere() {
        Etudiant existing = buildEtudiant(1L, null);
        Filiere f = new Filiere();
        f.setId(3L);
        f.setCode("INDUS");
        f.setNom("Industriel");

        EtudiantRequest req = new EtudiantRequest();
        req.setNom("NewNom");
        req.setPrenom("NewPrenom");
        req.setEmail("new@test.com");
        req.setPassword("newpass");
        req.setMatricule("MAT99");
        req.setAnnee(3);
        req.setFiliereId(3L);

        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(filiereRepository.findById(3L)).thenReturn(Optional.of(f));
        when(passwordEncoder.encode("newpass")).thenReturn("encNew");
        when(etudiantRepository.save(existing)).thenReturn(existing);

        EtudiantResponse res = etudiantService.updateEtudiant(1L, req);

        assertEquals("NewNom", res.getNom());
        assertEquals("MAT99", res.getMatricule());
        assertEquals(3L, res.getFiliereId());
    }

    @Test
    void updateEtudiant_clearsFiliereWhenNull() {
        Filiere f = new Filiere();
        f.setId(3L);
        Etudiant existing = buildEtudiant(1L, f);

        EtudiantRequest req = new EtudiantRequest();
        req.setNom("Nom");
        req.setPrenom("Prenom");
        req.setEmail("a@b.com");
        req.setMatricule("MAT01");
        req.setAnnee(1);
        req.setFiliereId(null);

        when(etudiantRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(etudiantRepository.save(existing)).thenReturn(existing);

        EtudiantResponse res = etudiantService.updateEtudiant(1L, req);

        assertNull(res.getFiliereId());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void deleteEtudiant_callsRepository() {
        etudiantService.deleteEtudiant(1L);
        verify(etudiantRepository).deleteById(1L);
    }

    @Test
    void searchEtudiants_returnsMappedList() {
        when(etudiantRepository.searchEtudiants("John", 1L)).thenReturn(List.of(buildEtudiant(1L, null)));
        List<EtudiantResponse> res = etudiantService.searchEtudiants("John", 1L);
        assertEquals(1, res.size());
    }

    @Test
    void getMaFiche_returnsEtudiant() {
        Etudiant e = buildEtudiant(7L, null);
        when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(e.getUser()));
        when(etudiantRepository.findById(7L)).thenReturn(Optional.of(e));

        EtudiantResponse res = etudiantService.getMaFiche("john@test.com");
        assertEquals(7L, res.getId());
    }

    @Test
    void getMaFiche_throwsWhenUserNotFound() {
        when(userRepository.findByEmail("x@test.com")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> etudiantService.getMaFiche("x@test.com"));
    }
}
