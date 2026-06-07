package com.order.order.controller;

import com.order.order.beans.CreateOrderRequest;
import com.order.order.beans.CreateOrderResponse;
import com.order.order.beans.OrderResponse;
import com.order.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    private ResponseEntity<CreateOrderResponse> createOrder(
            @RequestBody CreateOrderRequest request){
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping("/{id}")
    private ResponseEntity<OrderResponse> getOrder(@PathVariable Long id){
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long id,
            @RequestParam String status){
        orderService.updateStatus(id, status);
        return ResponseEntity.ok().build();
    }
}
