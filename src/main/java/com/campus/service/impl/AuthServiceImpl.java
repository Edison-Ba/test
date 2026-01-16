package com.campus.service.impl;

import com.campus.common.ResponseResult;
import com.campus.entity.User;
import com.campus.repository.UserRepository;
import com.campus.service.AuthService;
import com.campus.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public ResponseResult<String> register(User user) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseResult.error(400, "用户名已存在");
        }

        // 检查手机号是否已存在
        if (userRepository.existsByPhone(user.getPhone())) {
            return ResponseResult.error(400, "手机号已存在");
        }

        // 检查学号/工号是否已存在
        if (userRepository.existsByStudentId(user.getStudentId())) {
            return ResponseResult.error(400, "学号/工号已存在");
        }

        // 检查邮箱是否已存在
        if (user.getEmail() != null && userRepository.existsByEmail(user.getEmail())) {
            return ResponseResult.error(400, "邮箱已存在");
        }

        // 设置默认角色为普通用户
        user.setRole(User.Role.USER);
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 保存用户
        userRepository.save(user);

        return ResponseResult.success("注册成功");
    }

    @Override
    public ResponseResult<String> login(String username, String password) {
        // 认证用户
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        // 设置认证上下文
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 生成JWT令牌
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String jwt = jwtUtils.generateJwtToken(userDetails);

        return ResponseResult.success(jwt);
    }

    @Override
    public ResponseResult<User> getCurrentUser(UserDetails userDetails) {
        User user = (User) userDetails;
        return ResponseResult.success(user);
    }

    @Override
    public ResponseResult<String> logout() {
        // 清除认证上下文
        SecurityContextHolder.clearContext();
        return ResponseResult.success("登出成功");
    }
}
