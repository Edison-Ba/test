package com.campus.repository;

import com.campus.entity.Order;
import com.campus.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByBuyer(User buyer, Pageable pageable);

    Page<Order> findBySeller(User seller, Pageable pageable);

    List<Order> findByProductId(Long productId);

    List<Order> findByStatus(Order.Status status);

    List<Order> findByBuyerAndStatus(User buyer, Order.Status status);

    List<Order> findBySellerAndStatus(User seller, Order.Status status);
}
