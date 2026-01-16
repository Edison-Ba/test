package com.campus.controller;

import com.campus.common.ResponseResult;
import com.campus.entity.Comment;
import com.campus.entity.User;
import com.campus.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping
    public ResponseResult<Comment> createComment(@RequestParam Long productId, @RequestBody Comment comment, @AuthenticationPrincipal User user) {
        return commentService.createComment(productId, comment, user);
    }

    @PutMapping("/{commentId}")
    public ResponseResult<Comment> updateComment(@PathVariable Long commentId, @RequestBody Comment comment, @AuthenticationPrincipal User user) {
        return commentService.updateComment(commentId, comment, user);
    }

    @DeleteMapping("/{commentId}")
    public ResponseResult<Void> deleteComment(@PathVariable Long commentId, @AuthenticationPrincipal User user) {
        return commentService.deleteComment(commentId, user);
    }

    @GetMapping("/{commentId}")
    public ResponseResult<Comment> getCommentById(@PathVariable Long commentId) {
        return commentService.getCommentById(commentId);
    }

    @GetMapping("/product/{productId}")
    public ResponseResult getCommentsByProduct(@PathVariable Long productId, Pageable pageable) {
        return commentService.getCommentsByProduct(productId, pageable);
    }

    @GetMapping("/user")
    public ResponseResult getCommentsByUser(@AuthenticationPrincipal User user, Pageable pageable) {
        return commentService.getCommentsByUser(user, pageable);
    }
}
