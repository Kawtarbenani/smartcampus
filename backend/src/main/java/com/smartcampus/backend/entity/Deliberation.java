package com.smartcampus.backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "deliberation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deliberation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "moyenne_generale", nullable = false)
    private Double moyenneGenerale;

    @Column(nullable = false, length = 30)
    private String statut; // ADMIS, RATTRAPAGE

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "semestre_id", nullable = false)
    private Semestre semestre;

    @Builder.Default
    @Column(nullable = false)
    private Boolean validee = false;

    @Column(name = "date_validation")
    private java.time.LocalDateTime dateValidation;
}