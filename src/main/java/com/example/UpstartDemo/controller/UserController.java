package com.example.UpstartDemo.controller;

import com.example.UpstartDemo.model.User;
import com.example.UpstartDemo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RedisTemplate<String, User> redisTemplate;

    private static final String USER_CACHE_KEY = "user:";

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable UUID id) {
        User cachedUser = redisTemplate.opsForValue().get(USER_CACHE_KEY + id);
        if (cachedUser != null) {
            return ResponseEntity.ok(cachedUser);
        }

        return userRepository.findById(id)
                .map(user -> {
                    redisTemplate.opsForValue().set(USER_CACHE_KEY + id, user);
                    return ResponseEntity.ok(user);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public User createUser(@RequestBody User user) {
        User savedUser = userRepository.save(user);
        redisTemplate.opsForValue().set(USER_CACHE_KEY + savedUser.getId(), savedUser);
        return savedUser;
    }
}
