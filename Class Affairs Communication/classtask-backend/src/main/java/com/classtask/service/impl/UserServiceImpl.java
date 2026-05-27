package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.UserMapper;
import com.classtask.model.dto.request.UserCreateRequest;
import com.classtask.model.dto.request.UserUpdateRequest;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.UserResponse;
import com.classtask.model.entity.User;
import com.classtask.model.enums.Role;
import com.classtask.service.UserService;
import com.classtask.util.PageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse create(UserCreateRequest request) {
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
        user.setRole(request.getRole() != null ? request.getRole() : Role.EXECUTOR);
        user.setClassId(request.getClassId());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setStatus(1);
        userMapper.insert(user);
        return UserResponse.fromEntity(user);
    }

    @Override
    public UserResponse getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return UserResponse.fromEntity(user);
    }

    @Override
    public PageResponse<UserResponse> list(String keyword, Long classId, Role role, int page, int size) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getStudentNo, keyword));
        }
        if (classId != null) wrapper.eq(User::getClassId, classId);
        if (role != null) wrapper.eq(User::getRole, role);
        wrapper.orderByDesc(User::getCreatedAt);
        IPage<User> pageResult = userMapper.selectPage(PageUtil.of(page, size), wrapper);
        return PageResponse.from(pageResult, pageResult.getRecords().stream()
                .map(UserResponse::fromEntity).toList());
    }

    @Override
    @Transactional
    public UserResponse updateRole(Long id, Role role) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        user.setRole(role);
        userMapper.updateById(user);
        return UserResponse.fromEntity(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            Long nameCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
            if (nameCount > 0) {
                throw new BusinessException(ErrorCode.USERNAME_EXISTS);
            }
            user.setUsername(request.getUsername());
        }
        if (request.getRealName() != null) {
            user.setRealName(request.getRealName());
        }
        if (request.getStudentNo() != null && !request.getStudentNo().equals(user.getStudentNo())) {
            Long snCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>().eq(User::getStudentNo, request.getStudentNo()));
            if (snCount > 0) {
                throw new BusinessException(ErrorCode.STUDENT_NO_EXISTS);
            }
            user.setStudentNo(request.getStudentNo());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getClassId() != null) {
            user.setClassId(request.getClassId());
        }

        userMapper.updateById(user);
        return UserResponse.fromEntity(user);
    }

    @Override
    @Transactional
    public void disable(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        user.setStatus(0);
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void enable(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        user.setStatus(1);
        userMapper.updateById(user);
    }
}
