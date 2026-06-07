package com.inventory.service.service.Impl;

import com.common.events.OrderEvent;
import com.inventory.service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryConsumer {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-events", groupId = "inventory-group")
    public void consume(OrderEvent event){
        log.info("Received event: {}", event);

        // Simulate failure (for testing DLQ)
        if (event.getQuantity() < 2) {
            throw new RuntimeException("Invalid quantity!");
        }

        switch (event.getEventType()) {
            case "ORDER_CREATED":
                inventoryService.reserveStock(event.getItemId(), event.getQuantity());
                break;

            case "ORDER_CANCELLED":
                inventoryService.releaseStock(event.getItemId(), event.getQuantity());
                break;

            case "PAYMENT_SUCCESS":
                inventoryService.confirmStock(event.getItemId(), event.getQuantity());
                break;
        }
    }

    @KafkaListener(topics = "order-events.DLQ", groupId = "dlq-group")
    public void consumeDLQ(ConsumerRecord<String, Object> record) {
        Object value = record.value();
        log.error("🔥 DLQ EVENT RECEIVED: {}", value);
        // Read error header
        Header errorHeader = record.headers().lastHeader("error-message");
        if (errorHeader != null) {
            String errorMsg = new String(errorHeader.value());
            log.error("❌ Original Error: {}", errorMsg);
        }

        log.warn("Dropping invalid event: {}", value);
    }
}
