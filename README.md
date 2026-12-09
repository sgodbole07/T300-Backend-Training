# E-Commerce Order Processing with RabbitMQ (Spring Boot)

Backend : an order REST API that publishes events to a RabbitMQ topic exchange, plus three
consumers (Inventory, Analytics, DLX logger). Stack: Java 21, Spring Boot 4.2, Spring AMQP, Maven.

Requirements covered:
- **Topic exchange** with wildcard (`order.created.*`) and exact (`order.created.electronics`) bindings.
- **Manual acknowledgments**: `ackMode = "MANUAL"` on every listener; ack only after processing.
- **Fair dispatch**: `spring.rabbitmq.listener.simple.prefetch=1`.
- **Idempotency**: each consumer keeps a set of processed `order_id`s and skips duplicates.
- **Dead Letter Exchange**: `inventory_queue` declares `x-dead-letter-exchange`; rejected messages are routed to `orders_dlq`.

Configuration lives in `src/main/resources/application.properties`;

## Run it

Requires Java 21+, Maven 3.9+, and Docker.

```bash
docker compose up -d                      # RabbitMQ on 5672, management UI on http://localhost:15672 (guest/guest)
mvn spring-boot:run                       # API + all three consumers on http://localhost:8080
```

## Test with Postman

Import `postman_collection.json`, then run in order:
1. Valid electronics order: shows in Inventory AND Analytics.
2. Valid clothing order: Inventory only.
3. Negative quantity: Inventory rejects it, DLX Logger logs it.
4. Invalid category: 400 from the API, nothing published.

cURL equivalent:

```bash
curl -X POST http://localhost:8080/api/orders -H "Content-Type: application/json" \
  -d '{"category":"electronics","quantity":2}'
```

Expected console output:
- `[inventory] reserved 2 x electronics for order <id> (routing key: order.created.electronics)`
- `Analytics Service: Recording high-value electronics sale for order <id>`
- For quantity -3: `[inventory] invalid quantity -3 ... rejecting without requeue`, then `Error Logger: Invalid order <id> routed to DLX (reason: rejected)`

The management UI (http://localhost:15672) shows `orders_exchange`, `inventory_queue`, `analytics_queue`, and `orders_dlq`.
