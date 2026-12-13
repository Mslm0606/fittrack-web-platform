package com.fittrack.backend.controller;

import com.fittrack.backend.dto.WeeklyCompetitionResponse;
import com.fittrack.backend.service.CompetitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/competitions")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionService competitionService;

    @GetMapping("/weekly")
    public ResponseEntity<WeeklyCompetitionResponse> getWeeklyCompetition(Authentication authentication) {
        return ResponseEntity.ok(competitionService.getWeeklyLeagueLeaderboard(authentication.getName()));
    }
}