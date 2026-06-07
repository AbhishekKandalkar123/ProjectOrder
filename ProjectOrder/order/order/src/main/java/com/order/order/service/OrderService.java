package com.order.order.service;

import com.order.order.beans.CreateOrderRequest;
import com.order.order.beans.CreateOrderResponse;
import com.order.order.beans.OrderResponse;

public interface OrderService {
    CreateOrderResponse createOrder(CreateOrderRequest request);
    OrderResponse getOrder(Long id);
    void updateStatus(Long id, String status);


}
