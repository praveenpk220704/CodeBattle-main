package com.codebattle.service;

import com.codebattle.entity.Match;
import com.codebattle.entity.Problem;
import com.codebattle.entity.User;
import com.codebattle.repository.MatchRepository;
import com.codebattle.repository.ProblemRepository;
import com.codebattle.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.Collections;

@Service
@Transactional
public class MatchService {

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private com.codebattle.repository.LeaderboardRepository leaderboardRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public Match createOrJoinMatch(String username, String battleType, String difficulty, String language) {
        // Validate battle type and language constraints
        // Normalize battle type string (replace spaces with underscores) and convert to upper case
        String battleUpper = battleType.replaceAll("\\s+", "_").toUpperCase();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("DSA".equals(battleUpper) || "PROBLEM_SOLVING".equals(battleUpper)) {
            // DSA and Problem Solving allow Java or Python; default to Java if not provided
            if (language == null || language.isEmpty()) {
                language = "JAVA"; // default
            } else {
                String langUpper = language.toUpperCase();
                if (!"JAVA".equals(langUpper) && !"PYTHON".equals(langUpper)) {
                    throw new RuntimeException("Invalid language for " + battleUpper + " battle. Allowed: JAVA, PYTHON");
                }
                language = langUpper;
            }
        } else if ("JAVA".equals(battleUpper)) {
            // Java battle must be Java
            language = "JAVA";
        } else if ("PYTHON".equals(battleUpper)) {
            // Python battle must be Python
            language = "PYTHON";
        } else if ("SQL".equals(battleUpper)) {
            // SQL battle must be SQL and ignore language param
            language = "SQL";
        } else if ("MIXED".equals(battleUpper)) {
            // Mixed battle allows Java or Python selection
            if (language == null || language.isEmpty()) {
                language = "JAVA"; // default to Java
            } else {
                String langUpper = language.toUpperCase();
                if (!"JAVA".equals(langUpper) && !"PYTHON".equals(langUpper)) {
                    throw new RuntimeException("Invalid language for MIXED battle. Allowed: JAVA, PYTHON");
                }
                language = langUpper;
            }
        } else {
            throw new RuntimeException("Unsupported battle type: " + battleType);
        }

        // Find all waiting matches for the same category, difficulty, and language
        List<Match> waitingMatches;
        if (language != null && !language.isEmpty()) {
            waitingMatches = matchRepository.findByStatusAndBattleTypeAndDifficultyAndLanguage("WAITING", battleType.toUpperCase(), difficulty.toUpperCase(), language.toUpperCase());
        } else {
            waitingMatches = matchRepository.findByStatusAndBattleTypeAndDifficulty("WAITING", battleType.toUpperCase(), difficulty.toUpperCase());
        }

        Match bestMatch = null;
        int minRatingDiff = Integer.MAX_VALUE;
        for (Match m : waitingMatches) {
            if (m.getPlayer1().getId().equals(user.getId())) {
                continue;
            }
            int diff = Math.abs(m.getPlayer1().getRating() - user.getRating());
            if (diff < minRatingDiff) {
                minRatingDiff = diff;
                bestMatch = m;
            }
        }

        if (bestMatch != null) {
            bestMatch.setPlayer2(user);
            bestMatch.setStatus("FOUND");
            bestMatch.setPlayer1Accepted(false);
            bestMatch.setPlayer2Accepted(false);

            // Re-populate problemIds if the waiting match was created with empty list (legacy fix)
            if (bestMatch.getProblemIds() == null || bestMatch.getProblemIds().isEmpty()) {
                List<Long> repopulatedIds = new ArrayList<>();
                int required = "MIXED".equalsIgnoreCase(bestMatch.getBattleType()) ? 5 : 2;

                List<String> dsaTags = Arrays.asList("Arrays", "Strings", "HashMap", "Stack", "Queue", "Linked List", "Trees", "Graphs", "Recursion", "Dynamic Programming");
                List<String> psTags = Arrays.asList("Logic Problems", "Greedy", "Optimization", "Simulation", "Mathematical Thinking", "Real World Scenarios");
                List<String> sqlTags = Arrays.asList("Joins", "Group By", "Having", "Window Functions", "CTE", "Ranking", "Aggregations", "Subqueries");
                List<String> javaTags = Arrays.asList("OOP", "Collections", "Streams", "Exception Handling", "Multithreading", "Java 8+");
                List<String> pythonTags = Arrays.asList("Lists", "Dictionaries", "Generators", "Decorators", "OOP", "Pythonic Coding");

                String bt = bestMatch.getBattleType() != null ? bestMatch.getBattleType().toUpperCase() : "DSA";
                String diff = bestMatch.getDifficulty() != null ? bestMatch.getDifficulty().toUpperCase() : "EASY";
                String lang = bestMatch.getLanguage() != null ? bestMatch.getLanguage().toUpperCase() : "JAVA";

                if ("MIXED".equalsIgnoreCase(bt)) {
                    assignRandomProblemByTagsWithFallback(dsaTags, diff, lang, "DSA", repopulatedIds);
                    assignRandomProblemByTagsWithFallback(psTags, diff, lang, "PROBLEM_SOLVING", repopulatedIds);
                    assignRandomProblemByTagsWithFallback(sqlTags, diff, "SQL", "SQL", repopulatedIds);
                    List<String> specificLangTags = "PYTHON".equalsIgnoreCase(lang) ? pythonTags : javaTags;
                    String specificLangTopic = "PYTHON".equalsIgnoreCase(lang) ? "PYTHON" : "JAVA";
                    assignRandomProblemByTagsWithFallback(specificLangTags, diff, lang, specificLangTopic, repopulatedIds);
                    assignRandomProblemWithFallback(null, "HARD", lang, repopulatedIds);
                } else {
                    List<String> targetTags;
                    if ("DSA".equals(bt)) targetTags = dsaTags;
                    else if ("PROBLEM_SOLVING".equals(bt) || "PROGRAMMING".equals(bt)) targetTags = psTags;
                    else if ("SQL".equals(bt)) targetTags = sqlTags;
                    else if ("PYTHON".equals(bt)) targetTags = pythonTags;
                    else targetTags = javaTags;

                    List<Problem> candidates = getProblemsWithFallback(targetTags, bt, diff, lang);
                    Collections.shuffle(candidates);
                    candidates.stream().limit(required).forEach(p -> repopulatedIds.add(p.getId()));
                }

                // Global last-resort fallback
                if (repopulatedIds.isEmpty()) {
                    List<Problem> all = problemRepository.findAll();
                    Collections.shuffle(all);
                    all.stream().limit(required).forEach(p -> repopulatedIds.add(p.getId()));
                }

                bestMatch.setProblemIds(repopulatedIds);
                bestMatch.setTotalQuestions(required);
                System.out.println("Re-populated " + repopulatedIds.size() + " problems for legacy empty match id=" + bestMatch.getId());
            }

            matchRepository.save(bestMatch);

            // Notify both players that a match was found (Proposed state)
            messagingTemplate.convertAndSend("/topic/match-status/" + bestMatch.getPlayer1().getUsername(), bestMatch);
            messagingTemplate.convertAndSend("/topic/match-status/" + bestMatch.getPlayer2().getUsername(), bestMatch);
            return bestMatch;
        }

        // Generate problems based on exact rules
        List<Long> assignedProblemIds = new ArrayList<>();
        int requiredQuestions = "MIXED".equalsIgnoreCase(battleType) ? 5 : 2;

        List<String> dsaTags = Arrays.asList("Arrays", "Strings", "HashMap", "Stack", "Queue", "Linked List", "Trees", "Graphs", "Recursion", "Dynamic Programming");
        List<String> psTags = Arrays.asList("Logic Problems", "Greedy", "Optimization", "Simulation", "Mathematical Thinking", "Real World Scenarios");
        List<String> sqlTags = Arrays.asList("Joins", "Group By", "Having", "Window Functions", "CTE", "Ranking", "Aggregations", "Subqueries");
        List<String> javaTags = Arrays.asList("OOP", "Collections", "Streams", "Exception Handling", "Multithreading", "Java 8+");
        List<String> pythonTags = Arrays.asList("Lists", "Dictionaries", "Generators", "Decorators", "OOP", "Pythonic Coding");

        if ("MIXED".equalsIgnoreCase(battleType)) {
            assignRandomProblemByTagsWithFallback(dsaTags, difficulty, language, "DSA", assignedProblemIds);
            assignRandomProblemByTagsWithFallback(psTags, difficulty, language, "PROBLEM_SOLVING", assignedProblemIds);
            assignRandomProblemByTagsWithFallback(sqlTags, difficulty, "SQL", "SQL", assignedProblemIds);

            List<String> specificLangTags = "PYTHON".equalsIgnoreCase(language) ? pythonTags : javaTags;
            String specificLangTopic = "PYTHON".equalsIgnoreCase(language) ? "PYTHON" : "JAVA";
            assignRandomProblemByTagsWithFallback(specificLangTags, difficulty, language, specificLangTopic, assignedProblemIds);

            // 1 Advanced Challenge (any pool, HARD difficulty) — fallback to any difficulty
            assignRandomProblemWithFallback(null, "HARD", language, assignedProblemIds);
        } else {
            List<String> targetTags;
            String dbTopic = battleType.toUpperCase();
            if ("DSA".equals(dbTopic)) targetTags = dsaTags;
            else if ("PROBLEM_SOLVING".equals(dbTopic) || "PROGRAMMING".equals(dbTopic)) targetTags = psTags;
            else if ("SQL".equals(dbTopic)) targetTags = sqlTags;
            else if ("PYTHON".equals(dbTopic)) targetTags = pythonTags;
            else targetTags = javaTags; // Default JAVA

            List<Problem> matchingProblems = getProblemsWithFallback(targetTags, dbTopic, difficulty, language);
            Collections.shuffle(matchingProblems);
            matchingProblems.stream().limit(requiredQuestions).forEach(p -> assignedProblemIds.add(p.getId()));
        }

        // Final global fallback: fill remaining slots with any available problems
        if (assignedProblemIds.size() < requiredQuestions) {
            System.err.println("Warning: Not enough problems found via filters. Requested: " + requiredQuestions + ", Found: " + assignedProblemIds.size() + ". Filling with global fallback.");
            List<Problem> allProblems = problemRepository.findAll();
            Collections.shuffle(allProblems);
            for (Problem p : allProblems) {
                if (assignedProblemIds.size() >= requiredQuestions) break;
                if (!assignedProblemIds.contains(p.getId())) {
                    assignedProblemIds.add(p.getId());
                }
            }
        }

        if (assignedProblemIds.isEmpty()) {
            throw new RuntimeException("No problems are available in the database. Please ask an admin to add questions.");
        }

        Match newMatch = Match.builder()
                .player1(user)
                .problemIds(assignedProblemIds)
                .battleType(battleType.toUpperCase())
                .difficulty(difficulty.toUpperCase())
                .language(language != null ? language.toUpperCase() : null)
                .topic(battleType.toUpperCase())
                .totalQuestions(requiredQuestions)
                .status("WAITING")
                .player1Accepted(false)
                .player2Accepted(false)
                .startTime(LocalDateTime.now())
                .build();
        
        return matchRepository.save(newMatch);
    }

    /**
     * Returns a problem list using a 4-level fallback:
     * 1. tags + difficulty + language
     * 2. tags + difficulty (any language)
     * 3. topic + difficulty
     * 4. difficulty only
     */
    private List<Problem> getProblemsWithFallback(List<String> tags, String topic, String difficulty, String language) {
        List<Problem> problems;
        boolean isSql = "SQL".equalsIgnoreCase(topic) || "SQL".equalsIgnoreCase(language);

        // Level 1: tags + difficulty + language (skip for SQL)
        if (!isSql && language != null && !language.isEmpty()) {
            problems = problemRepository.findByTagsInAndDifficultyAndLanguage(tags, difficulty.toUpperCase(), language.toUpperCase());
            if (problems != null && !problems.isEmpty()) return problems;
        }

        // Level 2: tags + difficulty (ignore language)
        problems = problemRepository.findByTagsInAndDifficulty(tags, difficulty.toUpperCase());
        if (problems != null && !problems.isEmpty()) return problems;

        // Level 3: topic + difficulty
        problems = problemRepository.findByTopicAndDifficulty(topic.toUpperCase(), difficulty.toUpperCase());
        if (problems != null && !problems.isEmpty()) return problems;

        // Level 4: difficulty only
        problems = problemRepository.findByDifficulty(difficulty.toUpperCase());
        if (problems != null && !problems.isEmpty()) return problems;

        // Level 5: return all problems as last resort
        return problemRepository.findAll();
    }

    /**
     * Assigns one problem by tags with fallback, avoiding already-assigned IDs.
     */
    private void assignRandomProblemByTagsWithFallback(List<String> tags, String difficulty, String language, String topic, List<Long> problemIds) {
        List<Problem> candidates = getProblemsWithFallback(tags, topic, difficulty, language);
        if (candidates != null && !candidates.isEmpty()) {
            Collections.shuffle(candidates);
            for (Problem p : candidates) {
                if (!problemIds.contains(p.getId())) {
                    problemIds.add(p.getId());
                    return;
                }
            }
            // If all are duplicates just add the first
            problemIds.add(candidates.get(0).getId());
        }
    }

    /**
     * Assigns one problem randomly (used for the advanced MIXED challenge) with fallback.
     */
    private void assignRandomProblemWithFallback(String topic, String difficulty, String language, List<Long> problemIds) {
        List<Problem> problems;
        // Try HARD + language first
        if (language != null && !language.isEmpty()) {
            problems = problemRepository.findByDifficultyAndLanguage(difficulty.toUpperCase(), language.toUpperCase());
            if (problems != null && !problems.isEmpty()) {
                Collections.shuffle(problems);
                for (Problem p : problems) {
                    if (!problemIds.contains(p.getId())) { problemIds.add(p.getId()); return; }
                }
            }
        }
        // Try HARD any language
        problems = problemRepository.findByDifficulty(difficulty.toUpperCase());
        if (problems != null && !problems.isEmpty()) {
            Collections.shuffle(problems);
            for (Problem p : problems) {
                if (!problemIds.contains(p.getId())) { problemIds.add(p.getId()); return; }
            }
        }
        // Try any problem not yet assigned
        List<Problem> all = problemRepository.findAll();
        Collections.shuffle(all);
        for (Problem p : all) {
            if (!problemIds.contains(p.getId())) { problemIds.add(p.getId()); return; }
        }
    }

    public Match getMatchStatus(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Match> matches = matchRepository.findByPlayer1OrPlayer2(user, user);
        return matches.stream()
                .filter(m -> !m.getStatus().equals("COMPLETED") && !m.getStatus().equals("DECLINED"))
                .findFirst()
                .orElse(null);
    }

    public Match acceptMatch(Long matchId, String username) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new RuntimeException("Match not found"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (match.getPlayer1().getId().equals(user.getId())) {
            match.setPlayer1Accepted(true);
        } else if (match.getPlayer2() != null && match.getPlayer2().getId().equals(user.getId())) {
            match.setPlayer2Accepted(true);
        } else {
            throw new RuntimeException("User is not part of this match");
        }

        if (match.getPlayer1Accepted() && match.getPlayer2Accepted()) {
            match.setStatus("IN_PROGRESS");
            match.setStartTime(LocalDateTime.now().plusSeconds(3)); // 3 seconds countdown
        }

        Match updatedMatch = matchRepository.save(match);
        
        // Broadcast update
        messagingTemplate.convertAndSend("/topic/match-status/" + match.getPlayer1().getUsername(), updatedMatch);
        messagingTemplate.convertAndSend("/topic/match-status/" + match.getPlayer2().getUsername(), updatedMatch);
        
        return updatedMatch;
    }

    @Autowired
    private SubmissionService submissionService;

    public Match timeoutMatch(Long matchId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new RuntimeException("Match not found"));
        
        if (!match.getStatus().equals("COMPLETED")) {
            match.setStatus("COMPLETED");
            match.setEndTime(LocalDateTime.now());
            
            User winner = submissionService.determineWinner(match);
            match.setWinner(winner);
            matchRepository.save(match);

            if (winner != null) {
                submissionService.updateLeaderboards(match, winner);
                messagingTemplate.convertAndSend("/topic/match/" + match.getBattleId(), "Match Completed! Winner: " + winner.getUsername());
            } else {
                messagingTemplate.convertAndSend("/topic/match/" + match.getBattleId(), "Match Completed! It's a draw.");
            }
        }
        return match;
    }
}
