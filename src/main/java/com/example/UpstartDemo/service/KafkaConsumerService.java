package com.example.UpstartDemo.service;

import com.example.UpstartDemo.model.User;
import com.example.UpstartDemo.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final UserRepository userRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${app.kafka.output-topic}")
    private String outputTopic;

    @KafkaListener(topics = "${app.kafka.input-topic}", groupId = "user-group")
    public void consume(String message) {
        try {
            User user = objectMapper.readValue(message, User.class);

            userRepository.save(user);

            String key = user.getId().toString();
            String json = objectMapper.writeValueAsString(user);
            kafkaTemplate.send(outputTopic, key, json);

        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }
}