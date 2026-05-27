package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.UserMapper;
import com.classtask.model.dto.request.ChangePasswordRequest;
import com.classtask.model.dto.request.LoginRequest;
import com.classtask.model.dto.request.RegisterRequest;
import com.classtask.model.dto.response.LoginResponse;
import com.classtask.model.entity.User;
import com.classtask.model.enums.Role;
import com.classtask.security.JwtService;
import com.classtask.service.AuthService;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }

        if (request.getStudentNo() != null && !request.getStudentNo().isBlank()) {
            Long snCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getStudentNo, request.getStudentNo()));
            if (snCount > 0) {
                throw new BusinessException(ErrorCode.STUDENT_NO_EXISTS);
            }
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setStudentNo(request.getStudentNo());
        user.setClassId(request.getClassId());
        user.setRole(Role.EXECUTOR);
        user.setStatus(1);
        userMapper.insert(user);

        return buildLoginResponse(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (user == null) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }

        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);

        return buildLoginResponse(user);
    }

    @Override
    public void logout() {
        Long userId = SecurityUtil.getCurrentUserId();
        redisTemplate.delete("auth:token:" + userId);
        redisTemplate.delete("auth:refresh:" + userId);
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        if (!jwtService.validateToken(refreshToken)) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        }

        // 校验 token 类型必须是 refresh
        String tokenType = jwtService.parseToken(refreshToken).get("type", String.class);
        if (!"refresh".equals(tokenType)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        Long userId = jwtService.getUserIdFromToken(refreshToken);
        String cachedRefresh = (String) redisTemplate.opsForValue().get("auth:refresh:" + userId);
        if (cachedRefresh == null || !cachedRefresh.equals(refreshToken)) {
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }

        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        // 先删除旧 token，防止重放攻击
        redisTemplate.delete("auth:token:" + userId);
        redisTemplate.delete("auth:refresh:" + userId);

        return buildLoginResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = SecurityUtil.getCurrentUser();
        User dbUser = userMapper.selectById(user.getId());

        if (!passwordEncoder.matches(request.getOldPassword(), dbUser.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }

        dbUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(dbUser);

        // 修改密码后清除所有 token，强制重新登录
        redisTemplate.delete("auth:token:" + user.getId());
        redisTemplate.delete("auth:refresh:" + user.getId());
    }

    private LoginResponse buildLoginResponse(User user) {
        String token = jwtService.generateToken(user.getId(), user.getUsername(),
                user.getRole().name(), user.getClassId());
        String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getUsername());

        redisTemplate.opsForValue().set("auth:token:" + user.getId(), token, 24, TimeUnit.HOURS);
        redisTemplate.opsForValue().set("auth:refresh:" + user.getId(), refreshToken, 7, TimeUnit.DAYS);

        return new LoginResponse(token, refreshToken, user.getId(),
                user.getUsername(), user.getRealName(),
                user.getRole().name(), user.getClassId());
    }
}
