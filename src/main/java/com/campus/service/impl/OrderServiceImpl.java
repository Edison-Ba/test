package com.campus.service.impl;

import com.campus.common.ResponseResult;
import com.campus.entity.Order;
import com.campus.entity.Product;
import com.campus.entity.User;
import com.campus.repository.OrderRepository;
import com.campus.repository.ProductRepository;
import com.campus.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public ResponseResult<Order> createOrder(Long productId, User buyer) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseResult.error(404, "商品不存在");
        }

        Product product = optionalProduct.get();
        if (product.getStatus() != Product.Status.ON_SALE) {
            return ResponseResult.error(400, "商品已售罄或下架");
        }

        // 创建订单
        Order order = new Order();
        order.setProduct(product);
        order.setBuyer(buyer);
        order.setSeller(product.getSeller());
        order.setPrice(product.getPrice());
        order.setStatus(Order.Status.PENDING);

        Order savedOrder = orderRepository.save(order);

        // 更新商品状态为已售出
        product.setStatus(Product.Status.SOLD_OUT);
        productRepository.save(product);

        return ResponseResult.success(savedOrder);
    }

    @Override
    public ResponseResult<Order> getOrderById(Long orderId, User user) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (!optionalOrder.isPresent()) {
            return ResponseResult.error(404, "订单不存在");
        }

        Order order = optionalOrder.get();
        // 检查用户是否是订单的买家或卖家
        if (!order.getBuyer().getId().equals(user.getId()) && !order.getSeller().getId().equals(user.getId())) {
            return ResponseResult.error(403, "无权查看该订单");
        }

        return ResponseResult.success(order);
    }

    @Override
    public ResponseResult<Page<Order>> getOrdersByBuyer(User buyer, Pageable pageable) {
        Page<Order> orders = orderRepository.findByBuyer(buyer, pageable);
        return ResponseResult.success(orders);
    }

    @Override
    public ResponseResult<Page<Order>> getOrdersBySeller(User seller, Pageable pageable) {
        Page<Order> orders = orderRepository.findBySeller(seller, pageable);
        return ResponseResult.success(orders);
    }

    @Override
    public ResponseResult<Order> updateOrderStatus(Long orderId, Order.Status status, User user) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (!optionalOrder.isPresent()) {
            return ResponseResult.error(404, "订单不存在");
        }

        Order order = optionalOrder.get();
        // 检查用户是否有权限更新订单状态
        if (!order.getBuyer().getId().equals(user.getId()) && !order.getSeller().getId().equals(user.getId())) {
            return ResponseResult.error(403, "无权更新该订单状态");
        }

        // 检查状态转换是否合法
        // 这里可以根据业务需求添加更复杂的状态转换规则
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);

        return ResponseResult.success(updatedOrder);
    }

    @Override
    public ResponseResult<Void> cancelOrder(Long orderId, User user) {
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (!optionalOrder.isPresent()) {
            return ResponseResult.error(404, "订单不存在");
        }

        Order order = optionalOrder.get();
        // 检查用户是否是订单的买家或卖家
        if (!order.getBuyer().getId().equals(user.getId()) && !order.getSeller().getId().equals(user.getId())) {
            return ResponseResult.error(403, "无权取消该订单");
        }

        // 检查订单状态是否可以取消
        if (order.getStatus() == Order.Status.COMPLETED || order.getStatus() == Order.Status.CANCELLED) {
            return ResponseResult.error(400, "该订单状态不允许取消");
        }

        // 更新订单状态为已取消
        order.setStatus(Order.Status.CANCELLED);
        orderRepository.save(order);

        // 恢复商品状态为在售
        Product product = order.getProduct();
        product.setStatus(Product.Status.ON_SALE);
        productRepository.save(product);

        return ResponseResult.success();
    }
}
