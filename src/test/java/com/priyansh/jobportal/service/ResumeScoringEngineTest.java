package com.priyansh.jobportal.service;

import com.priyansh.jobportal.entity.Application;
import com.priyansh.jobportal.entity.Job;
import com.priyansh.jobportal.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ResumeScoringEngine Tests")
class ResumeScoringEngineTest {

    private ResumeScoringEngine scoringEngine;

    @BeforeEach
    void setUp() {
        scoringEngine = new ResumeScoringEngine();
    }

    private Job buildJob(String skills) {
        return Job.builder()
            .id(1L)
            .title("Java Backend Developer")
            .requiredSkills(skills)
            .build();
    }

    private Application buildApplication(String resumeText, String skills) {
        User candidate = User.builder().email("test@example.com").fullName("Test User").build();
        return Application.builder()
            .candidate(candidate)
            .resumeText(resumeText)
            .candidateSkills(skills)
            .build();
    }

    @Test
    @DisplayName("Perfect skill match should score 70+ base points")
    void perfectSkillMatch_shouldScoreHigh() {
        Job job = buildJob("java,spring-boot,kafka,postgresql");
        Application app = buildApplication(
            "Experienced backend developer with Java, Spring Boot, Kafka and PostgreSQL",
            "java,spring-boot,kafka,postgresql"
        );

        scoringEngine.score(app, job);

        assertThat(app.getResumeScore()).isGreaterThanOrEqualTo(70);
        assertThat(app.getMatchedSkills()).contains("java");
        assertThat(app.getMatchedSkills()).contains("kafka");
    }

    @Test
    @DisplayName("Zero skill match should give low score")
    void noSkillMatch_shouldScoreLow() {
        Job job = buildJob("kubernetes,terraform,golang");
        Application app = buildApplication(
            "Frontend developer with HTML CSS React experience",
            "html,css,react"
        );

        scoringEngine.score(app, job);

        assertThat(app.getResumeScore()).isLessThan(40);
        assertThat(app.getMatchedSkills()).isEmpty();
    }

    @Test
    @DisplayName("Production experience keywords give bonus points")
    void productionKeywords_shouldAddBonusPoints() {
        Job job = buildJob("java,spring-boot");
        String resumeWithProductionExp =
            "Architected and deployed production microservices with Java and Spring Boot. " +
            "Led a team of 4 engineers building scalable enterprise systems.";
        Application app = buildApplication(resumeWithProductionExp, "java,spring-boot");

        scoringEngine.score(app, job);

        // Should score higher than pure skill match alone due to exp bonus
        assertThat(app.getResumeScore()).isGreaterThanOrEqualTo(80);
    }

    @Test
    @DisplayName("Score should never exceed 100")
    void score_shouldNeverExceed100() {
        Job job = buildJob("java,spring-boot,kafka,postgresql,redis,docker");
        String richResume =
            "Architected, deployed and optimized scalable production microservices. " +
            "Led enterprise-grade high-availability systems. AWS Certified Developer. " +
            "Java Spring Boot Kafka PostgreSQL Redis Docker expertise.";
        Application app = buildApplication(richResume, "java,spring-boot,kafka,postgresql,redis,docker");

        scoringEngine.score(app, job);

        assertThat(app.getResumeScore()).isLessThanOrEqualTo(100);
    }

    @Test
    @DisplayName("Partial skill match should give proportional score")
    void partialSkillMatch_shouldGivePartialScore() {
        Job job = buildJob("java,spring-boot,kafka,postgresql,redis");
        Application app = buildApplication(
            "Java developer with Spring Boot experience",
            "java,spring-boot"
        );

        scoringEngine.score(app, job);

        // 2 out of 5 skills = 28 base points, so well under 70
        assertThat(app.getResumeScore()).isGreaterThan(0);
        assertThat(app.getResumeScore()).isLessThan(70);
    }

    @Test
    @DisplayName("Matched skills should only contain required skills that are present in resume")
    void matchedSkills_shouldOnlyContainMatches() {
        Job job = buildJob("java,python,golang");
        Application app = buildApplication("Java developer", "java,javascript");

        scoringEngine.score(app, job);

        assertThat(app.getMatchedSkills()).contains("java");
        assertThat(app.getMatchedSkills()).doesNotContain("python");
        assertThat(app.getMatchedSkills()).doesNotContain("golang");
    }
}
