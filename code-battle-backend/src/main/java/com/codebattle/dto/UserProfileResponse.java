package com.codebattle.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileResponse {
    private Long id;
    private String username;
    private String email;
    private Integer rating;
    private Integer wins;
    private Integer losses;
    private String role;
}
