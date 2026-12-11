package com.smartcampus.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class DeliberationResponse {
    private Long id;
    private Long etudiantId;
    private String etudiantMatricule;
    private String etudiantNomComplet;
    private String filiereCode;
    private String semestreCode;
    private String semestreLibelle;
    private String anneeUniversitaire;
    private Double moyenneGenerale;
    private String statut;
    private Boolean validee;
    private LocalDateTime dateValidation;
}