package com.order.order.beans;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItemRequest {
    private Long itemId;
    private int quantity;
}
