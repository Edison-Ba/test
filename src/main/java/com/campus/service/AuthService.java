package com.campus.service;

import com.campus.common.ResponseResult;
import com.campus.entity.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface AuthService {

    ResponseResult<String> register(User user);

    ResponseResult<String> login(String username, String password);

    ResponseResult<User> getCurrentUser(UserDetails userDetails);

    ResponseResult<String> logout();
}
