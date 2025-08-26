package com.example.UpstartDemo.service;

import com.example.UpstartDemo.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Date;
import java.util.UUID;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

class KafkaProducerServiceTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private KafkaProducerService producerService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        objectMapper = new ObjectMapper();

        Field field = KafkaProducerService.class.getDeclaredField("inputTopic");
        field.setAccessible(true);
        field.set(producerService, "input-topic");
    }

    @Test
    void testSend() throws Exception {
        UUID id = UUID.randomUUID();
        User user = new User(id, "User1", "user1@gmail.com", new Date());

        producerService.send(id.toString(), user);

        String json = objectMapper.writeValueAsString(user);
        verify(kafkaTemplate, times(1)).send("input-topic", id.toString(), json);
    }
}
