package com.smartcampus.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {
    private long totalEtudiants;
    private long totalEnseignants;
    private long totalFilieres;
    private long totalModules;
    private long totalSeances;
    private long totalSalles;
    private long totalDeliberations;
}