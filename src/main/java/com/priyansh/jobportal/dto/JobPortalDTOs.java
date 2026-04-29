package com.priyansh.jobportal.dto;

import com.priyansh.jobportal.entity.Application;
import com.priyansh.jobportal.entity.Job;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

public class JobPortalDTOs {

    // ── Auth ────────────────────────────────────────────────
    @Data
    public static class RegisterRequest {
        @NotBlank private String fullName;
        @Email @NotBlank private String email;
        @NotBlank @Size(min = 8) private String password;
        @NotNull private com.priyansh.jobportal.entity.User.Role role;
    }

    @Data
    public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Builder @Data
    public static class AuthResponse {
        private String token;
        private String email;
        private String fullName;
        private String role;
    }

    // ── Job ─────────────────────────────────────────────────
    @Data
    public static class CreateJobRequest {
        @NotBlank private String title;
        @NotBlank private String description;
        @NotBlank private String company;
        @NotBlank private String location;
        @NotBlank private String requiredSkills;   // "java,spring-boot,kafka"
        private Integer minExperienceYears;
        private String salaryRange;
    }

    @Builder @Data
    public static class JobResponse {
        private Long id;
        private String title;
        private String description;
        private String company;
        private String location;
        private String requiredSkills;
        private Integer minExperienceYears;
        private String salaryRange;
        private Job.JobStatus status;
        private String postedBy;
        private LocalDateTime createdAt;
    }

    // ── Application ─────────────────────────────────────────
    @Data
    public static class ApplyRequest {
        @NotBlank(message = "Resume text is required")
        @Size(min = 100, message = "Resume content too short — min 100 characters")
        private String resumeText;

        @NotBlank(message = "Provide your skills, e.g: java,spring-boot,kafka")
        private String candidateSkills;
    }

    @Builder @Data
    public static class ApplicationResponse {
        private Long id;
        private String candidateName;
        private String candidateEmail;
        private String jobTitle;
        private Integer resumeScore;
        private String matchedSkills;
        private Application.ApplicationStatus status;
        private String recruiterNotes;
        private LocalDateTime appliedAt;
        private LocalDateTime reviewedAt;
    }
}
