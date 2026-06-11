package com.codebattle.service;

import com.codebattle.dto.ProblemCreateRequest;
import com.codebattle.dto.ProblemResponse;
import com.codebattle.entity.Problem;
import com.codebattle.repository.ProblemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProblemService {

    @Autowired
    private ProblemRepository problemRepository;

    public Problem createProblem(ProblemCreateRequest request) {
        validateProblem(request);

        Problem problem = Problem.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .difficulty(request.getDifficulty())
                .topic(request.getTopic())
                .inputFormat(request.getInputFormat())
                .outputFormat(request.getOutputFormat())
                .sampleInput(request.getSampleInput())
                .sampleOutput(request.getSampleOutput())
                .constraints(request.getConstraints())
                .starterCode(request.getStarterCode())
                .testCasesJson(request.getTestCases())
                .expectedOutput(request.getExpectedOutput())
                .language(request.getLanguage())
                .tags(request.getTags())
                .build();
        return problemRepository.save(problem);
    }

    private void validateProblem(ProblemCreateRequest request) {
        if (request.getDescription() == null || request.getDescription().trim().length() < 30) {
            throw new RuntimeException("Validation Failed: Problem description is too short. Must be at least 30 characters.");
        }
        String titleLower = request.getTitle().toLowerCase();
        String descLower = request.getDescription().toLowerCase();
        
        if (titleLower.contains("add two numbers") || titleLower.contains("calculator") || titleLower.contains("sum") || titleLower.contains("addition") || titleLower.contains("subtraction") || titleLower.contains("demo") || titleLower.contains("tutorial")) {
            throw new RuntimeException("Validation Failed: Basic addition/subtraction/demo/tutorial problems are not allowed.");
        }
        
        if (descLower.contains("demo") || descLower.contains("tutorial") || descLower.contains("basic input/output")) {
            throw new RuntimeException("Validation Failed: Demo, tutorial, or basic input/output questions are not allowed.");
        }
        
        if (request.getSampleInput() != null && request.getSampleOutput() != null) {
            String in = request.getSampleInput().trim();
            String out = request.getSampleOutput().trim();
            if ((in.equals("1 2") && out.equals("3")) || (in.equals("2 3") && out.equals("5"))) {
                throw new RuntimeException("Validation Failed: Trivial sample inputs detected (e.g. 1 2 -> 3).");
            }
        }
        
        if ("EASY".equalsIgnoreCase(request.getDifficulty()) && descLower.contains("tutorial")) {
            throw new RuntimeException("Validation Failed: Tutorial level questions are not allowed.");
        }
    }

    public List<ProblemResponse> getAllProblems() {
        return problemRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public ProblemResponse getProblemById(Long id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Problem not found"));
        return mapToResponse(problem);
    }

    public List<ProblemResponse> getProblemsByTopic(String topic) {
        return problemRepository.findByTopic(topic).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<ProblemResponse> getProblemsByDifficulty(String difficulty) {
        return problemRepository.findByDifficulty(difficulty).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public void deleteProblem(Long id) {
        if (!problemRepository.existsById(id)) {
            throw new RuntimeException("Problem not found");
        }
        problemRepository.deleteById(id);
    }

    public Problem updateProblem(Long id, ProblemCreateRequest request) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Problem not found"));
        
        problem.setTitle(request.getTitle());
        problem.setDescription(request.getDescription());
        problem.setDifficulty(request.getDifficulty());
        problem.setTopic(request.getTopic());
        problem.setInputFormat(request.getInputFormat());
        problem.setOutputFormat(request.getOutputFormat());
        problem.setSampleInput(request.getSampleInput());
        problem.setSampleOutput(request.getSampleOutput());
        problem.setConstraints(request.getConstraints());
        problem.setStarterCode(request.getStarterCode());
        problem.setTestCasesJson(request.getTestCases());
        problem.setExpectedOutput(request.getExpectedOutput());
        problem.setLanguage(request.getLanguage());
        problem.setTags(request.getTags());
        
        return problemRepository.save(problem);
    }

    private ProblemResponse mapToResponse(Problem problem) {
        return ProblemResponse.builder()
                .id(problem.getId())
                .title(problem.getTitle())
                .description(problem.getDescription())
                .difficulty(problem.getDifficulty())
                .topic(problem.getTopic())
                .inputFormat(problem.getInputFormat())
                .outputFormat(problem.getOutputFormat())
                .sampleInput(problem.getSampleInput())
                .sampleOutput(problem.getSampleOutput())
                .constraints(problem.getConstraints())
                .starterCode(problem.getStarterCode())
                .language(problem.getLanguage())
                .tags(problem.getTags())
                .build();
    }
}
