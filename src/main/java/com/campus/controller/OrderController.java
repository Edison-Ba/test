package com.campus.controller;

import com.campus.common.ResponseResult;
import com.campus.entity.Order;
import com.campus.entity.User;
import com.campus.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseResult<Order> createOrder(@RequestParam Long productId, @AuthenticationPrincipal User buyer) {
        return orderService.createOrder(productId, buyer);
    }

    @GetMapping("/{orderId}")
    public ResponseResult<Order> getOrderById(@PathVariable Long orderId, @AuthenticationPrincipal User user) {
        return orderService.getOrderById(orderId, user);
    }

    @GetMapping("/buyer")
    public ResponseResult getOrdersByBuyer(@AuthenticationPrincipal User buyer, Pageable pageable) {
        return orderService.getOrdersByBuyer(buyer, pageable);
    }

    @GetMapping("/seller")
    public ResponseResult getOrdersBySeller(@AuthenticationPrincipal User seller, Pageable pageable) {
        return orderService.getOrdersBySeller(seller, pageable);
    }

    @PutMapping("/{orderId}/status")
    public ResponseResult<Order> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam Order.Status status,
            @AuthenticationPrincipal User user) {
        return orderService.updateOrderStatus(orderId, status, user);
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseResult<Void> cancelOrder(@PathVariable Long orderId, @AuthenticationPrincipal User user) {
        return orderService.cancelOrder(orderId, user);
    }
}
