package com.codebattle.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, columnDefinition = "uuid")
    @Builder.Default
    private UUID battleId = UUID.randomUUID();

    @ManyToOne
    @JoinColumn(name = "player1_id", nullable = false)
    private User player1;

    @ManyToOne
    @JoinColumn(name = "player2_id")
    private User player2;

    @ElementCollection
    private List<Long> problemIds;
    
    private String status; // WAITING, FOUND, IN_PROGRESS, COMPLETED, DECLINED
    private String topic;  // DSA, PROGRAMMING, SQL, FRONTEND
    private String battleType;
    private String difficulty;
    private String language;

    @Builder.Default
    private Integer totalQuestions = 0;

    @Builder.Default
    private Boolean player1Accepted = false;
    @Builder.Default
    private Boolean player2Accepted = false;

    @Builder.Default
    private Integer player1Score = 0;
    @Builder.Default
    private Integer player2Score = 0;

    @Builder.Default
    private Integer player1SolvedCount = 0;
    @Builder.Default
    private Integer player2SolvedCount = 0;

    @Builder.Default
    private Integer player1PassedCases = 0;
    @Builder.Default
    private Integer player2PassedCases = 0;

    private LocalDateTime player1FinishTime;
    private LocalDateTime player2FinishTime;

    @Builder.Default
    private Integer player1RatingChange = 0;
    @Builder.Default
    private Integer player2RatingChange = 0;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    
    @ManyToOne
    @JoinColumn(name = "winner_id")
    private User winner;
}
