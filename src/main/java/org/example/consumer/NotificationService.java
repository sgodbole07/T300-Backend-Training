package org.example.consumer;

import org.example.config.KafkaConfig;

public class NotificationService {
    public static void main(String[] args) {
        OrderConsumerRunner.run("NOTIFY", KafkaConfig.NOTIFICATION_GROUP, order ->
                System.out.printf("[NOTIFY] Hi %s, we got your order %s. Status: %s%n",
                        order.customerName(), order.orderId(), order.orderStatus()));
    }
}
