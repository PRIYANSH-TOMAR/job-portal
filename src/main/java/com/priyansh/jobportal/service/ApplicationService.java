package com.priyansh.jobportal.service;

import com.priyansh.jobportal.dto.JobPortalDTOs.*;
import com.priyansh.jobportal.entity.Application;
import com.priyansh.jobportal.entity.Job;
import com.priyansh.jobportal.entity.User;
import com.priyansh.jobportal.exception.PortalException;
import com.priyansh.jobportal.kafka.ApplicationEvent;
import com.priyansh.jobportal.kafka.ApplicationEventProducer;
import com.priyansh.jobportal.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobService jobService;
    private final ResumeScoringEngine scoringEngine;
    private final ApplicationEventProducer eventProducer;

    @Transactional
    public ApplicationResponse apply(String candidateEmail, Long jobId, ApplyRequest request, User candidate) {

        // Prevent duplicate applications
        if (applicationRepository.existsByCandidateEmailAndJobId(candidateEmail, jobId)) {
            throw new PortalException("You have already applied to this job");
        }

        Job job = jobService.getJobById(jobId);
        if (job.getStatus() != Job.JobStatus.ACTIVE) {
            throw new PortalException("This job is no longer accepting applications");
        }

        Application application = Application.builder()
            .candidate(candidate)
            .job(job)
            .resumeText(request.getResumeText())
            .candidateSkills(request.getCandidateSkills())
            .build();

        // Score the resume against job requirements
        scoringEngine.score(application, job);
        application = applicationRepository.save(application);

        // Auto-shortlist if score >= 70
        if (application.getResumeScore() >= 70) {
            application.setStatus(Application.ApplicationStatus.SHORTLISTED);
            applicationRepository.save(application);
            log.info("Auto-shortlisted candidate {} for job '{}' (score: {})",
                candidateEmail, job.getTitle(), application.getResumeScore());
        }

        // Publish Kafka events
        ApplicationEvent event = buildEvent(application, "APPLICATION_SUBMITTED");
        eventProducer.publishApplicationEvent(event);
        eventProducer.publishNotification(event);

        return mapToResponse(application);
    }

    public Page<ApplicationResponse> getMyApplications(String email, Pageable pageable) {
        return applicationRepository.findByCandidateEmail(email, pageable).map(this::mapToResponse);
    }

    // Recruiter dashboard — ranked by resume score
    public Page<ApplicationResponse> getApplicationsForJob(Long jobId, Pageable pageable) {
        return applicationRepository.findByJobIdOrderByScoreDesc(jobId, pageable).map(this::mapToResponse);
    }

    @Transactional
    public ApplicationResponse updateStatus(Long applicationId, Application.ApplicationStatus newStatus,
                                            String notes, String recruiterEmail) {
        Application application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new PortalException("Application not found: " + applicationId));

        application.setStatus(newStatus);
        application.setRecruiterNotes(notes);
        application.setReviewedAt(LocalDateTime.now());
        application = applicationRepository.save(application);

        String eventType = newStatus == Application.ApplicationStatus.SHORTLISTED ? "SHORTLISTED"
            : newStatus == Application.ApplicationStatus.OFFERED ? "OFFER_EXTENDED" : "STATUS_UPDATED";

        ApplicationEvent event = buildEvent(application, eventType);
        event.setRecruiterEmail(recruiterEmail);
        eventProducer.publishApplicationEvent(event);
        eventProducer.publishNotification(event);

        return mapToResponse(application);
    }

    private ApplicationEvent buildEvent(Application app, String eventType) {
        return ApplicationEvent.builder()
            .applicationId(app.getId())
            .jobId(app.getJob().getId())
            .jobTitle(app.getJob().getTitle())
            .candidateEmail(app.getCandidate().getEmail())
            .eventType(eventType)
            .newStatus(app.getStatus().name())
            .resumeScore(app.getResumeScore())
            .timestamp(LocalDateTime.now())
            .build();
    }

    private ApplicationResponse mapToResponse(Application app) {
        return ApplicationResponse.builder()
            .id(app.getId())
            .candidateName(app.getCandidate().getFullName())
            .candidateEmail(app.getCandidate().getEmail())
            .jobTitle(app.getJob().getTitle())
            .resumeScore(app.getResumeScore())
            .matchedSkills(app.getMatchedSkills())
            .status(app.getStatus())
            .recruiterNotes(app.getRecruiterNotes())
            .appliedAt(app.getCreatedAt())
            .reviewedAt(app.getReviewedAt())
            .build();
    }
}
