package com.example.UpstartDemo.service;

import com.example.UpstartDemo.model.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.kafka.input-topic}")
    private String inputTopic;

    public void send(String key, User user) {
        try {
            String json = objectMapper.writeValueAsString(user);
            kafkaTemplate.send(inputTopic, key, json);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }
}
