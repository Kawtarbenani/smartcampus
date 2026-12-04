package com.smartcampus.backend.dto;
import lombok.Builder;
import lombok.Data;
@Data
@Builder
public class DeliberationResponse {
    private Long id;
    private String semestreCode;
    private String semestreLibelle;
    private String anneeUniversitaire;
    private Double moyenneGenerale;
    private String statut;
}