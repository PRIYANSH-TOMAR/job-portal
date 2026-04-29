package com.priyansh.jobportal.service;

import com.priyansh.jobportal.entity.Application;
import com.priyansh.jobportal.entity.Job;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Resume Scoring Engine
 *
 * Scores a candidate's resume against a job's required skills using
 * keyword-matching. Returns a score from 0–100 and a list of matched skills.
 *
 * Scoring Formula:
 *   score = (matchedSkills / totalRequiredSkills) * 100
 *   + bonus points for experience keywords
 *   + bonus points for relevant certifications
 */
@Service
public class ResumeScoringEngine {

    private static final List<String> EXPERIENCE_KEYWORDS = List.of(
        "production", "deployed", "optimized", "architected", "led", "designed",
        "microservices", "enterprise", "scalable", "high-availability"
    );

    private static final List<String> CERT_KEYWORDS = List.of(
        "aws certified", "azure certified", "gcp certified", "oracle certified",
        "spring certified", "kubernetes certified"
    );

    /**
     * Score a resume against job requirements.
     * Mutates the application with score and matched skills.
     */
    public void score(Application application, Job job) {
        String resumeLower = application.getResumeText().toLowerCase();

        List<String> requiredSkills = parseSkills(job.getRequiredSkills());
        List<String> candidateSkills = parseSkills(application.getCandidateSkills());

        // Step 1: Skill match scoring (base — up to 70 points)
        List<String> matched = requiredSkills.stream()
            .filter(skill -> candidateSkills.contains(skill) || resumeLower.contains(skill))
            .collect(Collectors.toList());

        double baseScore = requiredSkills.isEmpty() ? 50 :
            ((double) matched.size() / requiredSkills.size()) * 70;

        // Step 2: Experience keyword bonus (up to 20 points)
        long expMatches = EXPERIENCE_KEYWORDS.stream()
            .filter(resumeLower::contains).count();
        double expBonus = Math.min(expMatches * 2, 20);

        // Step 3: Certification bonus (up to 10 points)
        long certMatches = CERT_KEYWORDS.stream()
            .filter(resumeLower::contains).count();
        double certBonus = Math.min(certMatches * 5, 10);

        int finalScore = (int) Math.min(baseScore + expBonus + certBonus, 100);

        application.setResumeScore(finalScore);
        application.setMatchedSkills(String.join(",", matched));
    }

    private List<String> parseSkills(String skills) {
        if (skills == null || skills.isBlank()) return List.of();
        return Arrays.stream(skills.split(","))
            .map(String::trim)
            .map(String::toLowerCase)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toList());
    }
}
