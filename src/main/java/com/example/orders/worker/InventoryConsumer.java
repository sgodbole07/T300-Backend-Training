package com.example.orders.worker;

import static com.example.orders.config.RabbitNames.INVENTORY_QUEUE;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.example.orders.order.OrderPlacedEvent;
import com.rabbitmq.client.Channel;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class InventoryConsumer {
    private static final Logger log = LoggerFactory.getLogger(InventoryConsumer.class);

    private final ObjectMapper objectMapper;
    private final Set<String> processedOrderIds = ConcurrentHashMap.newKeySet();

    public InventoryConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = INVENTORY_QUEUE, ackMode = "MANUAL")
    public void onOrderPlaced(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        OrderPlacedEvent order;
        try {
            order = objectMapper.readValue(message.getBody(), OrderPlacedEvent.class);
        } catch (JacksonException e) {
            log.error("[inventory] malformed message, routing to DLX");
            channel.basicNack(deliveryTag, false, false);
            return;
        }

        String orderId = message.getMessageProperties().getMessageId();
        if (orderId == null) {
            orderId = order.orderId();
        }

        if (processedOrderIds.contains(orderId)) {
            log.info("[inventory] duplicate order {} ignored", orderId);
            channel.basicAck(deliveryTag, false);
            return;
        }

        if (order.quantity() <= 0) {
            log.warn("[inventory] invalid quantity {} for order {}, rejecting without requeue",
                    order.quantity(), orderId);
            channel.basicNack(deliveryTag, false, false);
            return;
        }

        try {
            log.info("[inventory] reserved {} x {} for order {} (routing key: {})",
                    order.quantity(), order.category(), orderId, message.getMessageProperties().getReceivedRoutingKey());
            processedOrderIds.add(orderId);
            channel.basicAck(deliveryTag, false);
        } catch (RuntimeException e) {
            log.error("[inventory] failed to process order {}, routing to DLX", orderId, e);
            channel.basicNack(deliveryTag, false, false);
        }
    }
}
