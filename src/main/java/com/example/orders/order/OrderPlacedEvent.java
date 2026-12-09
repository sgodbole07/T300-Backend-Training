package com.example.orders.order;

import java.time.Instant;

public record OrderPlacedEvent(
        String event,
        String orderId,
        String category,
        int quantity,
        Instant placedAt
) {}
