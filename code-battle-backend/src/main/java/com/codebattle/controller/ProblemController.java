package com.codebattle.controller;

import com.codebattle.dto.ProblemCreateRequest;
import com.codebattle.dto.ProblemResponse;
import com.codebattle.entity.Problem;
import com.codebattle.service.ProblemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/problem")
public class ProblemController {

    @Autowired
    private ProblemService problemService;

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Problem> createProblem(@Valid @RequestBody ProblemCreateRequest request) {
        return ResponseEntity.ok(problemService.createProblem(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Problem> updateProblem(@PathVariable Long id, @Valid @RequestBody ProblemCreateRequest request) {
        return ResponseEntity.ok(problemService.updateProblem(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteProblem(@PathVariable Long id) {
        problemService.deleteProblem(id);
        return ResponseEntity.ok("Problem deleted successfully");
    }

    @GetMapping("/all")
    public ResponseEntity<List<ProblemResponse>> getAllProblems() {
        return ResponseEntity.ok(problemService.getAllProblems());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProblemResponse> getProblemById(@PathVariable Long id) {
        return ResponseEntity.ok(problemService.getProblemById(id));
    }

    @GetMapping("/topic/{topic}")
    public ResponseEntity<List<ProblemResponse>> getProblemsByTopic(@PathVariable String topic) {
        return ResponseEntity.ok(problemService.getProblemsByTopic(topic.toUpperCase()));
    }

    @GetMapping("/difficulty/{level}")
    public ResponseEntity<List<ProblemResponse>> getProblemsByDifficulty(@PathVariable String level) {
        return ResponseEntity.ok(problemService.getProblemsByDifficulty(level.toUpperCase()));
    }
}
