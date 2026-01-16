package com.campus.service.impl;

import com.campus.common.ResponseResult;
import com.campus.entity.Comment;
import com.campus.entity.Product;
import com.campus.entity.User;
import com.campus.repository.CommentRepository;
import com.campus.repository.ProductRepository;
import com.campus.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public ResponseResult<Comment> createComment(Long productId, Comment comment, User user) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseResult.error(404, "商品不存在");
        }

        Product product = optionalProduct.get();
        comment.setProduct(product);
        comment.setUser(user);

        Comment savedComment = commentRepository.save(comment);
        return ResponseResult.success(savedComment);
    }

    @Override
    public ResponseResult<Comment> updateComment(Long commentId, Comment comment, User user) {
        Optional<Comment> optionalComment = commentRepository.findById(commentId);
        if (!optionalComment.isPresent()) {
            return ResponseResult.error(404, "评论不存在");
        }

        Comment existingComment = optionalComment.get();
        if (!existingComment.getUser().getId().equals(user.getId())) {
            return ResponseResult.error(403, "无权修改该评论");
        }

        existingComment.setContent(comment.getContent());
        existingComment.setRating(comment.getRating());

        Comment updatedComment = commentRepository.save(existingComment);
        return ResponseResult.success(updatedComment);
    }

    @Override
    public ResponseResult<Void> deleteComment(Long commentId, User user) {
        Optional<Comment> optionalComment = commentRepository.findById(commentId);
        if (!optionalComment.isPresent()) {
            return ResponseResult.error(404, "评论不存在");
        }

        Comment comment = optionalComment.get();
        if (!comment.getUser().getId().equals(user.getId())) {
            return ResponseResult.error(403, "无权删除该评论");
        }

        commentRepository.delete(comment);
        return ResponseResult.success();
    }

    @Override
    public ResponseResult<Comment> getCommentById(Long commentId) {
        Optional<Comment> optionalComment = commentRepository.findById(commentId);
        if (!optionalComment.isPresent()) {
            return ResponseResult.error(404, "评论不存在");
        }

        return ResponseResult.success(optionalComment.get());
    }

    @Override
    public ResponseResult<Page<Comment>> getCommentsByProduct(Long productId, Pageable pageable) {
        Page<Comment> comments = commentRepository.findByProductId(productId, pageable);
        return ResponseResult.success(comments);
    }

    @Override
    public ResponseResult<Page<Comment>> getCommentsByUser(User user, Pageable pageable) {
        Page<Comment> comments = commentRepository.findByUser(user, pageable);
        return ResponseResult.success(comments);
    }
}
