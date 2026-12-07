package org.example.consumer;

import org.example.config.KafkaConfig;

public class InventoryService {
    public static void main(String[] args) {
        OrderConsumerRunner.run("INVENTORY", KafkaConfig.INVENTORY_GROUP, order ->
                System.out.printf("[INVENTORY] Deducting stock at %s for order %s: %d item(s)%n",
                        order.restaurantId(), order.orderId(), order.items().size()));
    }
}
