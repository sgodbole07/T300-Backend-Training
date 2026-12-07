package org.example.consumer;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.errors.WakeupException;
import org.example.config.KafkaConfig;
import org.example.model.OrderEvent;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

public final class OrderConsumerRunner {

    private OrderConsumerRunner() {}

    public static void run(String serviceName, String groupId, Consumer<OrderEvent> handler) {
        try (KafkaConsumer<String, String> consumer =
                     new KafkaConsumer<>(KafkaConfig.consumerProps(groupId))) {


            Thread mainThread = Thread.currentThread();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                consumer.wakeup();
                try {
                    mainThread.join();
                } catch (InterruptedException ignored) {
                }
            }));

            consumer.subscribe(List.of(KafkaConfig.TOPIC));
            System.out.printf("[%s] started | group=%s | waiting for orders...%n",
                    serviceName, groupId);

            try {
                while (true) {
                    ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));

                    for (ConsumerRecord<String, String> record : records) {
                        System.out.printf("[%s] received | key=%s | partition=%d | offset=%d%n",
                                serviceName, record.key(), record.partition(), record.offset());
                        try {
                            handler.accept(OrderEvent.fromJson(record.value()));
                        } catch (RuntimeException e) {
                            System.err.printf("[%s] skipped bad message at offset %d: %s%n",
                                    serviceName, record.offset(), e.getMessage());
                        }
                    }

                    if (!records.isEmpty()) {
                        consumer.commitSync();
                    }
                }
            } catch (WakeupException e) {
            } finally {
                System.out.printf("[%s] stopped%n", serviceName);
            }
        }
    }
}
