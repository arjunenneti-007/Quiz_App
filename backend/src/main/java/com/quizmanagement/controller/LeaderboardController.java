package com.quizmanagement.controller;

import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.phase9.LeaderboardEntryDto;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/leaderboards")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/quiz/{quizId}")
    public ApiResponse<List<LeaderboardEntryDto>> quizLeaderboard(
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Quiz leaderboard fetched", leaderboardService.getQuizLeaderboard(quizId, currentUser));
    }

    @GetMapping("/overall")
    public ApiResponse<List<LeaderboardEntryDto>> overallLeaderboard(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Overall leaderboard fetched", leaderboardService.getOverallLeaderboard(currentUser));
    }
}
