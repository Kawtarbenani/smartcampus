package com.smartcampus.backend.controller;

import com.smartcampus.backend.dto.DeliberationResponse;
import com.smartcampus.backend.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/deliberations")
@RequiredArgsConstructor
public class DeliberationAdminController {

    private final NoteService noteService;

    @GetMapping("/semestre/{semestreId}")
    public List<DeliberationResponse> getBySemestre(@PathVariable Long semestreId) {
        return noteService.getDeliberationsBySemestre(semestreId);
    }

    @PostMapping("/semestre/{semestreId}/valider")
    public List<DeliberationResponse> validerSemestre(@PathVariable Long semestreId) {
        return noteService.validerSemestre(semestreId);
    }
}