package com.example.orders.order;

public record OrderResponse(boolean success, String message, String orderId) {}
