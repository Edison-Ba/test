package com.campus.repository;

import com.campus.entity.Comment;
import com.campus.entity.Product;
import com.campus.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByProduct(Product product);

    Page<Comment> findByUser(User user, Pageable pageable);

    Page<Comment> findByProductId(Long productId, Pageable pageable);
}
