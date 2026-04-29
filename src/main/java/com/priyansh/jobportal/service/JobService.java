package com.priyansh.jobportal.service;

import com.priyansh.jobportal.dto.JobPortalDTOs.*;
import com.priyansh.jobportal.entity.Job;
import com.priyansh.jobportal.entity.User;
import com.priyansh.jobportal.exception.PortalException;
import com.priyansh.jobportal.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    private final JobRepository jobRepository;

    @Transactional
    public JobResponse createJob(CreateJobRequest request, User recruiter) {
        Job job = Job.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .company(request.getCompany())
            .location(request.getLocation())
            .requiredSkills(request.getRequiredSkills())
            .minExperienceYears(request.getMinExperienceYears())
            .salaryRange(request.getSalaryRange())
            .postedBy(recruiter)
            .build();
        job = jobRepository.save(job);
        log.info("Job posted: '{}' by {}", job.getTitle(), recruiter.getEmail());
        return mapToResponse(job);
    }

    public Page<JobResponse> searchJobs(String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return jobRepository.findByStatus(Job.JobStatus.ACTIVE, pageable).map(this::mapToResponse);
        }
        return jobRepository.searchJobs(keyword, pageable).map(this::mapToResponse);
    }

    public Page<JobResponse> getMyPostedJobs(String recruiterEmail, Pageable pageable) {
        return jobRepository.findByPostedByEmail(recruiterEmail, pageable).map(this::mapToResponse);
    }

    public Job getJobById(Long id) {
        return jobRepository.findById(id)
            .orElseThrow(() -> new PortalException("Job not found: " + id));
    }

    private JobResponse mapToResponse(Job job) {
        return JobResponse.builder()
            .id(job.getId())
            .title(job.getTitle())
            .description(job.getDescription())
            .company(job.getCompany())
            .location(job.getLocation())
            .requiredSkills(job.getRequiredSkills())
            .minExperienceYears(job.getMinExperienceYears())
            .salaryRange(job.getSalaryRange())
            .status(job.getStatus())
            .postedBy(job.getPostedBy().getEmail())
            .createdAt(job.getCreatedAt())
            .build();
    }
}
