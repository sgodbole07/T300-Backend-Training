package com.example.orders.order;

import static com.example.orders.config.RabbitNames.ORDERS_EXCHANGE;
import static com.example.orders.config.RabbitNames.ORDER_CREATED_PREFIX;

import java.time.Instant;
import java.util.UUID;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import tools.jackson.databind.ObjectMapper;

@Service
public class OrderPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public OrderPublisher(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public String publish(String category, int quantity) {
        String orderId = UUID.randomUUID().toString();
        OrderPlacedEvent event = new OrderPlacedEvent("order_placed", orderId, category, quantity, Instant.now());

        MessageProperties props = new MessageProperties();
        props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        props.setMessageId(orderId);
        props.setType("order_placed");
        props.setDeliveryMode(MessageDeliveryMode.PERSISTENT);

        Message message = new Message(objectMapper.writeValueAsBytes(event), props);
        rabbitTemplate.send(ORDERS_EXCHANGE, ORDER_CREATED_PREFIX + category, message);
        return orderId;
    }
}
