package com.codebattle.repository;

import com.codebattle.entity.BattleResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BattleResultRepository extends JpaRepository<BattleResult, Long> {
    List<BattleResult> findByMatchId(Long matchId);
}
