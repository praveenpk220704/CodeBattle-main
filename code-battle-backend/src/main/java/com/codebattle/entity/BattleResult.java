package com.codebattle.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "battle_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BattleResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Boolean passed;
    private Integer executionTimeMs;
    private Integer memoryUsedKb;
    
    @Column(columnDefinition="TEXT")
    private String submittedCode;
}
