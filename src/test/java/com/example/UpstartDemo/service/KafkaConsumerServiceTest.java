package com.example.UpstartDemo.service;

import com.example.UpstartDemo.model.User;
import com.example.UpstartDemo.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.UUID;

import static org.mockito.Mockito.*;

class KafkaConsumerServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private KafkaConsumerService consumerService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.openMocks(this);
        objectMapper = new ObjectMapper();

        Field field = KafkaConsumerService.class.getDeclaredField("outputTopic");
        field.setAccessible(true);
        field.set(consumerService, "output-topic");
    }

    @Test
    void testConsume() throws JsonProcessingException {
        UUID id = UUID.randomUUID();
        User user = new User(id, "User1", "user1@gmail.com", new Date());

        String message = objectMapper.writeValueAsString(user);

        consumerService.consume(message);

        verify(userRepository, times(1)).save(user);
        verify(kafkaTemplate, times(1)).send("output-topic", id.toString(), message);
    }

    @Test
    void testConsume_InvalidJson() {
        String invalidMessage = "{ invalid json }";

        consumerService.consume(invalidMessage);

        verifyNoInteractions(userRepository);
        verifyNoInteractions(kafkaTemplate);
    }
}
