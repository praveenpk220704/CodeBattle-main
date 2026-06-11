package com.codebattle.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "leaderboard")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Leaderboard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Builder.Default
    private Integer score = 0;
    
    @Builder.Default
    private Integer wins = 0;
    
    @Builder.Default
    private Integer losses = 0;
    
    @Builder.Default
    private Integer totalBattles = 0;

    @Builder.Default
    private Double winRate = 0.0;
    
    @Builder.Default
    private Integer rating = 1000;
}
