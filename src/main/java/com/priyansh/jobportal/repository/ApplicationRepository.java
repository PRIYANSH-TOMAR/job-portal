package com.priyansh.jobportal.repository;

import com.priyansh.jobportal.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByCandidateEmailAndJobId(String email, Long jobId);

    Page<Application> findByCandidateEmail(String email, Pageable pageable);

    // Recruiter dashboard — applications for a job, sorted by score DESC
    @Query("SELECT a FROM Application a WHERE a.job.id = :jobId ORDER BY a.resumeScore DESC")
    Page<Application> findByJobIdOrderByScoreDesc(Long jobId, Pageable pageable);

    // Shortlisted candidates for a job
    Page<Application> findByJobIdAndStatus(Long jobId, Application.ApplicationStatus status, Pageable pageable);

    Optional<Application> findByCandidateEmailAndJobId(String email, Long jobId);
}
