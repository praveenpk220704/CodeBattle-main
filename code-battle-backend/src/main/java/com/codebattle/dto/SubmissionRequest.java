package com.codebattle.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubmissionRequest {
    @NotNull(message = "Match ID is required")
    private Long matchId;
    
    @NotNull(message = "Problem ID is required")
    private Long problemId;
    
    @NotBlank(message = "Code cannot be empty")
    private String code;
    
    @NotBlank(message = "Language is required")
    private String language;
}
