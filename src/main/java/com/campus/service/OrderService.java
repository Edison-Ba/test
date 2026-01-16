package com.campus.service;

import com.campus.common.ResponseResult;
import com.campus.entity.Order;
import com.campus.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {

    ResponseResult<Order> createOrder(Long productId, User buyer);

    ResponseResult<Order> getOrderById(Long orderId, User user);

    ResponseResult<Page<Order>> getOrdersByBuyer(User buyer, Pageable pageable);

    ResponseResult<Page<Order>> getOrdersBySeller(User seller, Pageable pageable);

    ResponseResult<Order> updateOrderStatus(Long orderId, Order.Status status, User user);

    ResponseResult<Void> cancelOrder(Long orderId, User user);
}
