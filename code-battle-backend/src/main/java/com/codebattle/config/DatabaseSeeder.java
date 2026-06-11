package com.codebattle.config;

import com.codebattle.entity.Leaderboard;
import com.codebattle.entity.Problem;
import com.codebattle.entity.User;
import com.codebattle.repository.LeaderboardRepository;
import com.codebattle.repository.ProblemRepository;
import com.codebattle.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProblemRepository problemRepository;

    @Autowired
    private LeaderboardRepository leaderboardRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            seedUsers();
        }
        if (problemRepository.count() == 0) {
            seedProblems();
        }
    }

    private void seedUsers() {
        User user1 = User.builder().username("demo1").email("demo1@test.com").password(passwordEncoder.encode("password")).rating(1200).build();
        User user2 = User.builder().username("demo2").email("demo2@test.com").password(passwordEncoder.encode("password")).rating(1100).build();
        
        userRepository.saveAll(List.of(user1, user2));

        Leaderboard lb1 = Leaderboard.builder().user(user1).score(500).wins(10).losses(5).totalBattles(15).winRate(66.6).rating(1200).build();
        Leaderboard lb2 = Leaderboard.builder().user(user2).score(400).wins(8).losses(7).totalBattles(15).winRate(53.3).rating(1100).build();
        
        leaderboardRepository.saveAll(List.of(lb1, lb2));
    }

    private void seedProblems() {
        problemRepository.deleteAll();
        List<Problem> problems = new ArrayList<>();
        
        String[] topics = {"DSA", "PROGRAMMING", "SQL", "QUIZ", "JAVA", "JAVASCRIPT", "PYTHON"};
        String[] difficulties = {"EASY", "MEDIUM", "HARD"};
        
        for (String topic : topics) {
            for (String difficulty : difficulties) {
                for (int i = 1; i <= 5; i++) {
                    String title = topic + " " + difficulty.toLowerCase() + " problem " + i;
                    String description;
                    String expectedOutput;
                    String starterCode;

                    if ("QUIZ".equalsIgnoreCase(topic)) {
                        if (i == 1) {
                            description = "Which of the following is correct in " + difficulty.toLowerCase() + "?\n\n" +
                                    "A) Option A description\n" +
                                    "B) Option B description\n" +
                                    "C) Option C description\n" +
                                    "D) Option D description";
                            expectedOutput = "A";
                        } else if (i == 2) {
                            description = "Identify the correct statement for " + difficulty.toLowerCase() + " level quiz:\n\n" +
                                    "A) Statement A\n" +
                                    "B) Statement B\n" +
                                    "C) Statement C\n" +
                                    "D) Statement D";
                            expectedOutput = "B";
                        } else if (i == 3) {
                            description = "What is the expected result of this " + difficulty.toLowerCase() + " question?\n\n" +
                                    "A) Answer is A\n" +
                                    "B) Answer is B\n" +
                                    "C) Answer is C\n" +
                                    "D) Answer is D";
                            expectedOutput = "C";
                        } else if (i == 4) {
                            description = "Which of these is most optimal for this scenario?\n\n" +
                                    "A) Solution A\n" +
                                    "B) Solution B\n" +
                                    "C) Solution C\n" +
                                    "D) Solution D";
                            expectedOutput = "D";
                        } else {
                            description = "Choose the true statement below:\n\n" +
                                    "A) Statement A is correct\n" +
                                    "B) Statement B is correct\n" +
                                    "C) Statement C is correct\n" +
                                    "D) Statement D is correct";
                            expectedOutput = "A";
                        }
                        starterCode = "";
                    } else if ("JAVA".equalsIgnoreCase(topic)) {
                        description = "Implement java solution for " + difficulty.toLowerCase() + " task " + i + ".";
                        expectedOutput = "output" + i;
                        starterCode = "import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        Scanner sc = new Scanner(System.in);\n        // Write Java solution here\n        System.out.println(\"output" + i + "\");\n    }\n}";
                    } else if ("PYTHON".equalsIgnoreCase(topic)) {
                        description = "Implement Python solution for " + difficulty.toLowerCase() + " task " + i + ".";
                        expectedOutput = "output" + i;
                        starterCode = "# Write Python solution here\nprint(\"output" + i + "\")";
                    } else if ("JAVASCRIPT".equalsIgnoreCase(topic)) {
                        description = "Implement JavaScript solution for " + difficulty.toLowerCase() + " task " + i + ".";
                        expectedOutput = "output" + i;
                        starterCode = "const fs = require('fs');\n// Write JavaScript solution here\nconsole.log(\"output" + i + "\");";
                    } else if ("SQL".equalsIgnoreCase(topic)) {
                        description = "Write a SQL query for " + difficulty.toLowerCase() + " task " + i + ". Table structure: employees (id INT, name VARCHAR, salary INT).";
                        expectedOutput = "output" + i;
                        starterCode = "-- Write SQL query\nSELECT * FROM employees;";
                    } else {
                        description = "Solve this " + difficulty.toLowerCase() + " coding problem " + i + ".";
                        expectedOutput = "output" + i;
                        starterCode = "import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        // Solve coding problem\n        System.out.println(\"output" + i + "\");\n    }\n}";
                    }

                    Problem problem = Problem.builder()
                            .title(title)
                            .description(description)
                            .difficulty(difficulty)
                            .topic(topic)
                            .inputFormat("Standard Input")
                            .outputFormat("Standard Output")
                            .sampleInput("1")
                            .sampleOutput(expectedOutput)
                            .constraints("Time limit: 1s")
                            .starterCode(starterCode)
                            .expectedOutput(expectedOutput)
                            .build();

                    if (!"QUIZ".equalsIgnoreCase(topic)) {
                        com.codebattle.entity.TestCase tc = com.codebattle.entity.TestCase.builder()
                                .input("1")
                                .expectedOutput(expectedOutput)
                                .isHidden(false)
                                .problem(problem)
                                .build();
                        problem.setTestCases(new ArrayList<>(List.of(tc)));
                    }

                    problems.add(problem);
                }
            }
        }
        problemRepository.saveAll(problems);
    }
}
