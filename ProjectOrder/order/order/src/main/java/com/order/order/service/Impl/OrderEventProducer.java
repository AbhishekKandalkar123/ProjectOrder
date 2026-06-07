package com.order.order.service.Impl;

import com.common.events.OrderEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderEventProducer {
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private static final String TOPIC = "order-events";

    public void sendOrderCreatedEvent(Long orderId, Long itemId, Integer qty) {

        OrderEvent event = new OrderEvent(
                "ORDER_CREATED",
                orderId,
                itemId,
                qty
        );
        System.out.println("Sending event: orderId=" + orderId +
                ", itemId=" + itemId +
                ", qty=" + qty);
        kafkaTemplate.send(TOPIC, event);
    }
}
