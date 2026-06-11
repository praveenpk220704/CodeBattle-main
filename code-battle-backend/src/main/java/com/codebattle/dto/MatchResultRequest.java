package com.codebattle.dto;

import lombok.Data;

@Data
public class MatchResultRequest {
    private Long matchId;
    private Boolean passed;
    private Integer executionTimeMs;
    private Integer memoryUsedKb;
    private String submittedCode;
}
