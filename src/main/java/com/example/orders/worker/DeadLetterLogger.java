package com.example.orders.worker;

import static com.example.orders.config.RabbitNames.DLQ_QUEUE;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.rabbitmq.client.Channel;

@Component
public class DeadLetterLogger {
    @RabbitListener(queues = DLQ_QUEUE, ackMode = "MANUAL")
    public void onDeadLetter(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        String orderId = message.getMessageProperties().getMessageId();

        String reason = "unknown";
        Object xDeath = message.getMessageProperties().getHeaders().get("x-death");
        if (xDeath instanceof List<?> entries && !entries.isEmpty() && entries.get(0) instanceof Map<?, ?> first) {
            Object r = first.get("reason");
            if (r != null) {
                reason = r.toString();
            }
        }

        System.out.println("Error Logger: Invalid order " + orderId + " routed to DLX (reason: " + reason + ")");
        channel.basicAck(deliveryTag, false);
    }
}
