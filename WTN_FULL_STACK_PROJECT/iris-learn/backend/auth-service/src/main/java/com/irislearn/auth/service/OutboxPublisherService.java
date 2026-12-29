package com.irislearn.auth.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.irislearn.auth.entity.OutboxEvent;
import com.irislearn.auth.repository.OutboxEventRepository;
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
public class OutboxPublisherService {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisherService.class);

    private final OutboxEventRepository outboxRepo;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxPublisherService(OutboxEventRepository outboxRepo,
                                  KafkaTemplate<String, String> kafkaTemplate,
                                  ObjectMapper objectMapper) {
        this.outboxRepo = outboxRepo;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void enqueue(String topic, String eventType, String aggregateKey, Map<String, Object> data) {
        try {
            String eventId = UUID.randomUUID().toString();
            Map<String, Object> envelope = Map.of(
                    "eventId", eventId,
                    "eventType", eventType,
                    "timestamp", Instant.now().toString(),
                    "data", data
            );
            OutboxEvent event = new OutboxEvent();
            event.setEventId(eventId);
            event.setTopic(topic);
            event.setEventType(eventType);
            event.setAggregateKey(aggregateKey);
            event.setPayloadJson(objectMapper.writeValueAsString(envelope));
            outboxRepo.save(event);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize outbox event " + eventType, e);
        }
    }

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void relayPendingEvents() {
        var pending = outboxRepo.findTop50ByPublishedFalseOrderByCreatedAtAsc();
        for (OutboxEvent event : pending) {
            if (event.getRetryCount() >= 10) {
                continue;
            }
            try {
                kafkaTemplate.send(event.getTopic(), event.getAggregateKey(), event.getPayloadJson()).get();
                event.setPublished(true);
                event.setPublishedAt(Instant.now());
                outboxRepo.save(event);
            } catch (Exception ex) {
                event.setRetryCount(event.getRetryCount() + 1);
                outboxRepo.save(event);
                log.warn("Kafka relay retry {} for event {}: {}", event.getRetryCount(), event.getEventId(), ex.getMessage());
            }
        }
    }
}
