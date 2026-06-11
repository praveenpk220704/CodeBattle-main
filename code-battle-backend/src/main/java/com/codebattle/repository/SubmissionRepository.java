package com.codebattle.repository;

import com.codebattle.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    
    @EntityGraph(attributePaths = {"user", "match", "problem"})
    List<Submission> findByUserId(Long userId);
    
    @EntityGraph(attributePaths = {"user", "match", "problem"})
    List<Submission> findByMatchId(Long matchId);
    
    @EntityGraph(attributePaths = {"user", "match", "problem"})
    List<Submission> findByMatchIdAndUserIdOrderBySubmittedAtDesc(Long matchId, Long userId);
}
