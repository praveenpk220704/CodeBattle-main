package com.codebattle.repository;

import com.codebattle.entity.Match;
import com.codebattle.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;

public interface MatchRepository extends JpaRepository<Match, Long> {
    
    @EntityGraph(attributePaths = {"player1", "player2", "winner"})
    List<Match> findByPlayer1OrPlayer2(User player1, User player2);
    
    @EntityGraph(attributePaths = {"player1", "player2", "winner"})
    Optional<Match> findFirstByStatusOrderByStartTimeDesc(String status);
    
    @EntityGraph(attributePaths = {"player1", "player2", "winner"})
    Optional<Match> findFirstByStatusAndTopicOrderByStartTimeDesc(String status, String topic);

    @EntityGraph(attributePaths = {"player1", "player2", "winner"})
    Optional<Match> findFirstByStatusAndBattleTypeAndDifficultyOrderByStartTimeDesc(String status, String battleType, String difficulty);

    @EntityGraph(attributePaths = {"player1", "player2", "winner"})
    Optional<Match> findByBattleId(java.util.UUID battleId);

    @EntityGraph(attributePaths = {"player1", "player2", "winner"})
    List<Match> findByStatusAndBattleTypeAndDifficultyAndLanguage(String status, String battleType, String difficulty, String language);

    List<Match> findByStatusAndBattleTypeAndDifficulty(String waiting, String upperCase, String upperCase1);
}
