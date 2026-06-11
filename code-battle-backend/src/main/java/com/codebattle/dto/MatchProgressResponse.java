package com.codebattle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchProgressResponse {
    private String username;
    private int score;
    private int problemsSolved;
    private int testCasesPassed;
}
