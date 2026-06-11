package com.codebattle.repository;

import com.codebattle.entity.Leaderboard;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;

public interface LeaderboardRepository extends JpaRepository<Leaderboard, Long> {
    
    @EntityGraph(attributePaths = {"user"})
    List<Leaderboard> findAllByOrderByScoreDesc();
    
    @EntityGraph(attributePaths = {"user"})
    Leaderboard findByUserId(Long userId);
}
