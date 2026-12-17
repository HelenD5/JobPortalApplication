package com.jobportalapplication.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResumeMatchingServiceTest {

    private final ResumeMatchingService service = new ResumeMatchingService();

    @Test
    void returnsFullScoreWhenNoSkillsRequired() {
        assertEquals(100.0, service.calculateMatchingScore("", "Java, React"));
        assertEquals(100.0, service.calculateMatchingScore(null, "Java"));
    }

    @Test
    void returnsZeroWhenApplicantHasNoSkills() {
        assertEquals(0.0, service.calculateMatchingScore("Java, Spring Boot", ""));
        assertEquals(0.0, service.calculateMatchingScore("Java, Spring Boot", null));
    }

    @Test
    void calculatesCaseInsensitiveAndPartialSkillMatch() {
        double score = service.calculateMatchingScore(
                "Java, Spring Boot, MySQL, Docker",
                "java, spring boot, react"
        );
        assertEquals(50.0, score);
    }

    @Test
    void roundsScoreToOneDecimalPlace() {
        double score = service.calculateMatchingScore(
                "Java, Spring Boot, Docker",
                "Java, Docker"
        );
        assertEquals(66.7, score);
    }
}
