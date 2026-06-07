package com.order.order.beans;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class CreateOrderResponse {
    private Long orderId;
    private String status;
    private BigDecimal totalAmount;
}
