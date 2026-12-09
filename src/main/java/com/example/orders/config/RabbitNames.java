package com.example.orders.config;

public final class RabbitNames {
    private RabbitNames() {}

    public static final String ORDERS_EXCHANGE = "orders_exchange";
    public static final String DLX_EXCHANGE = "orders_dlx";

    public static final String INVENTORY_QUEUE = "inventory_queue";
    public static final String ANALYTICS_QUEUE = "analytics_queue";
    public static final String DLQ_QUEUE = "orders_dlq";

    public static final String INVENTORY_BINDING_KEY = "order.created.*";
    public static final String ANALYTICS_BINDING_KEY = "order.created.electronics";
    public static final String DEAD_LETTER_ROUTING_KEY = "order.invalid";

    public static final String ORDER_CREATED_PREFIX = "order.created.";
}
