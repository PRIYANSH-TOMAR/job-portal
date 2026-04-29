package com.priyansh.jobportal.kafka;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ApplicationEvent {
    private Long applicationId;
    private Long jobId;
    private String jobTitle;
    private String candidateEmail;
    private String recruiterEmail;
    private String eventType;       // APPLICATION_SUBMITTED, STATUS_UPDATED, SHORTLISTED, OFFER_EXTENDED
    private String newStatus;
    private Integer resumeScore;
    private LocalDateTime timestamp;
}
