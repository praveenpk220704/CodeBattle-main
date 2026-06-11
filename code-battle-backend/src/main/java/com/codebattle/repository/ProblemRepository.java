package com.codebattle.repository;

import com.codebattle.entity.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProblemRepository extends JpaRepository<Problem, Long> {
    List<Problem> findByTopic(String topic);
    List<Problem> findByDifficulty(String difficulty);
    List<Problem> findByTopicAndDifficulty(String topic, String difficulty);
    List<Problem> findByTopicAndDifficultyAndLanguage(String topic, String difficulty, String language);
    List<Problem> findByDifficultyAndLanguage(String difficulty, String language);
    
    @Query("SELECT DISTINCT p FROM Problem p JOIN p.tags t WHERE t IN :tags AND p.difficulty = :difficulty")
    List<Problem> findByTagsInAndDifficulty(@Param("tags") List<String> tags, @Param("difficulty") String difficulty);
    
    @Query("SELECT DISTINCT p FROM Problem p JOIN p.tags t WHERE t IN :tags AND p.difficulty = :difficulty AND (p.language = :language OR p.language IS NULL)")
    List<Problem> findByTagsInAndDifficultyAndLanguage(@Param("tags") List<String> tags, @Param("difficulty") String difficulty, @Param("language") String language);
    
    @Query(value = "SELECT * FROM problems WHERE topic = ?1 ORDER BY RANDOM() LIMIT 1", nativeQuery = true)
    Optional<Problem> findRandomProblemByTopic(String topic);
}
