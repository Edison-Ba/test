package com.campus.service.impl;

import com.campus.common.ResponseResult;
import com.campus.entity.Favorite;
import com.campus.entity.Product;
import com.campus.entity.User;
import com.campus.repository.FavoriteRepository;
import com.campus.repository.ProductRepository;
import com.campus.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Override
    public ResponseResult<Product> createProduct(Product product, User seller) {
        product.setSeller(seller);
        product.setStatus(Product.Status.ON_SALE);
        Product savedProduct = productRepository.save(product);
        return ResponseResult.success(savedProduct);
    }

    @Override
    public ResponseResult<Product> updateProduct(Long productId, Product product, User seller) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseResult.error(404, "商品不存在");
        }

        Product existingProduct = optionalProduct.get();
        if (!existingProduct.getSeller().getId().equals(seller.getId())) {
            return ResponseResult.error(403, "无权修改该商品");
        }

        // 更新商品信息
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setCategory(product.getCategory());
        existingProduct.setSubCategory(product.getSubCategory());
        existingProduct.setPickupLocation(product.getPickupLocation());

        Product updatedProduct = productRepository.save(existingProduct);
        return ResponseResult.success(updatedProduct);
    }

    @Override
    public ResponseResult<Void> deleteProduct(Long productId, User seller) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseResult.error(404, "商品不存在");
        }

        Product product = optionalProduct.get();
        if (!product.getSeller().getId().equals(seller.getId())) {
            return ResponseResult.error(403, "无权删除该商品");
        }

        productRepository.delete(product);
        return ResponseResult.success();
    }

    @Override
    public ResponseResult<Product> getProductById(Long productId) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseResult.error(404, "商品不存在");
        }

        Product product = optionalProduct.get();
        // 增加浏览量
        product.setViewCount(product.getViewCount() + 1);
        productRepository.save(product);

        return ResponseResult.success(product);
    }

    @Override
    public ResponseResult<Page<Product>> getProducts(Pageable pageable, Product.Category category, String keyword, Double minPrice, Double maxPrice) {
        Specification<Product> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 只查询在售商品
            predicates.add(criteriaBuilder.equal(root.get("status"), Product.Status.ON_SALE));

            // 分类过滤
            if (category != null) {
                predicates.add(criteriaBuilder.equal(root.get("category"), category));
            }

            // 关键词搜索
            if (keyword != null && !keyword.isEmpty()) {
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(root.get("name"), "%" + keyword + "%"),
                        criteriaBuilder.like(root.get("description"), "%" + keyword + "%")
                ));
            }

            // 价格范围过滤
            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Product> products = productRepository.findAll(spec, pageable);
        return ResponseResult.success(products);
    }

    @Override
    public ResponseResult<Page<Product>> getProductsBySeller(User seller, Pageable pageable) {
        Page<Product> products = productRepository.findAll((Specification<Product>) (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("seller"), seller), pageable);
        return ResponseResult.success(products);
    }

    @Override
    public ResponseResult<Page<Product>> getProductsByStatus(Product.Status status, Pageable pageable) {
        Page<Product> products = productRepository.findAll((Specification<Product>) (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("status"), status), pageable);
        return ResponseResult.success(products);
    }

    @Override
    public ResponseResult<Void> updateProductStatus(Long productId, Product.Status status, User seller) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseResult.error(404, "商品不存在");
        }

        Product product = optionalProduct.get();
        if (!product.getSeller().getId().equals(seller.getId())) {
            return ResponseResult.error(403, "无权修改该商品状态");
        }

        product.setStatus(status);
        productRepository.save(product);

        return ResponseResult.success();
    }

    @Override
    public ResponseResult<Void> addFavorite(Long productId, User user) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseResult.error(404, "商品不存在");
        }

        Product product = optionalProduct.get();
        if (favoriteRepository.existsByUserAndProduct(user, product)) {
            return ResponseResult.error(400, "商品已在收藏夹中");
        }

        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setProduct(product);
        favoriteRepository.save(favorite);

        // 增加商品收藏数
        product.setFavoriteCount(product.getFavoriteCount() + 1);
        productRepository.save(product);

        return ResponseResult.success();
    }

    @Override
    public ResponseResult<Void> removeFavorite(Long productId, User user) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseResult.error(404, "商品不存在");
        }

        Product product = optionalProduct.get();
        Optional<Favorite> optionalFavorite = favoriteRepository.findByUserAndProduct(user, product);
        if (!optionalFavorite.isPresent()) {
            return ResponseResult.error(400, "商品不在收藏夹中");
        }

        favoriteRepository.delete(optionalFavorite.get());

        // 减少商品收藏数
        product.setFavoriteCount(product.getFavoriteCount() - 1);
        productRepository.save(product);

        return ResponseResult.success();
    }

    @Override
    public ResponseResult<Boolean> isFavorite(Long productId, User user) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseResult.error(404, "商品不存在");
        }

        Product product = optionalProduct.get();
        boolean isFavorite = favoriteRepository.existsByUserAndProduct(user, product);
        return ResponseResult.success(isFavorite);
    }

    @Override
    public ResponseResult<Page<Product>> getFavoriteProducts(User user, Pageable pageable) {
        // 使用Specification查询用户收藏的商品
        Specification<Product> spec = (root, query, criteriaBuilder) -> {
            return criteriaBuilder.in(root.get("id")).value(
                    favoriteRepository.findByUser(user).stream()
                            .map(favorite -> favorite.getProduct().getId())
                            .toArray(Long[]::new)
            );
        };

        Page<Product> products = productRepository.findAll(spec, pageable);
        return ResponseResult.success(products);
    }
}
