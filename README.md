# Restaurant Order Events with Kafka

A small project to learn Kafka. A CLI producer sends restaurant orders to one Kafka topic, and three services (Kitchen, Inventory, Notification) read the same orders independently.

Built with Java, Maven, Docker and Apache Kafka.

## How it works

- Two outlets: `RESTAURANT-101` and `RESTAURANT-102`
- Topic: `restaurant.orders.created` (3 partitions)
- The message key is `restaurant_id`, so orders from one outlet always go to the same partition
- Each service has its own consumer group, so each one gets every order

```
Producer -> restaurant.orders.created -> Kitchen service       (kitchen-service-group)
                                      -> Inventory service     (inventory-service-group)
                                      -> Notification service  (notification-service-group)
```

## What you need

- Docker Desktop
- JDK 17 or higher
- IntelliJ IDEA

## Project files

```
docker-compose.yml        Kafka setup
send-orders.sh            sends sample orders
run-service.sh            runs one consumer service
src/main/java/org/example/
    model/OrderEvent.java
    config/KafkaConfig.java
    producer/OrderProducer.java
    consumer/OrderConsumerRunner.java
    consumer/KitchenService.java
    consumer/InventoryService.java
    consumer/NotificationService.java
```

## Order event fields

`order_id`, `restaurant_id`, `customer_name`, `items`, `order_time`, `order_status`

## How to run

### 1. Start Kafka

```bash
docker compose up -d
docker ps
```

The `kafka` container should show as Up.

### 2. Create the topic

```bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic restaurant.orders.created --partitions 3 --replication-factor 1
```

Check it:

```bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic restaurant.orders.created
```

You should see `PartitionCount: 3`.

### 3. Build the project

Open the project in IntelliJ, wait for Maven to load, then do Build > Rebuild Project.

Make the scripts runnable (only once):

```bash
chmod +x send-orders.sh run-service.sh
```

### 4. Start the three consumers

Open three terminals in the project folder and run one command in each:

```bash
./run-service.sh KitchenService
./run-service.sh InventoryService
./run-service.sh NotificationService
```

### 5. Send orders

Send a batch of sample orders for both outlets:

```bash
./send-orders.sh
```

To send one order, run `OrderProducer` in IntelliJ with these program arguments:

```
--restaurant RESTAURANT-101 --customer "Asha" --items "Burger,Fries,Coke"
```

| Argument | Required | Meaning |
|---|---|---|
| `--restaurant` | yes | RESTAURANT-101 or RESTAURANT-102 |
| `--customer` | yes | customer name |
| `--items` | yes | items separated by commas |
| `--status` | no | order status, default is CREATED |

The producer prints the partition and offset for each order. All three services should print the same orders.

### 6. Check that same restaurant = same partition

```bash
docker exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic restaurant.orders.created --from-beginning --property print.key=true --property print.partition=true --timeout-ms 5000
```

All RESTAURANT-101 messages show one partition, and all RESTAURANT-102 messages show another (or the same one, because there are only 2 keys for 3 partitions).

To see how far each group has read:

```bash
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --all-groups
```

`LAG 0` means the group has read everything.

## Failure recovery demo

1. Stop the Kitchen service with Ctrl+C.
2. Send more orders with `./send-orders.sh`.
3. Inventory and Notification keep working. Kitchen is down.
4. Check Kitchen's lag (it will be more than 0):
   ```bash
   docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group kitchen-service-group
   ```
5. Start Kitchen again with `./run-service.sh KitchenService`.
6. It only prints the orders it missed, because it continues from its last committed offset.

## Replay demo

Replay means reading old events again. The service must be stopped first, so press Ctrl+C on Kitchen.

Preview the reset:

```bash
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group kitchen-service-group --topic restaurant.orders.created --reset-offsets --to-earliest --dry-run
```

Do the reset:

```bash
docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group kitchen-service-group --topic restaurant.orders.created --reset-offsets --to-earliest --execute
```

Start Kitchen again:

```bash
./run-service.sh KitchenService
```

It reads all the orders from the beginning. The other two services are not affected.

## Stop everything

Press Ctrl+C in each service terminal, then:

```bash
docker compose down
```

## Screenshots

The `screenshots` folder has images of each step.
