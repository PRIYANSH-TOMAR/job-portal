package com.priyansh.jobportal.controller;

import com.priyansh.jobportal.dto.JobPortalDTOs.*;
import com.priyansh.jobportal.entity.Application;
import com.priyansh.jobportal.entity.User;
import com.priyansh.jobportal.service.ApplicationService;
import com.priyansh.jobportal.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Jobs", description = "Job listing and search endpoints")
public class JobController {

    private final JobService jobService;

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Post a job (Recruiter only)")
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody CreateJobRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        // Cast to User entity — loaded from DB via UserDetailsService
        User recruiter = (User) userDetails;
        return ResponseEntity.ok(jobService.createJob(request, recruiter));
    }

    @GetMapping("/search")
    @Operation(summary = "Search jobs", description = "Search active jobs by keyword (title, skills, location). Leave blank for all jobs.")
    public ResponseEntity<Page<JobResponse>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(jobService.searchJobs(keyword,
            PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @GetMapping("/my-postings")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "My job postings (Recruiter)")
    public ResponseEntity<Page<JobResponse>> getMyPostings(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(jobService.getMyPostedJobs(user.getUsername(),
            PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }
}

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Applications", description = "Apply to jobs and manage applications")
class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/apply/{jobId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Apply to a job", description = "Submit resume — auto-scored against job requirements, auto-shortlisted if score >= 70")
    public ResponseEntity<ApplicationResponse> apply(
            @PathVariable Long jobId,
            @Valid @RequestBody ApplyRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        User candidate = (User) userDetails;
        return ResponseEntity.ok(applicationService.apply(
            userDetails.getUsername(), jobId, request, candidate));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "My applications with scores")
    public ResponseEntity<Page<ApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(applicationService.getMyApplications(
            user.getUsername(), PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Applicants for a job (ranked by score)", description = "Recruiter dashboard — candidates sorted by resume match score")
    public ResponseEntity<Page<ApplicationResponse>> getApplicants(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(applicationService.getApplicationsForJob(
            jobId, PageRequest.of(page, size)));
    }

    @PatchMapping("/{applicationId}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Update application status", description = "Shortlist, reject, or extend offer — triggers Kafka notification to candidate")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable Long applicationId,
            @RequestParam Application.ApplicationStatus status,
            @RequestParam(required = false) String notes,
            @AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(applicationService.updateStatus(
            applicationId, status, notes, user.getUsername()));
    }
}
