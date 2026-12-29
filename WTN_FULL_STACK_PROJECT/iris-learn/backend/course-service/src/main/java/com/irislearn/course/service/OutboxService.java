package com.irislearn.course.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.irislearn.course.entity.OutboxEvent;
import com.irislearn.course.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class OutboxService {
    private static final Logger log = LoggerFactory.getLogger(OutboxService.class);
    private final OutboxEventRepository repo;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public OutboxService(OutboxEventRepository repo, KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.repo = repo; this.kafka = kafka; this.mapper = mapper;
    }

    public void enqueue(String topic, String eventType, String key, Map<String, Object> data) {
        try {
            String eventId = UUID.randomUUID().toString();
            String json = mapper.writeValueAsString(Map.of(
                    "eventId", eventId, "eventType", eventType,
                    "timestamp", Instant.now().toString(), "data", data));
            OutboxEvent ev = new OutboxEvent();
            ev.setEventId(eventId); ev.setTopic(topic); ev.setEventType(eventType);
            ev.setAggregateKey(key); ev.setPayloadJson(json);
            repo.save(ev);
        } catch (Exception e) {
            throw new IllegalStateException("Outbox serialize error", e);
        }
    }

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void relay() {
        for (OutboxEvent ev : repo.findTop50ByPublishedFalseOrderByCreatedAtAsc()) {
            if (ev.getRetryCount() >= 10) continue;
            try {
                kafka.send(ev.getTopic(), ev.getAggregateKey(), ev.getPayloadJson()).get();
                ev.setPublished(true); ev.setPublishedAt(Instant.now()); repo.save(ev);
            } catch (Exception ex) {
                ev.setRetryCount(ev.getRetryCount() + 1); repo.save(ev);
                log.warn("Course outbox retry {}: {}", ev.getRetryCount(), ex.getMessage());
            }
        }
    }
}
