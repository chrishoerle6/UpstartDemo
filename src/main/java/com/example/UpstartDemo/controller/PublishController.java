package com.example.UpstartDemo.controller;

import com.example.UpstartDemo.model.User;
import com.example.UpstartDemo.service.KafkaProducerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/kafka")
@RequiredArgsConstructor
public class PublishController {

    private final KafkaProducerService producer;

    @PostMapping("/publish")
    public ResponseEntity<?> publish(@RequestBody User user) {
        producer.send(user.getId().toString(), user);
        return ResponseEntity.ok(user);
    }
}
