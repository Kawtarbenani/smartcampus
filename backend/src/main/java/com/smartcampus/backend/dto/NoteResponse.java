package com.smartcampus.backend.dto;
import lombok.Builder;
import lombok.Data;
@Data
@Builder
public class NoteResponse {
    private Long id;
    private Long etudiantId;
    private String etudiantMatricule;
    private String etudiantNomComplet;
    private Long moduleId;
    private String moduleCode;
    private String moduleNom;
    private Integer credits;
    private Double noteCc;
    private Double noteExamen;
    private Double moyenneModule;
}
