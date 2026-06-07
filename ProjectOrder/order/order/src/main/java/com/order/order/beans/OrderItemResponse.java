package com.order.order.beans;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class OrderItemResponse {
    private Long itemId;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
}
