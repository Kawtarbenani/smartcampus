package com.smartcampus.backend.dto;
import lombok.Data;
@Data
public class NoteRequest {
    private Long etudiantId;
    private Long moduleId;
    private Double noteCc;
    private Double noteExamen;
}