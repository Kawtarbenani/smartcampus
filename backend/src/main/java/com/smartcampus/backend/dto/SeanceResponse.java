package com.smartcampus.backend.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
public class SeanceResponse {
    private Long id;
    private LocalDate dateSeance;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private String groupe;
    private Long moduleId;
    private String moduleCode;
    private String moduleNom;
    private Long enseignantId;
    private String enseignantNomComplet;
    private Long salleId;
    private String salleCode;
    private String salleNom;
}