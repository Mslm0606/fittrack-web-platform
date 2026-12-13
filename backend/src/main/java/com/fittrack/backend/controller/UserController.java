package com.fittrack.backend.controller;

import com.fittrack.backend.dto.RankLevelResponse;
import com.fittrack.backend.entity.User;
import com.fittrack.backend.entity.WorkoutLog;
import com.fittrack.backend.repository.UserRepository;
import com.fittrack.backend.repository.WorkoutLogRepository;
import com.fittrack.backend.service.CompetitionService;
import com.fittrack.backend.service.GamificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final WorkoutLogRepository workoutLogRepository;
    private final GamificationService gamificationService;
    private final CompetitionService competitionService;

    @GetMapping("/me")
    public ResponseEntity<Object> getCurrentUser(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Kullanici bulunamadi!"));

        RankLevelResponse rankInfo = gamificationService.calculateUserRankAndLevels(authentication.getName());
        List<WorkoutLog> userLogs = workoutLogRepository.findByUserIdOrderByWorkoutDateDesc(user.getId());
        List<String> earnedBadges = competitionService.calculateUserBadges(userLogs);

        return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "firstName", user.getFirstName(),
                "lastName", user.getLastName(),
                "email", user.getEmail(),
                "role", user.getRole(),
                "overallLevel", rankInfo.getOverallLevel(),
                "rankTitle", rankInfo.getRankTitle(),
                "badges", earnedBadges
        ));
    }

    @GetMapping("/rank")
    public ResponseEntity<RankLevelResponse> getUserRankDetails(Authentication authentication) {
        return ResponseEntity.ok(gamificationService.calculateUserRankAndLevels(authentication.getName()));
    }
}