package com.irislearn.user.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.irislearn.user.entity.ProcessedEvent;
import com.irislearn.user.entity.UserProfile;
import com.irislearn.user.repository.ProcessedEventRepository;
import com.irislearn.user.repository.UserProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class UserEventsConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserEventsConsumer.class);

    private final UserProfileRepository profileRepo;
    private final ProcessedEventRepository processedRepo;
    private final ObjectMapper objectMapper;

    public UserEventsConsumer(UserProfileRepository profileRepo,
                              ProcessedEventRepository processedRepo,
                              ObjectMapper objectMapper) {
        this.profileRepo = profileRepo;
        this.processedRepo = processedRepo;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${iris.kafka.topics.user-events:iris.user.events}", groupId = "user-service-group")
    @Transactional
    public void onUserEvent(String message) {
        try {
            JsonNode root = objectMapper.readTree(message);
            String eventId = root.path("eventId").asText();
            String eventType = root.path("eventType").asText();
            if (eventId.isBlank() || processedRepo.existsById(eventId)) {
                return;
            }
            if ("USER_REGISTERED".equals(eventType) || "INSTRUCTOR_REGISTERED".equals(eventType)) {
                JsonNode data = root.path("data");
                Long userId = data.path("userId").asLong();
                if (profileRepo.findByUserId(userId).isEmpty()) {
                    UserProfile p = new UserProfile();
                    p.setUserId(userId);
                    p.setEmail(data.path("email").asText());
                    p.setFullName(data.path("fullName").asText());
                    p.setRole(data.path("role").asText("ROLE_STUDENT"));
                    p.setHeadline(data.path("headline").asText(null));
                    p.setOrganization(data.path("organization").asText(null));
                    profileRepo.save(p);
                }
            }
            processedRepo.save(new ProcessedEvent(eventId, eventType));
        } catch (Exception ex) {
            log.error("Failed processing user event: {}", ex.getMessage());
        }
    }
}
