package com.campus.repository;

import com.campus.entity.Product;
import com.campus.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    List<Product> findBySeller(User seller);

    List<Product> findByCategory(Product.Category category);

    List<Product> findByStatus(Product.Status status);

    List<Product> findByStatusOrderByCreateTimeDesc(Product.Status status);

    List<Product> findByStatusOrderByViewCountDesc(Product.Status status);

    List<Product> findByStatusOrderByFavoriteCountDesc(Product.Status status);
}
