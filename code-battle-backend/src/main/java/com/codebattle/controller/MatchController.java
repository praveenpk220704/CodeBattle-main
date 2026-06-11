package com.codebattle.controller;

import com.codebattle.entity.Match;
import com.codebattle.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/match")
public class MatchController {

    @Autowired
    private MatchService matchService;

    @PostMapping("/create")
    public ResponseEntity<Match> createMatch(
            @RequestBody(required = false) java.util.Map<String, String> body,
            Authentication authentication) {
        String battleType = (body != null && body.containsKey("battleType")) ? body.get("battleType") : "DSA";
        String difficulty = (body != null && body.containsKey("difficulty")) ? body.get("difficulty") : "EASY";
        String language = (body != null && body.containsKey("language")) ? body.get("language") : "JAVA";
        return ResponseEntity.ok(matchService.createOrJoinMatch(authentication.getName(), battleType, difficulty, language));
    }

    @GetMapping("/status/{username}")
    public ResponseEntity<Match> getMatchStatus(@PathVariable String username) {
        Match match = matchService.getMatchStatus(username);
        if (match == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(match);
    }

    @PostMapping("/accept")
    public ResponseEntity<Match> acceptMatch(
            @RequestBody java.util.Map<String, Long> body,
            Authentication authentication) {
        Long matchId = body.get("matchId");
        return ResponseEntity.ok(matchService.acceptMatch(matchId, authentication.getName()));
    }

    @PostMapping("/timeout")
    public ResponseEntity<Match> timeoutMatch(
            @RequestBody java.util.Map<String, Long> body) {
        Long matchId = body.get("matchId");
        return ResponseEntity.ok(matchService.timeoutMatch(matchId));
    }
}
