package com.order.order.beans;

import com.order.order.beans.entity.OrderItem;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class OrderResponse {
    private Long id;
    private Long userId;
    private List<OrderItemResponse> items;
}
