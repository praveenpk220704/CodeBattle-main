package com.codebattle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionResult {
    private String output;
    private String error;
    private long executionTimeMs;
    private boolean isTimeout;
    private boolean isCompileError;
    private boolean isRuntimeError;
}
