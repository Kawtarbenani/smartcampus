package com.smartcampus.backend.config;

import com.smartcampus.backend.Repository.*;
import com.smartcampus.backend.entity.*;
import com.smartcampus.backend.entity.Module;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;
    private final FiliereRepository filiereRepository;
    private final SemestreRepository semestreRepository;
    private final ModuleRepository moduleRepository;
    private final AffectationRepository affectationRepository;
    private final SalleRepository salleRepository;
    private final SeanceRepository seanceRepository;
    private final NoteRepository noteRepository;
    private final DeliberationRepository deliberationRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initTestUser() {
        return args -> {
            // 1. Administrateur
            if (!userRepository.existsByEmail("admin@smartcampus.tn")) {
                userRepository.save(User.builder()
                        .nom("Admin")
                        .prenom("System")
                        .email("admin@smartcampus.tn")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .build());
                System.out.println(">>> [SMARTCAMPUS] Admin créé : admin@smartcampus.tn / admin123");
            }

            // 2. Filières (Année Préparatoire + 2 filières ingénieur : ILSI & GI)
            Filiere ap = getOrCreateFiliere("AP", "Année Préparatoire", "Cycle Préparatoire Intégré (1ère et 2ème année)");
            Filiere ilsi = getOrCreateFiliere("ILSI", "Ingénierie Logicielle et Systèmes Intelligents", "Cycle Ingénieur — 4ème et 5ème année");
            Filiere gi = getOrCreateFiliere("GI", "Génie Industriel", "Cycle Ingénieur — 4ème et 5ème année");

            // 3. Semestres (2026-2027)
            Semestre s1 = getOrCreateSemestre("S1", "Semestre 1", "2026-2027");
            getOrCreateSemestre("S2", "Semestre 2", "2026-2027");

            // 4. Modules réalistes (AP, ILSI 4A/5A, GI 4A/5A)
            Module math101 = getOrCreateModule("MATH101", "Analyse & Algèbre Linéaire", 4, 48, ap, s1);
            Module phys102 = getOrCreateModule("PHYS102", "Mécanique & Électromagnétisme", 4, 44, ap, s1);

            Module java401 = getOrCreateModule("JAVA401", "Programmation Java Avancée (4A)", 4, 42, ilsi, s1);
            Module spring402 = getOrCreateModule("SPRING402", "Architecture Web & Spring Boot (4A)", 4, 36, ilsi, s1);
            Module ia501 = getOrCreateModule("IA501", "Machine Learning & Systèmes Intelligents (5A)", 4, 40, ilsi, s1);

            Module prod401 = getOrCreateModule("PROD401", "Gestion de Production & Logistique (4A)", 4, 40, gi, s1);
            Module qual501 = getOrCreateModule("QUAL501", "Management Qualité & Lean Six Sigma (5A)", 3, 32, gi, s1);

            // 5. Enseignants
            Enseignant profInfo = getOrCreateEnseignant("prof@smartcampus.tn", "Alami", "Karim", "Informatique", "Professeur");
            Enseignant profGi = getOrCreateEnseignant("n.mansouri@smartcampus.tn", "Mansouri", "Nadia", "Génie Industriel", "Maître de Conférences");
            Enseignant profAp = getOrCreateEnseignant("h.benjelloun@smartcampus.tn", "Benjelloun", "Hassan", "Mathématiques & Physique", "Professeur");

            // 6. Affectations (2026-2027)
            affecterSiAbsent(profInfo, java401, "2026-2027");
            affecterSiAbsent(profInfo, spring402, "2026-2027");
            affecterSiAbsent(profInfo, ia501, "2026-2027");
            affecterSiAbsent(profGi, prod401, "2026-2027");
            affecterSiAbsent(profGi, qual501, "2026-2027");
            affecterSiAbsent(profAp, math101, "2026-2027");
            affecterSiAbsent(profAp, phys102, "2026-2027");

            // 7. Étudiants (Année Préparatoire, 4A, 5A)
            Etudiant omarAp = getOrCreateEtudiant("omar.berrada@smartcampus.tn", "Berrada", "Omar", "ETU-AP1-01", 1, ap);
            getOrCreateEtudiant("aya.chraibi@smartcampus.tn", "Chraibi", "Aya", "ETU-AP2-02", 2, ap);

            Etudiant sara4a = getOrCreateEtudiant("etudiant@smartcampus.tn", "Bennani", "Sara", "ETU-TEST-01", 4, ilsi);
            Etudiant youssef4a = getOrCreateEtudiant("youssef.idrissi@smartcampus.tn", "El Idrissi", "Youssef", "ETU-ILSI4-02", 4, ilsi);
            Etudiant salmaGi4a = getOrCreateEtudiant("salma.tazi@smartcampus.tn", "Tazi", "Salma", "ETU-GI4-01", 4, gi);

            Etudiant mehdi5a = getOrCreateEtudiant("mehdi.fassi@smartcampus.tn", "El Fassi", "Mehdi", "ETU-ILSI5-01", 5, ilsi);
            getOrCreateEtudiant("zineb.kabbaj@smartcampus.tn", "Kabbaj", "Zineb", "ETU-GI5-01", 5, gi);

            // 8. Salles & Séances sans conflit
            Salle salleA1 = getOrCreateSalle("A1", "Salle A1", 40, "COURS");
            Salle salleB2 = getOrCreateSalle("B2", "Salle TP B2", 25, "TP");
            Salle amphi1 = getOrCreateSalle("AMPHI-1", "Grand Amphithéâtre 1", 150, "AMPHI");

            if (seanceRepository.count() == 0) {
                seanceRepository.saveAll(List.of(
                        Seance.builder().dateSeance(LocalDate.of(2027, 1, 4)).heureDebut(LocalTime.of(8, 30)).heureFin(LocalTime.of(10, 30))
                                .groupe("AP-G1").module(math101).enseignant(profAp).salle(amphi1).build(),
                        Seance.builder().dateSeance(LocalDate.of(2027, 1, 4)).heureDebut(LocalTime.of(10, 45)).heureFin(LocalTime.of(12, 45))
                                .groupe("ILSI-4A").module(java401).enseignant(profInfo).salle(salleA1).build(),
                        Seance.builder().dateSeance(LocalDate.of(2027, 1, 5)).heureDebut(LocalTime.of(14, 0)).heureFin(LocalTime.of(16, 0))
                                .groupe("GI-4A").module(prod401).enseignant(profGi).salle(salleA1).build(),
                        Seance.builder().dateSeance(LocalDate.of(2027, 1, 6)).heureDebut(LocalTime.of(8, 30)).heureFin(LocalTime.of(10, 30))
                                .groupe("ILSI-4A").module(spring402).enseignant(profInfo).salle(salleB2).build(),
                        Seance.builder().dateSeance(LocalDate.of(2027, 1, 7)).heureDebut(LocalTime.of(10, 45)).heureFin(LocalTime.of(12, 45))
                                .groupe("ILSI-5A").module(ia501).enseignant(profInfo).salle(salleB2).build(),
                        Seance.builder().dateSeance(LocalDate.of(2027, 1, 8)).heureDebut(LocalTime.of(14, 0)).heureFin(LocalTime.of(16, 0))
                                .groupe("GI-5A").module(qual501).enseignant(profGi).salle(salleA1).build()
                ));
            }

            // 9. Notes réalistes & Délibérations S1
            enregistrerNoteInitiale(sara4a, java401, 15.5, 16.5, s1);
            enregistrerNoteInitiale(sara4a, spring402, 14.0, 15.0, s1);
            enregistrerNoteInitiale(youssef4a, java401, 12.0, 13.5, s1);
            enregistrerNoteInitiale(mehdi5a, ia501, 16.0, 17.0, s1);
            enregistrerNoteInitiale(salmaGi4a, prod401, 13.0, 14.5, s1);
            enregistrerNoteInitiale(omarAp, math101, 11.5, 12.5, s1);
        };
    }

    private Filiere getOrCreateFiliere(String code, String nom, String description) {
        return filiereRepository.findAll().stream()
                .filter(f -> code.equals(f.getCode()))
                .findFirst()
                .orElseGet(() -> filiereRepository.save(Filiere.builder()
                        .code(code).nom(nom).description(description).build()));
    }

    private Semestre getOrCreateSemestre(String code, String libelle, String annee) {
        return semestreRepository.findAll().stream()
                .filter(s -> code.equals(s.getCode()))
                .findFirst()
                .orElseGet(() -> semestreRepository.save(Semestre.builder()
                        .code(code).libelle(libelle).anneeUniversitaire(annee).build()));
    }

    private Module getOrCreateModule(String code, String nom, int credits, int volumeHoraire, Filiere filiere, Semestre semestre) {
        return moduleRepository.findAll().stream()
                .filter(m -> code.equals(m.getCode()))
                .findFirst()
                .orElseGet(() -> moduleRepository.save(Module.builder()
                        .code(code).nom(nom).credits(credits).volumeHoraire(volumeHoraire)
                        .filiere(filiere).semestre(semestre).build()));
    }

    private Enseignant getOrCreateEnseignant(String email, String nom, String prenom, String specialite, String grade) {
        return enseignantRepository.findAll().stream()
                .filter(e -> email.equals(e.getUser().getEmail()))
                .findFirst()
                .orElseGet(() -> {
                    User user = User.builder()
                            .nom(nom).prenom(prenom).email(email)
                            .password(passwordEncoder.encode("prof123"))
                            .role(Role.ENSEIGNANT).build();
                    System.out.println(">>> [SMARTCAMPUS] Enseignant créé : " + email + " / prof123");
                    return enseignantRepository.save(Enseignant.builder()
                            .user(user).specialite(specialite).grade(grade).build());
                });
    }

    private Etudiant getOrCreateEtudiant(String email, String nom, String prenom, String matricule, int annee, Filiere filiere) {
        return etudiantRepository.findAll().stream()
                .filter(e -> email.equals(e.getUser().getEmail()))
                .findFirst()
                .orElseGet(() -> {
                    User user = User.builder()
                            .nom(nom).prenom(prenom).email(email)
                            .password(passwordEncoder.encode("etudiant123"))
                            .role(Role.ETUDIANT).build();
                    System.out.println(">>> [SMARTCAMPUS] Étudiant créé : " + email + " / etudiant123");
                    return etudiantRepository.save(Etudiant.builder()
                            .user(user).matricule(matricule).annee(annee).filiere(filiere).build());
                });
    }

    private void affecterSiAbsent(Enseignant prof, Module module, String annee) {
        if (!affectationRepository.existsByEnseignantIdAndModuleIdAndAnneeUniversitaire(
                prof.getId(), module.getId(), annee)) {
            affectationRepository.save(Affectation.builder()
                    .enseignant(prof).module(module).anneeUniversitaire(annee).build());
        }
    }

    private Salle getOrCreateSalle(String code, String nom, int capacite, String type) {
        return salleRepository.findAll().stream()
                .filter(s -> code.equals(s.getCode()))
                .findFirst()
                .orElseGet(() -> salleRepository.save(Salle.builder()
                        .code(code).nom(nom).capacite(capacite).type(type).build()));
    }

    private void enregistrerNoteInitiale(Etudiant etudiant, Module module, double cc, double examen, Semestre semestre) {
        if (noteRepository.findByEtudiantIdAndModuleId(etudiant.getId(), module.getId()).isPresent()) {
            return;
        }
        double moy = Math.round((cc * 0.4 + examen * 0.6) * 100.0) / 100.0;
        noteRepository.save(Note.builder()
                .etudiant(etudiant).module(module).noteCc(cc).noteExamen(examen).moyenneModule(moy).build());

        List<Note> notesSemestre = noteRepository.findByEtudiantIdAndModuleSemestreId(etudiant.getId(), semestre.getId());
        double sommePonderee = 0.0;
        int totalCredits = 0;
        for (Note n : notesSemestre) {
            sommePonderee += n.getMoyenneModule() * n.getModule().getCredits();
            totalCredits += n.getModule().getCredits();
        }
        double moyGen = totalCredits > 0 ? Math.round((sommePonderee / totalCredits) * 100.0) / 100.0 : moy;
        Deliberation delib = deliberationRepository.findByEtudiantIdAndSemestreId(etudiant.getId(), semestre.getId())
                .orElse(Deliberation.builder().etudiant(etudiant).semestre(semestre).build());
        delib.setMoyenneGenerale(moyGen);
        delib.setStatut(moyGen >= 10.0 ? "ADMIS" : "RATTRAPAGE");
        deliberationRepository.save(delib);
    }
}
