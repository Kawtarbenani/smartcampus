package com.smartcampus.backend.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class SeanceRequest {
    private LocalDate dateSeance;   // format "2026-12-10"
    private LocalTime heureDebut;   // format "08:30"
    private LocalTime heureFin;     // format "10:30"
    private String groupe;
    private Long moduleId;
    private Long enseignantId;
    private Long salleId;
}