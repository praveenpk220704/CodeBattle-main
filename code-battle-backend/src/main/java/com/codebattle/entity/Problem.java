package com.codebattle.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "problems")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Problem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition="TEXT", nullable = false)
    private String description;

    private String difficulty; // EASY, MEDIUM, HARD
    private String topic;      // DSA, PROGRAMMING, SQL, JAVA, PYTHON

    private String language;   // e.g. JAVA, PYTHON, SQL, etc.

    @ElementCollection
    private List<String> tags = new ArrayList<>();

    @Column(columnDefinition="TEXT")
    private String inputFormat;

    @Column(columnDefinition="TEXT")
    private String outputFormat;

    @Column(columnDefinition="TEXT")
    private String sampleInput;

    @Column(columnDefinition="TEXT")
    private String sampleOutput;

    @Column(columnDefinition="TEXT")
    private String constraints;

    @Column(columnDefinition="TEXT")
    private String starterCode;

    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TestCase> testCases = new ArrayList<>();

    @Column(columnDefinition="TEXT")
    private String testCasesJson; // Legacy field

    @Column(columnDefinition="TEXT")
    private String expectedOutput;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
