package com.codebattle.controller;

import com.codebattle.dto.SubmissionRequest;
import com.codebattle.dto.SubmissionResponse;
import com.codebattle.entity.Submission;
import com.codebattle.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submission")
public class SubmissionController {

    @Autowired
    private SubmissionService submissionService;

    @PostMapping("/run")
    public ResponseEntity<SubmissionResponse> runCode(@Valid @RequestBody SubmissionRequest request, Authentication authentication) {
        return ResponseEntity.ok(submissionService.runCode(request, authentication.getName()));
    }

    @PostMapping("/submit")
    public ResponseEntity<SubmissionResponse> submitCode(@Valid @RequestBody SubmissionRequest request, Authentication authentication) {
        return ResponseEntity.ok(submissionService.submitCode(request, authentication.getName()));
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<List<Submission>> getUserSubmissions(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getUserSubmissions(id));
    }
}
