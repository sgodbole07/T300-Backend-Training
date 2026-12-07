package org.example.consumer;

import org.example.config.KafkaConfig;

public class KitchenService {
    public static void main(String[] args) {
        OrderConsumerRunner.run("KITCHEN", KafkaConfig.KITCHEN_GROUP, order ->
                System.out.printf("[KITCHEN] Preparing order %s at %s: %s%n",
                        order.orderId(), order.restaurantId(), String.join(", ", order.items())));
    }
}
