package com.smartcampus.backend.config;

import com.smartcampus.backend.Repository.EnseignantRepository;
import com.smartcampus.backend.Repository.EtudiantRepository;
import com.smartcampus.backend.Repository.UserRepository;
import com.smartcampus.backend.entity.Enseignant;
import com.smartcampus.backend.entity.Etudiant;
import com.smartcampus.backend.entity.Role;
import com.smartcampus.backend.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initTestUser() {
        return args -> {
            if (!userRepository.existsByEmail("admin@smartcampus.tn")) {
                User admin = User.builder()
                        .nom("Admin")
                        .prenom("System")
                        .email("admin@smartcampus.tn")
                        .password(passwordEncoder.encode("admin123"))
                        .role(Role.ADMIN)
                        .build();

                userRepository.save(admin);
                System.out.println(">>> [SMARTCAMPUS] Admin créé : admin@smartcampus.tn / admin123");
            }

            if (!userRepository.existsByEmail("prof@smartcampus.tn")) {
                User profUser = User.builder()
                        .nom("Alami")
                        .prenom("Karim")
                        .email("prof@smartcampus.tn")
                        .password(passwordEncoder.encode("prof123"))
                        .role(Role.ENSEIGNANT)
                        .build();

                enseignantRepository.save(Enseignant.builder()
                        .user(profUser)
                        .specialite("Informatique")
                        .grade("Professeur")
                        .build());
                System.out.println(">>> [SMARTCAMPUS] Enseignant créé : prof@smartcampus.tn / prof123");
            }

            if (!userRepository.existsByEmail("etudiant@smartcampus.tn")) {
                User etuUser = User.builder()
                        .nom("Bennani")
                        .prenom("Sara")
                        .email("etudiant@smartcampus.tn")
                        .password(passwordEncoder.encode("etudiant123"))
                        .role(Role.ETUDIANT)
                        .build();

                etudiantRepository.save(Etudiant.builder()
                        .user(etuUser)
                        .matricule("ETU-TEST-01")
                        .annee(1)
                        .build());
                System.out.println(">>> [SMARTCAMPUS] Étudiant créé : etudiant@smartcampus.tn / etudiant123");
            }
        };
    }
}