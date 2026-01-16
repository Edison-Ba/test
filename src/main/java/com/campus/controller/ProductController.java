package com.campus.controller;

import com.campus.common.ResponseResult;
import com.campus.entity.Product;
import com.campus.entity.User;
import com.campus.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    public ResponseResult<Product> createProduct(@RequestBody Product product, @AuthenticationPrincipal User seller) {
        return productService.createProduct(product, seller);
    }

    @PutMapping("/{productId}")
    public ResponseResult<Product> updateProduct(@PathVariable Long productId, @RequestBody Product product, @AuthenticationPrincipal User seller) {
        return productService.updateProduct(productId, product, seller);
    }

    @DeleteMapping("/{productId}")
    public ResponseResult<Void> deleteProduct(@PathVariable Long productId, @AuthenticationPrincipal User seller) {
        return productService.deleteProduct(productId, seller);
    }

    @GetMapping("/{productId}")
    public ResponseResult<Product> getProductById(@PathVariable Long productId) {
        return productService.getProductById(productId);
    }

    @GetMapping
    public ResponseResult getProducts(
            Pageable pageable,
            @RequestParam(required = false) Product.Category category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {
        return productService.getProducts(pageable, category, keyword, minPrice, maxPrice);
    }

    @GetMapping("/seller")
    public ResponseResult getProductsBySeller(@AuthenticationPrincipal User seller, Pageable pageable) {
        return productService.getProductsBySeller(seller, pageable);
    }

    @PutMapping("/{productId}/status")
    public ResponseResult<Void> updateProductStatus(
            @PathVariable Long productId,
            @RequestParam Product.Status status,
            @AuthenticationPrincipal User seller) {
        return productService.updateProductStatus(productId, status, seller);
    }

    @PostMapping("/{productId}/favorite")
    public ResponseResult<Void> addFavorite(@PathVariable Long productId, @AuthenticationPrincipal User user) {
        return productService.addFavorite(productId, user);
    }

    @DeleteMapping("/{productId}/favorite")
    public ResponseResult<Void> removeFavorite(@PathVariable Long productId, @AuthenticationPrincipal User user) {
        return productService.removeFavorite(productId, user);
    }

    @GetMapping("/{productId}/favorite")
    public ResponseResult<Boolean> isFavorite(@PathVariable Long productId, @AuthenticationPrincipal User user) {
        return productService.isFavorite(productId, user);
    }

    @GetMapping("/favorites")
    public ResponseResult getFavoriteProducts(@AuthenticationPrincipal User user, Pageable pageable) {
        return productService.getFavoriteProducts(user, pageable);
    }
}
