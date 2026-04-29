package com.priyansh.jobportal.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "applications", indexes = {
    @Index(name = "idx_app_candidate", columnList = "candidate_id"),
    @Index(name = "idx_app_job", columnList = "job_id"),
    @Index(name = "idx_app_status", columnList = "status")
})
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id", nullable = false)
    private User candidate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String resumeText;   // Plain text resume content

    @Column(nullable = false)
    private String candidateSkills;  // comma-separated skills from resume

    private Integer resumeScore;     // 0-100 score from scoring engine

    private String matchedSkills;    // skills that matched the job

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    private String recruiterNotes;

    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        status = ApplicationStatus.APPLIED;
    }

    public enum ApplicationStatus {
        APPLIED, UNDER_REVIEW, SHORTLISTED, REJECTED, OFFERED, WITHDRAWN
    }
}
