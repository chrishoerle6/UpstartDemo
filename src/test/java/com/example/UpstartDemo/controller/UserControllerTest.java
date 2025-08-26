package com.example.UpstartDemo.controller;

import com.example.UpstartDemo.model.User;
import com.example.UpstartDemo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RedisTemplate<String, User> redisTemplate;

    @Mock
    private ValueOperations<String, User> valueOperations;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllUsers() {
        UUID id = UUID.randomUUID();
        List<User> users = List.of(new User(id, "User1", "user1@gmail.com", new Date()));
        when(userRepository.findAll()).thenReturn(users);

        List<User> result = userController.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("User1", result.get(0).getName());
    }

    @Test
    void testGetUserById_FromCache() {
        UUID id = UUID.randomUUID();
        User cachedUser = new User(id, "User2", "user2@gmail.com", new Date());

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:" + id)).thenReturn(cachedUser);

        ResponseEntity<User> response = userController.getUserById(id);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User2", response.getBody().getName());
        verify(userRepository, never()).findById(id);
    }

    @Test
    void testGetUserById_FromDB() {
        UUID id = UUID.randomUUID();
        User dbUser = new User(id, "User3", "user3@gmail.com", new Date());

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:" + id)).thenReturn(null);
        doNothing().when(valueOperations).set("user:" + id, dbUser);

        when(userRepository.findById(id)).thenReturn(Optional.of(dbUser));

        ResponseEntity<User> response = userController.getUserById(id);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("User3", response.getBody().getName());

        verify(valueOperations).set("user:" + id, dbUser);
    }

    @Test
    void testCreateUser() {
        UUID id = UUID.randomUUID();
        User newUser = new User(id, "User4", "user4@gmail.com", new Date());

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        doNothing().when(valueOperations).set("user:" + id, newUser);

        when(userRepository.save(newUser)).thenReturn(newUser);

        User result = userController.createUser(newUser);

        assertEquals("User4", result.getName());
        verify(valueOperations).set("user:" + id, newUser);
    }
}
