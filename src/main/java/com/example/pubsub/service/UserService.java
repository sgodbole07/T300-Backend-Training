package com.example.pubsub.service;

import com.example.pubsub.event.UserRegisteredEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class UserService {

    private final ApplicationEventPublisher publisher;

    public UserService(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public UserRegisteredEvent register(String name, String email) {
        var event = new UserRegisteredEvent(UUID.randomUUID().toString(), name, email, Instant.now());
        publisher.publishEvent(event);
        return event;
    }
}