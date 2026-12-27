package org.example.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.event.UserEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final String TOPIC = "user-events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaProducerService(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendEvent(UserEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(TOPIC, event.getEmail(), message);

            System.out.println("Kafka event sent: " + message);

        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize user event", e);
        }
    }
}