package com.codebattle.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubmissionResponse {
    private Long id;
    private Long problemId;
    private String status;
    private Integer executionTime;
    private String message;
}
