package com.priyansh.jobportal.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationEventProducer {

    private final KafkaTemplate<String, ApplicationEvent> kafkaTemplate;

    @Value("${kafka.topics.application-events}")
    private String applicationTopic;

    @Value("${kafka.topics.notification-events}")
    private String notificationTopic;

    public void publishApplicationEvent(ApplicationEvent event) {
        kafkaTemplate.send(applicationTopic, String.valueOf(event.getApplicationId()), event)
            .whenComplete((result, ex) -> {
                if (ex != null)
                    log.error("[KAFKA] Failed to publish [{}]: {}", event.getEventType(), ex.getMessage());
                else
                    log.info("[KAFKA] Published [{}] for application #{} | Score: {}",
                        event.getEventType(), event.getApplicationId(), event.getResumeScore());
            });
    }

    public void publishNotification(ApplicationEvent event) {
        kafkaTemplate.send(notificationTopic, event.getCandidateEmail(), event);
    }
}

@Service
@Slf4j
class ApplicationNotificationConsumer {

    @KafkaListener(topics = "${kafka.topics.notification-events}", groupId = "notification-group")
    public void handleNotification(ConsumerRecord<String, ApplicationEvent> record) {
        ApplicationEvent event = record.value();
        switch (event.getEventType()) {
            case "APPLICATION_SUBMITTED" ->
                log.info("[NOTIFY → {}] Application submitted for '{}' | Score: {}/100",
                    event.getCandidateEmail(), event.getJobTitle(), event.getResumeScore());
            case "SHORTLISTED" ->
                log.info("[NOTIFY → {}] 🎉 You've been SHORTLISTED for '{}'!",
                    event.getCandidateEmail(), event.getJobTitle());
            case "OFFER_EXTENDED" ->
                log.info("[NOTIFY → {}] 🎊 Offer extended for '{}'! Check your email.",
                    event.getCandidateEmail(), event.getJobTitle());
            case "STATUS_UPDATED" ->
                log.info("[NOTIFY → {}] Application status updated to: {}",
                    event.getCandidateEmail(), event.getNewStatus());
            default -> log.info("[NOTIFY] Event: {}", event.getEventType());
        }
    }
}
