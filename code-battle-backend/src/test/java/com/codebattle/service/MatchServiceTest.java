package com.codebattle.service;

import com.codebattle.entity.Match;
import com.codebattle.entity.Problem;
import com.codebattle.entity.User;
import com.codebattle.repository.MatchRepository;
import com.codebattle.repository.ProblemRepository;
import com.codebattle.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MatchServiceTest {

    @Mock
    private MatchRepository matchRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProblemRepository problemRepository;
    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private MatchService matchService;

    private User userA;
    private User userB;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userA = new User();
        userA.setId(1L);
        userA.setUsername("alice");
        userA.setRating(1500);
        userB = new User();
        userB.setId(2L);
        userB.setUsername("bob");
        userB.setRating(1520);
    }

    // Helper to create a dummy problem with given tags and language
    private Problem dummyProblem(Long id, List<String> tags, String difficulty, String language) {
        Problem p = new Problem();
        p.setId(id);
        p.setTags(tags);
        p.setDifficulty(difficulty);
        p.setLanguage(language);
        return p;
    }

    @Test
    void dsaBattleAssignsExactlyTwoQuestionsWithAllowedTags() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(userA));
        when(matchRepository.findByStatusAndBattleTypeAndDifficulty(anyString(), anyString(), anyString()))
                .thenReturn(new ArrayList<>());
        // Seed problems matching DSA tags
        List<Problem> dsaProblems = Arrays.asList(
                dummyProblem(1L, Arrays.asList("Arrays"), "EASY", "JAVA"),
                dummyProblem(2L, Arrays.asList("Strings"), "EASY", "JAVA"),
                dummyProblem(3L, Arrays.asList("Graphs"), "EASY", "JAVA")
        );
        when(problemRepository.findByTagsInAndDifficulty(anyList(), eq("EASY"))).thenReturn(dsaProblems);

        Match match = matchService.createOrJoinMatch("alice", "DSA", "EASY", "JAVA");
        assertEquals(2, match.getProblemIds().size(), "DSA battle must have exactly 2 questions");
        // verify that all assigned problems contain only allowed DSA tags
        List<Long> ids = match.getProblemIds();
        List<Problem> assigned = new ArrayList<>();
        for (Long id : ids) {
            assigned.add(dsaProblems.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null));
        }
        for (Problem p : assigned) {
            assertTrue(p.getTags().stream().anyMatch(tag ->
                    Arrays.asList("Arrays","Strings","HashMap","Stack","Queue","Linked List","Trees","Graphs","Recursion","Dynamic Programming").contains(tag)
            ), "Assigned DSA problem contains invalid tag");
        }
    }

    @Test
    void mixedBattleGetsCorrectComposition() {
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(userA));
        when(matchRepository.findByStatusAndBattleTypeAndDifficulty(anyString(), anyString(), anyString()))
                .thenReturn(new ArrayList<>());
        // DSA, PS, SQL, language‑specific, advanced
        List<Problem> dsa = List.of(dummyProblem(10L, List.of("Arrays"), "EASY", "JAVA"));
        List<Problem> ps = List.of(dummyProblem(11L, List.of("Logic Problems"), "EASY", "JAVA"));
        List<Problem> sql = List.of(dummyProblem(12L, List.of("Joins"), "EASY", "SQL"));
        List<Problem> javaSpec = List.of(dummyProblem(13L, List.of("OOP"), "EASY", "JAVA"));
        List<Problem> advanced = List.of(
                dummyProblem(14L, List.of("Graphs"), "HARD", "JAVA"),
                dummyProblem(15L, List.of("Greedy"), "HARD", "JAVA")
        );
        // Basic stubs for repository calls used in mixed logic
        when(problemRepository.findByTagsInAndDifficulty(anyList(), anyString()))
                .thenReturn(dsa);
        when(problemRepository.findByTagsInAndDifficultyAndLanguage(anyList(), anyString(), anyString()))
                .thenReturn(dsa);
        when(problemRepository.findByTagsInAndDifficulty(anyList(), anyString()))
                .thenReturn(ps);
        when(problemRepository.findByTagsInAndDifficultyAndLanguage(anyList(), anyString(), eq("SQL")))
                .thenReturn(sql);
        when(problemRepository.findByTagsInAndDifficultyAndLanguage(anyList(), anyString(), anyString()))
                .thenReturn(javaSpec);
        when(problemRepository.findByDifficultyAndLanguage(eq("HARD"), anyString()))
                .thenReturn(advanced);

        Match match = matchService.createOrJoinMatch("alice", "MIXED", "EASY", "JAVA");
        assertEquals(5, match.getProblemIds().size(), "Mixed battle must have exactly 5 questions");
    }
}
