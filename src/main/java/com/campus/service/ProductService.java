package com.campus.service;

import com.campus.common.ResponseResult;
import com.campus.entity.Product;
import com.campus.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

    ResponseResult<Product> createProduct(Product product, User seller);

    ResponseResult<Product> updateProduct(Long productId, Product product, User seller);

    ResponseResult<Void> deleteProduct(Long productId, User seller);

    ResponseResult<Product> getProductById(Long productId);

    ResponseResult<Page<Product>> getProducts(Pageable pageable, Product.Category category, String keyword, Double minPrice, Double maxPrice);

    ResponseResult<Page<Product>> getProductsBySeller(User seller, Pageable pageable);

    ResponseResult<Page<Product>> getProductsByStatus(Product.Status status, Pageable pageable);

    ResponseResult<Void> updateProductStatus(Long productId, Product.Status status, User seller);

    ResponseResult<Void> addFavorite(Long productId, User user);

    ResponseResult<Void> removeFavorite(Long productId, User user);

    ResponseResult<Boolean> isFavorite(Long productId, User user);

    ResponseResult<Page<Product>> getFavoriteProducts(User user, Pageable pageable);
}
