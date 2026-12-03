package com.example.pubsub.event;

import java.time.Instant;

public record UserRegisteredEvent(
        String eventId,
        String name,
        String email,
        Instant timestamp)
{}
