package com.campus.service;

import com.campus.common.ResponseResult;
import com.campus.entity.Comment;
import com.campus.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommentService {

    ResponseResult<Comment> createComment(Long productId, Comment comment, User user);

    ResponseResult<Comment> updateComment(Long commentId, Comment comment, User user);

    ResponseResult<Void> deleteComment(Long commentId, User user);

    ResponseResult<Comment> getCommentById(Long commentId);

    ResponseResult<Page<Comment>> getCommentsByProduct(Long productId, Pageable pageable);

    ResponseResult<Page<Comment>> getCommentsByUser(User user, Pageable pageable);
}
