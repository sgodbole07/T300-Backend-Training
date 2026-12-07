package org.example.producer;


import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.example.config.KafkaConfig;
import org.example.model.OrderEvent;

import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class OrderProducer {

    private static final Set<String> VALID_RESTAURANTS =
            Set.of("RESTAURANT-101", "RESTAURANT-102");

    public static void main(String[] args) {
        Map<String, String> opts = parseArgs(args);

        String restaurantId = opts.get("restaurant");
        String customer = opts.get("customer");
        String itemsRaw = opts.get("items");
        String status = opts.getOrDefault("status", "CREATED");

        if (restaurantId == null || customer == null || itemsRaw == null) {
            printUsage();
            System.exit(1);
        }
        if (!VALID_RESTAURANTS.contains(restaurantId)) {
            System.err.println("Unknown restaurant: " + restaurantId
                    + " (use RESTAURANT-101 or RESTAURANT-102)");
            System.exit(1);
        }

        List<String> items = Arrays.stream(itemsRaw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        OrderEvent order = new OrderEvent(
                "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                restaurantId,
                customer,
                items,
                Instant.now().toString(),
                status
        );

        try (KafkaProducer<String, String> producer =
                     new KafkaProducer<>(KafkaConfig.producerProps())) {

            ProducerRecord<String, String> record =
                    new ProducerRecord<>(KafkaConfig.TOPIC, restaurantId, order.toJson());

            RecordMetadata meta = producer.send(record).get();

            System.out.printf("Sent %s | key=%s | partition=%d | offset=%d%n",
                    order.orderId(), restaurantId, meta.partition(), meta.offset());
            System.out.println("Payload: " + order.toJson());
        } catch (Exception e) {
            System.err.println("Failed to send order: " + e.getMessage());
            System.exit(2);
        }
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].startsWith("--")) {
                map.put(args[i].substring(2), args[i + 1]);
                i++;
            }
        }
        return map;
    }

    private static void printUsage() {
        System.err.println("""
                Usage:
                  --restaurant RESTAURANT-101|RESTAURANT-102
                  --customer   "Customer Name"
                  --items      "Burger,Fries,Coke"
                  [--status    CREATED]
                """);
    }
}
