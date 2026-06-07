package com.order.order.service.Impl;

import com.order.order.beans.*;
import com.order.order.beans.entity.Item;
import com.order.order.beans.entity.Order;
import com.order.order.beans.entity.OrderItem;
import com.order.order.beans.entity.User;
import com.order.order.enums.OrderStatus;
import com.order.order.repositories.ItemRepository;
import com.order.order.repositories.OrderRepository;
import com.order.order.repositories.UserRepository;
import com.order.order.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final OrderEventProducer orderEventProducer;

    @Override
    @Transactional
    public CreateOrderResponse createOrder(CreateOrderRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(()->new RuntimeException("User not Found"));

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CREATED);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for(OrderItemRequest itemRequest : request.getItems()){
            Item item = itemRepository.findById(itemRequest.getItemId())
                    .orElseThrow(()->new RuntimeException("Item not Found"));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setItem(item);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(item.getPrice());
            orderItem.setPriceAtPurchase(BigDecimal.valueOf(item.getPrice()));

            orderItems.add(orderItem);

            totalAmount = totalAmount.add(
                    BigDecimal.valueOf(item.getPrice())
                            .multiply(BigDecimal.valueOf(itemRequest.getQuantity()))
            );
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);

        orderRepository.save(order); //cascade saves orderItems

        for(OrderItem orderItem : orderItems){
            orderEventProducer.sendOrderCreatedEvent(
                    order.getId(),
                    orderItem.getItem().getId(),
                    orderItem.getQuantity()
            );
        }
        return buildResponse(order);
    }

    @Override
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Order not found"));
        return buildOrderResponse(order);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id).orElseThrow();
        order.setStatus(OrderStatus.valueOf(status));
        orderRepository.save(order);
    }

    private CreateOrderResponse buildResponse(Order order){
        CreateOrderResponse response = new CreateOrderResponse();
        response.setOrderId(order.getId());
        response.setStatus(order.getStatus().name());
        response.setTotalAmount(order.getTotalAmount());
        return response;
    }

    private OrderResponse buildOrderResponse(Order order){
        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setId(order.getId());
        orderResponse.setUserId(order.getUser().getId());
        List<OrderItemResponse> responses = order.getOrderItems()
                        .stream()
                        .map(oi->{
                            OrderItemResponse response = new OrderItemResponse();
                            response.setQuantity(oi.getQuantity());
                            response.setItemId(oi.getItem().getId());
                            response.setPriceAtPurchase(oi.getPriceAtPurchase());
                            return response;
                }).toList();
        orderResponse.setItems(responses);
        return orderResponse;
    }
}
