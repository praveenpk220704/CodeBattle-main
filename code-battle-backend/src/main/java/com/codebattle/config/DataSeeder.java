package com.codebattle.config;

import com.codebattle.entity.Problem;
import com.codebattle.repository.ProblemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private ProblemRepository problemRepository;

    @Override
    public void run(String... args) throws Exception {
        if (!problemRepository.findByTopic("SQL").isEmpty() && problemRepository.count() > 5) {
            System.out.println("Database already contains categorized problems. Skipping seeding.");
            return;
        }

        // Optional: clear existing bad data
        // problemRepository.deleteAll();

        System.out.println("Seeding database with high-quality categorized problems...");

        // DSA - Arrays (EASY)
        problemRepository.save(Problem.builder()
                .title("Two Sum Target")
                .description("Given an array of integers, return indices of the two numbers such that they add up to a specific target.\nYou may assume that each input would have exactly one solution, and you may not use the same element twice.")
                .difficulty("EASY")
                .topic("DSA")
                .tags(Arrays.asList("Arrays", "HashMap"))
                .inputFormat("First line contains the array size N. Second line contains N integers. Third line contains the target sum.")
                .sampleInput("4\n2 7 11 15\n9")
                .sampleOutput("0 1")
                .constraints("2 <= N <= 10^4\n-10^9 <= nums[i] <= 10^9")
                .starterCode("// Write your code here")
                .build());

        // DSA - Strings (MEDIUM)
        problemRepository.save(Problem.builder()
                .title("Longest Substring Without Repeating Characters")
                .description("Given a string s, find the length of the longest substring without repeating characters.")
                .difficulty("MEDIUM")
                .topic("DSA")
                .tags(Arrays.asList("Strings", "HashMap"))
                .inputFormat("A single line containing the string s.")
                .sampleInput("abcabcbb")
                .sampleOutput("3")
                .constraints("0 <= s.length <= 5 * 10^4\ns consists of English letters, digits, symbols and spaces.")
                .starterCode("// Write your code here")
                .build());

        // DSA - Graphs (HARD)
        problemRepository.save(Problem.builder()
                .title("Network Delay Time")
                .description("You are given a network of n nodes, labeled from 1 to n. You are given times, a list of travel times as directed edges times[i] = (u, v, w), where u is the source node, v is the target node, and w is the time it takes for a signal to travel from source to target.\nWe will send a signal from a given node k. Return the time it takes for all the n nodes to receive the signal. If it is impossible, return -1.")
                .difficulty("HARD")
                .topic("DSA")
                .tags(Arrays.asList("Graphs", "Dynamic Programming"))
                .inputFormat("First line: N and K. Following lines contain edges.")
                .sampleInput("4 2\n2 1 1\n2 3 1\n3 4 1")
                .sampleOutput("2")
                .constraints("1 <= k <= n <= 100")
                .starterCode("// Write your code here")
                .build());

        // Problem Solving - Logic (EASY)
        problemRepository.save(Problem.builder()
                .title("Valid Palindrome Validator")
                .description("A phrase is a palindrome if, after converting all uppercase letters into lowercase letters and removing all non-alphanumeric characters, it reads the same forward and backward. Alphanumeric characters include letters and numbers.\nGiven a string s, return true if it is a palindrome, or false otherwise.")
                .difficulty("EASY")
                .topic("PROGRAMMING")
                .tags(Arrays.asList("Logic Problems", "Strings"))
                .inputFormat("A string phrase.")
                .sampleInput("A man, a plan, a canal: Panama")
                .sampleOutput("true")
                .constraints("1 <= s.length <= 2 * 10^5")
                .starterCode("// Write your code here")
                .build());

        // Problem Solving - Greedy (MEDIUM)
        problemRepository.save(Problem.builder()
                .title("Jump Game Optimization")
                .description("You are given an integer array nums. You are initially positioned at the array's first index, and each element in the array represents your maximum jump length at that position.\nReturn true if you can reach the last index, or false otherwise.")
                .difficulty("MEDIUM")
                .topic("PROGRAMMING")
                .tags(Arrays.asList("Optimization", "Greedy"))
                .inputFormat("N integers representing jump lengths.")
                .sampleInput("5\n2 3 1 1 4")
                .sampleOutput("true")
                .constraints("1 <= nums.length <= 10^4")
                .starterCode("// Write your code here")
                .build());

        // Problem Solving - Real World (HARD)
        problemRepository.save(Problem.builder()
                .title("Meeting Rooms Scheduling")
                .description("Given an array of meeting time intervals intervals where intervals[i] = [start_i, end_i], return the minimum number of conference rooms required.")
                .difficulty("HARD")
                .topic("PROGRAMMING")
                .tags(Arrays.asList("Real World Scenarios", "Optimization"))
                .inputFormat("First line N intervals. Next N lines contain start and end times.")
                .sampleInput("3\n0 30\n5 10\n15 20")
                .sampleOutput("2")
                .constraints("1 <= intervals.length <= 10^4")
                .starterCode("// Write your code here")
                .build());

        // SQL (EASY)
        problemRepository.save(Problem.builder()
                .title("Combine Two Tables")
                .description("Write an SQL query to report the first name, last name, city, and state of each person in the Person table. If the address of a personId is not present in the Address table, report null instead.")
                .difficulty("EASY")
                .topic("SQL")
                .language("SQL")
                .tags(Arrays.asList("Joins"))
                .inputFormat("Person table (personId, firstName, lastName), Address table (addressId, personId, city, state)")
                .sampleInput("N/A")
                .sampleOutput("firstName | lastName | city | state")
                .constraints("Tables may contain up to 1000 rows.")
                .starterCode("SELECT ... FROM ...")
                .build());

        // SQL (MEDIUM)
        problemRepository.save(Problem.builder()
                .title("Nth Highest Salary")
                .description("Write an SQL query to report the nth highest salary from the Employee table. If there is no nth highest salary, the query should report null.")
                .difficulty("MEDIUM")
                .topic("SQL")
                .language("SQL")
                .tags(Arrays.asList("Window Functions", "Ranking"))
                .inputFormat("Employee table (Id, Salary)")
                .sampleInput("N/A")
                .sampleOutput("nth_highest_salary")
                .constraints("Salary is positive.")
                .starterCode("SELECT ... FROM ...")
                .build());

        // SQL (HARD)
        problemRepository.save(Problem.builder()
                .title("Department Top Three Salaries")
                .description("A company's executives are interested in seeing who earns the most money in each of the company's departments. A high earner in a department is an employee who has a salary in the top three unique salaries for that department.\nWrite an SQL query to find the employees who are high earners in each of the departments.")
                .difficulty("HARD")
                .topic("SQL")
                .language("SQL")
                .tags(Arrays.asList("Window Functions", "Ranking", "Joins"))
                .inputFormat("Employee table (id, name, salary, departmentId), Department table (id, name)")
                .sampleInput("N/A")
                .sampleOutput("Department | Employee | Salary")
                .constraints("None")
                .starterCode("SELECT ... FROM ...")
                .build());

        // Java Only (EASY)
        problemRepository.save(Problem.builder()
                .title("Java Object Oriented Design")
                .description("Design a class 'Car' that encapsulates the properties: make, model, and year. Provide standard getters and setters. Instantiate the class and print its details.")
                .difficulty("EASY")
                .topic("JAVA")
                .language("JAVA")
                .tags(Arrays.asList("OOP"))
                .inputFormat("Three strings representing make, model, and year.")
                .sampleInput("Toyota Corolla 2021")
                .sampleOutput("Toyota Corolla 2021")
                .constraints("None")
                .starterCode("class Car { ... }")
                .build());

        // Java Only (MEDIUM)
        problemRepository.save(Problem.builder()
                .title("Java Stream Filtering")
                .description("Given a list of strings, use Java 8 Streams to filter out strings that start with the letter 'A' and have a length greater than 3. Return the joined result separated by commas.")
                .difficulty("MEDIUM")
                .topic("JAVA")
                .language("JAVA")
                .tags(Arrays.asList("Streams", "Java 8+"))
                .inputFormat("N strings.")
                .sampleInput("5\nApple Ant Awesome Art A")
                .sampleOutput("Apple,Awesome")
                .constraints("1 <= list.size <= 1000")
                .starterCode("import java.util.stream.*;\n// Write your code here")
                .build());

        // Python Only (EASY)
        problemRepository.save(Problem.builder()
                .title("List Comprehensions")
                .description("Given a list of integers, use Python list comprehension to square each even number and discard the odd numbers. Print the resulting list.")
                .difficulty("EASY")
                .topic("PYTHON")
                .language("PYTHON")
                .tags(Arrays.asList("Lists", "Pythonic Coding"))
                .inputFormat("List of integers")
                .sampleInput("1 2 3 4 5")
                .sampleOutput("[4, 16]")
                .constraints("Input list length <= 100")
                .starterCode("def square_evens(nums):\n    pass")
                .build());

        // Python Only (MEDIUM)
        problemRepository.save(Problem.builder()
                .title("Python Decorators")
                .description("Create a decorator 'timer_decorator' that prints 'Execution finished' after the wrapped function completes its execution. Apply it to a given function.")
                .difficulty("MEDIUM")
                .topic("PYTHON")
                .language("PYTHON")
                .tags(Arrays.asList("Decorators", "Pythonic Coding"))
                .inputFormat("None")
                .sampleInput("Call wrapped function")
                .sampleOutput("Execution finished")
                .constraints("None")
                .starterCode("def timer_decorator(func):\n    pass")
                .build());

        System.out.println("Database successfully seeded with questions!");
    }
}
