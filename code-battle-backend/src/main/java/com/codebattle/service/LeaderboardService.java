package com.codebattle.service;

import com.codebattle.entity.Leaderboard;
import com.codebattle.repository.LeaderboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeaderboardService {

    @Autowired
    private LeaderboardRepository leaderboardRepository;

    public List<Leaderboard> getTopLeaderboard() {
        return leaderboardRepository.findAllByOrderByScoreDesc();
    }
}
