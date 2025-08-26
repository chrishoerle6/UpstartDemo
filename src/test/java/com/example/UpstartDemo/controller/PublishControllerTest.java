package com.example.UpstartDemo.controller;

import com.example.UpstartDemo.model.User;
import com.example.UpstartDemo.service.KafkaProducerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PublishControllerTest {

    @Mock
    private KafkaProducerService producer;

    @InjectMocks
    private PublishController publishController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testPublish() {
        UUID id = UUID.randomUUID();
        User user = new User(id, "User1", "user1@gmail.com", new Date());

        ResponseEntity<?> response = publishController.publish(user);

        verify(producer, times(1)).send(id.toString(), user);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(user, response.getBody());
    }
}
