package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.ClassMapper;
import com.classtask.mapper.UserMapper;
import com.classtask.model.dto.request.ClassCreateRequest;
import com.classtask.model.dto.response.ClassResponse;
import com.classtask.model.dto.response.UserResponse;
import com.classtask.model.entity.ClassInfo;
import com.classtask.model.entity.User;
import com.classtask.service.ClassService;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassServiceImpl implements ClassService {

    private final ClassMapper classMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public ClassResponse create(ClassCreateRequest request) {
        ClassInfo classInfo = new ClassInfo();
        classInfo.setName(request.getName());
        classInfo.setGrade(request.getGrade());
        classInfo.setDepartment(request.getDepartment());
        classInfo.setDescription(request.getDescription());
        classInfo.setAdminId(SecurityUtil.getCurrentUserId());
        classInfo.setStatus(1);
        classMapper.insert(classInfo);
        return ClassResponse.fromEntity(classInfo);
    }

    @Override
    public ClassResponse getById(Long id) {
        ClassInfo classInfo = classMapper.selectById(id);
        if (classInfo == null) {
            throw new BusinessException(ErrorCode.CLASS_NOT_FOUND);
        }
        return ClassResponse.fromEntity(classInfo);
    }

    @Override
    public List<ClassResponse> list() {
        return classMapper.selectList(new LambdaQueryWrapper<ClassInfo>().orderByDesc(ClassInfo::getCreatedAt))
                .stream().map(ClassResponse::fromEntity).toList();
    }

    @Override
    @Transactional
    public ClassResponse update(Long id, ClassCreateRequest request) {
        ClassInfo classInfo = classMapper.selectById(id);
        if (classInfo == null) {
            throw new BusinessException(ErrorCode.CLASS_NOT_FOUND);
        }
        if (request.getName() != null) classInfo.setName(request.getName());
        if (request.getGrade() != null) classInfo.setGrade(request.getGrade());
        if (request.getDepartment() != null) classInfo.setDepartment(request.getDepartment());
        if (request.getDescription() != null) classInfo.setDescription(request.getDescription());
        classMapper.updateById(classInfo);
        return ClassResponse.fromEntity(classInfo);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ClassInfo classInfo = classMapper.selectById(id);
        if (classInfo == null) {
            throw new BusinessException(ErrorCode.CLASS_NOT_FOUND);
        }
        // 检查班级下是否还有成员
        Long memberCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getClassId, id));
        if (memberCount > 0) {
            throw new BusinessException(400, "班级下还有" + memberCount + "名成员，请先移除成员");
        }
        classMapper.deleteById(id);
    }

    @Override
    public List<UserResponse> getMembers(Long classId) {
        return userMapper.selectList(
                        new LambdaQueryWrapper<User>().eq(User::getClassId, classId))
                .stream().map(UserResponse::fromEntity).toList();
    }

    @Override
    public void addMember(Long classId, Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        user.setClassId(classId);
        userMapper.updateById(user);
    }

    @Override
    public void removeMember(Long classId, Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null && classId.equals(user.getClassId())) {
            user.setClassId(null);
            userMapper.updateById(user);
        }
    }
}
