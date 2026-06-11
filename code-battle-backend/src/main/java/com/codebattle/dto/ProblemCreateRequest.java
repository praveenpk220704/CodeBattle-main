package com.codebattle.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProblemCreateRequest {
    @NotBlank(message = "Title is mandatory")
    private String title;
    
    @NotBlank(message = "Description is mandatory")
    private String description;
    
    @NotBlank(message = "Difficulty is mandatory")
    private String difficulty;
    
    @NotBlank(message = "Topic is mandatory")
    private String topic;
    
    private String language;
    private java.util.List<String> tags;
    
    private String inputFormat;
    private String outputFormat;
    private String sampleInput;
    private String sampleOutput;
    private String constraints;
    private String starterCode;
    private String testCases;
    private String expectedOutput;
}
