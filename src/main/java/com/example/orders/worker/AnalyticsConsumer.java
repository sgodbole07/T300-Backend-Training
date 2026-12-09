package com.example.orders.worker;

import static com.example.orders.config.RabbitNames.ANALYTICS_QUEUE;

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
public class AnalyticsConsumer {
    private static final Logger log = LoggerFactory.getLogger(AnalyticsConsumer.class);

    private final ObjectMapper objectMapper;
    private final Set<String> processedOrderIds = ConcurrentHashMap.newKeySet();

    public AnalyticsConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = ANALYTICS_QUEUE, ackMode = "MANUAL")
    public void onElectronicsOrder(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();

        OrderPlacedEvent order;
        try {
            order = objectMapper.readValue(message.getBody(), OrderPlacedEvent.class);
        } catch (JacksonException e) {
            log.error("[analytics] malformed message, routing to DLX");
            channel.basicNack(deliveryTag, false, false);
            return;
        }

        String orderId = message.getMessageProperties().getMessageId();
        if (orderId == null) {
            orderId = order.orderId();
        }

        if (processedOrderIds.contains(orderId)) {
            log.info("[analytics] duplicate order {} ignored", orderId);
            channel.basicAck(deliveryTag, false);
            return;
        }

        try {
            System.out.println("Analytics Service: Recording high-value electronics sale for order " + orderId);
            processedOrderIds.add(orderId);
            channel.basicAck(deliveryTag, false);
        } catch (RuntimeException e) {
            log.error("[analytics] failed to record order {}", orderId, e);
            channel.basicNack(deliveryTag, false, false);
        }
    }
}
