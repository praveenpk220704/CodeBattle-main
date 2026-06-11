package com.codebattle.service;

import com.codebattle.dto.SubmissionRequest;
import com.codebattle.dto.SubmissionResponse;
import com.codebattle.entity.Leaderboard;
import com.codebattle.entity.Match;
import com.codebattle.entity.Problem;
import com.codebattle.entity.Submission;
import com.codebattle.entity.User;
import com.codebattle.repository.LeaderboardRepository;
import com.codebattle.repository.MatchRepository;
import com.codebattle.repository.ProblemRepository;
import com.codebattle.repository.SubmissionRepository;
import com.codebattle.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.codebattle.entity.TestCase;
import com.codebattle.dto.ExecutionResult;
import com.codebattle.dto.MatchProgressResponse;

@Service
public class SubmissionService {

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private LeaderboardRepository leaderboardRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private DockerSandboxService dockerSandboxService;

    private final ExecutorService executionQueue = Executors.newFixedThreadPool(10);

    public SubmissionResponse runCode(SubmissionRequest request, String username) {
        Problem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new RuntimeException("Problem not found"));

        ExecutionResult result = dockerSandboxService.executeCode(request.getLanguage(), request.getCode(), problem.getSampleInput());

        String status = "EXECUTED_SUCCESSFULLY";
        String message = result.getOutput();

        if (result.isCompileError()) {
            status = "COMPILATION_ERROR";
            message = result.getError();
        } else if (result.isTimeout()) {
            status = "TIME_LIMIT_EXCEEDED";
            message = "Execution timed out.";
        } else if (result.isRuntimeError()) {
            status = "RUNTIME_ERROR";
            message = result.getError();
        }

        return SubmissionResponse.builder()
                .problemId(request.getProblemId())
                .status(status)
                .executionTime((int) result.getExecutionTimeMs())
                .message(message)
                .build();
    }

    public SubmissionResponse submitCode(SubmissionRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Match match = matchRepository.findById(request.getMatchId())
                .orElseThrow(() -> new RuntimeException("Match not found"));
        
        Problem problem = problemRepository.findById(request.getProblemId())
                .orElseThrow(() -> new RuntimeException("Problem not found"));

        // Eagerly fetch and copy the test cases to a standard ArrayList to prevent
        // Hibernate LazyInitializationException in the async thread.
        List<TestCase> safeTestCases;
        if (problem.getTestCases() != null) {
            safeTestCases = new java.util.ArrayList<>(problem.getTestCases());
        } else {
            safeTestCases = new java.util.ArrayList<>();
        }
        
        String sampleInput = problem.getSampleInput();
        String sampleOutput = problem.getSampleOutput();

        // Eagerly copy problemIds to prevent LazyInitializationException in the async thread
        int totalProblems = (match.getProblemIds() != null) ? match.getProblemIds().size() : 0;

        // Use CompletableFuture to run in queue
        CompletableFuture.supplyAsync(() -> {
            try {

            // If match is already COMPLETED, just re-send the completion notification
            // (frontend may have missed it due to WebSocket timing)
            if ("COMPLETED".equals(match.getStatus())) {
                Match completedMatch = matchRepository.findById(match.getId()).orElse(match);
                String winnerMsg = completedMatch.getWinner() != null
                    ? "Match Completed! Winner: " + completedMatch.getWinner().getUsername()
                    : "Match Completed! It's a draw.";
                messagingTemplate.convertAndSend("/topic/match/" + completedMatch.getBattleId(), winnerMsg);
                SubmissionResponse alreadyDone = SubmissionResponse.builder()
                        .problemId(problem.getId())
                        .status("MATCH_COMPLETED")
                        .message(winnerMsg)
                        .build();
                messagingTemplate.convertAndSend("/topic/user/" + username + "/submission", alreadyDone);
                return alreadyDone;
            }

            List<TestCase> testCases = safeTestCases;
            if (testCases.isEmpty()) {
                // Fallback to sample if no test cases
                TestCase dummy = new TestCase();
                dummy.setInput(sampleInput);
                dummy.setExpectedOutput(sampleOutput);
                testCases = List.of(dummy);
            }

            String finalStatus = "ACCEPTED";
            int maxExecutionTime = 0;
            int passedCount = 0;
            String errorMessage = "";

            if ("QUIZ".equalsIgnoreCase(problem.getTopic())) {
                String out = request.getCode() != null ? request.getCode().trim() : "";
                String exp = problem.getExpectedOutput() != null ? problem.getExpectedOutput().trim() : "";
                if (out.equalsIgnoreCase(exp)) {
                    passedCount = 1;
                } else {
                    finalStatus = "WRONG_ANSWER";
                    errorMessage = "Wrong answer selected.";
                }
            } else {
                for (TestCase tc : testCases) {
                    ExecutionResult result = dockerSandboxService.executeCode(request.getLanguage(), request.getCode(), tc.getInput());
                    
                    maxExecutionTime = Math.max(maxExecutionTime, (int) result.getExecutionTimeMs());

                    if (result.isCompileError()) {
                        finalStatus = "COMPILATION_ERROR";
                        errorMessage = result.getError();
                        break;
                    } else if (result.isTimeout()) {
                        finalStatus = "TIME_LIMIT_EXCEEDED";
                        break;
                    } else if (result.isRuntimeError()) {
                        finalStatus = "RUNTIME_ERROR";
                        errorMessage = result.getError();
                        break;
                    } else {
                        String out = result.getOutput().trim();
                        String exp = tc.getExpectedOutput() != null ? tc.getExpectedOutput().trim() : "";
                        if (!out.equals(exp)) {
                            finalStatus = "WRONG_ANSWER";
                            errorMessage = "Expected: " + exp + "\nGot: " + out;
                            break;
                        } else {
                            passedCount++;
                        }
                    }
                }
            }

            boolean passed = finalStatus.equals("ACCEPTED");
            
            Submission submission = Submission.builder()
                    .user(user)
                    .match(match)
                    .problem(problem)
                    .code(request.getCode())
                    .language(request.getLanguage())
                    .status(finalStatus)
                    .executionTime(maxExecutionTime)
                    .build();
            
            submission = submissionRepository.save(submission);

            // Calculate points
            int earnedScore = 0;
            if (passed) {
                if ("HARD".equalsIgnoreCase(problem.getDifficulty())) {
                    earnedScore = 300;
                } else if ("MEDIUM".equalsIgnoreCase(problem.getDifficulty())) {
                    earnedScore = 200;
                } else {
                    earnedScore = 100;
                }
            }

            Match latestMatch = matchRepository.findById(match.getId()).orElse(match);
            boolean isPlayer1 = latestMatch.getPlayer1().getId().equals(user.getId());
            
            if (isPlayer1) {
                latestMatch.setPlayer1PassedCases(latestMatch.getPlayer1PassedCases() + passedCount);
                if (passed && latestMatch.getPlayer1SolvedCount() < totalProblems) {
                    latestMatch.setPlayer1SolvedCount(latestMatch.getPlayer1SolvedCount() + 1);
                    latestMatch.setPlayer1Score(latestMatch.getPlayer1Score() + earnedScore);
                    if (latestMatch.getPlayer1SolvedCount() == totalProblems) {
                        latestMatch.setPlayer1FinishTime(LocalDateTime.now());
                    }
                }
            } else if (latestMatch.getPlayer2() != null && latestMatch.getPlayer2().getId().equals(user.getId())) {
                latestMatch.setPlayer2PassedCases(latestMatch.getPlayer2PassedCases() + passedCount);
                if (passed && latestMatch.getPlayer2SolvedCount() < totalProblems) {
                    latestMatch.setPlayer2SolvedCount(latestMatch.getPlayer2SolvedCount() + 1);
                    latestMatch.setPlayer2Score(latestMatch.getPlayer2Score() + earnedScore);
                    if (latestMatch.getPlayer2SolvedCount() == totalProblems) {
                        latestMatch.setPlayer2FinishTime(LocalDateTime.now());
                    }
                }
            }

            matchRepository.save(latestMatch);

            // Broadcast progress
            MatchProgressResponse progress = MatchProgressResponse.builder()
                    .username(user.getUsername())
                    .score(isPlayer1 ? latestMatch.getPlayer1Score() : latestMatch.getPlayer2Score())
                    .problemsSolved(isPlayer1 ? latestMatch.getPlayer1SolvedCount() : latestMatch.getPlayer2SolvedCount())
                    .testCasesPassed(isPlayer1 ? latestMatch.getPlayer1PassedCases() : latestMatch.getPlayer2PassedCases())
                    .build();
            messagingTemplate.convertAndSend("/topic/match/" + latestMatch.getBattleId() + "/progress", progress);

            // Check if match should complete
            int requiredToWin = totalProblems;
            boolean player1Done = latestMatch.getPlayer1SolvedCount() >= requiredToWin;
            boolean player2Done = latestMatch.getPlayer2() != null && latestMatch.getPlayer2SolvedCount() >= requiredToWin;

            if ((player1Done || player2Done) && !latestMatch.getStatus().equals("COMPLETED")) {
                latestMatch.setStatus("COMPLETED");
                latestMatch.setEndTime(LocalDateTime.now());
                
                // Determine winner
                User winner = determineWinner(latestMatch);
                latestMatch.setWinner(winner);
                matchRepository.save(latestMatch);
                
                if (winner != null) {
                    updateLeaderboards(latestMatch, winner);
                    messagingTemplate.convertAndSend("/topic/match/" + latestMatch.getBattleId(), "Match Completed! Winner: " + winner.getUsername());
                } else {
                    messagingTemplate.convertAndSend("/topic/match/" + latestMatch.getBattleId(), "Match Completed! It's a draw.");
                }
            }

            // Send live result to user's specific topic or match topic
            String uiMessage = passed ? "All test cases passed!" : (finalStatus.equals("WRONG_ANSWER") ? "Failed. " + errorMessage : errorMessage);
            int totalCount = "QUIZ".equalsIgnoreCase(problem.getTopic()) ? 1 : testCases.size();
            SubmissionResponse response = SubmissionResponse.builder()
                    .id(submission.getId())
                    .problemId(problem.getId())
                    .status(finalStatus)
                    .executionTime(maxExecutionTime)
                    .message(passedCount + "/" + totalCount + " test cases passed. " + uiMessage)
                    .build();
                    
            messagingTemplate.convertAndSend("/topic/user/" + username + "/submission", response);
            
            return response;
            } catch (Exception e) {
                e.printStackTrace();
                // Send error response via websocket
                SubmissionResponse errorResponse = SubmissionResponse.builder()
                        .problemId(problem.getId())
                        .status("RUNTIME_ERROR")
                        .message("Internal server error during execution: " + e.getMessage())
                        .build();
                messagingTemplate.convertAndSend("/topic/user/" + username + "/submission", errorResponse);
                return errorResponse;
            }
        }, executionQueue);

        // Return a pending response immediately
        return SubmissionResponse.builder()
                .problemId(problem.getId())
                .status("PENDING")
                .message("Execution queued...")
                .build();
    }

    public void updateLeaderboards(Match match, User winner) {
        User loser = match.getPlayer1().getId().equals(winner.getId()) ? match.getPlayer2() : match.getPlayer1();
        
        if (loser == null) return;

        Leaderboard winnerBoard = leaderboardRepository.findByUserId(winner.getId());
        Leaderboard loserBoard = leaderboardRepository.findByUserId(loser.getId());

        if (winnerBoard != null) {
            winnerBoard.setWins(winnerBoard.getWins() + 1);
            winnerBoard.setScore(winnerBoard.getScore() + 15);
            winnerBoard.setTotalBattles(winnerBoard.getTotalBattles() + 1);
            winnerBoard.setWinRate((double) winnerBoard.getWins() / winnerBoard.getTotalBattles() * 100);
            leaderboardRepository.save(winnerBoard);
            
            winner.setRating(winner.getRating() + 25);
            match.setPlayer1RatingChange(match.getPlayer1().getId().equals(winner.getId()) ? 25 : -15);
            match.setPlayer2RatingChange(match.getPlayer2().getId().equals(winner.getId()) ? 25 : -15);
            userRepository.save(winner);
        }

        if (loserBoard != null) {
            loserBoard.setLosses(loserBoard.getLosses() + 1);
            loserBoard.setTotalBattles(loserBoard.getTotalBattles() + 1);
            loserBoard.setWinRate((double) loserBoard.getWins() / loserBoard.getTotalBattles() * 100);
            leaderboardRepository.save(loserBoard);
            
            loser.setRating(loser.getRating() - 15);
            userRepository.save(loser);
        }
    }

    public User determineWinner(Match match) {
        if (match.getPlayer2() == null) return match.getPlayer1();

        int p1Solved = match.getPlayer1SolvedCount();
        int p2Solved = match.getPlayer2SolvedCount();
        
        if (p1Solved != p2Solved) {
            return p1Solved > p2Solved ? match.getPlayer1() : match.getPlayer2();
        }

        int p1Cases = match.getPlayer1PassedCases();
        int p2Cases = match.getPlayer2PassedCases();
        if (p1Cases != p2Cases) {
            return p1Cases > p2Cases ? match.getPlayer1() : match.getPlayer2();
        }

        int p1Score = match.getPlayer1Score();
        int p2Score = match.getPlayer2Score();
        if (p1Score != p2Score) {
            return p1Score > p2Score ? match.getPlayer1() : match.getPlayer2();
        }

        if (match.getPlayer1FinishTime() != null && match.getPlayer2FinishTime() != null) {
            return match.getPlayer1FinishTime().isBefore(match.getPlayer2FinishTime()) ? match.getPlayer1() : match.getPlayer2();
        } else if (match.getPlayer1FinishTime() != null) {
            return match.getPlayer1();
        } else if (match.getPlayer2FinishTime() != null) {
            return match.getPlayer2();
        }

        return null; // Draw
    }

    public List<Submission> getUserSubmissions(Long userId) {
        return submissionRepository.findByUserId(userId);
    }
}
