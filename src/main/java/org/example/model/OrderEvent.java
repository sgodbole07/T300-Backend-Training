package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public record OrderEvent(
        @JsonProperty("order_id") String orderId,
        @JsonProperty("restaurant_id") String restaurantId,
        @JsonProperty("customer_name") String customerName,
        @JsonProperty("items") List<String> items,
        @JsonProperty("order_time") String orderTime,
        @JsonProperty("order_status") String orderStatus
) {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public String toJson() {
        try {
            return MAPPER.writeValueAsString(this);
        } catch (Exception e) {
            throw new RuntimeException("Could not serialize order", e);
        }
    }

    public static OrderEvent fromJson(String json) {
        try {
            return MAPPER.readValue(json, OrderEvent.class);
        } catch (Exception e) {
            throw new RuntimeException("Could not parse order: " + json, e);
        }
    }
}
