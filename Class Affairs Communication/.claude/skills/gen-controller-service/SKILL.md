---
name: gen-controller-service
description: 为班务通项目生成 Controller 和 Service 接口+实现的标准骨架代码
disable-model-invocation: true
---

## 用法

用户通过 `/gen-controller-service <模块名>` 调用，例如：
- `/gen-controller-service notification`
- `/gen-controller-service statistics`

## 生成规则

### Service 接口
- 路径: `src/main/java/com/classtask/service/<Name>Service.java`
- 定义在 `com.classtask.service` 包
- 方法签名使用 DTO 作为参数和返回值
- 分页查询返回 `PageResponse<T>`
- 增删改返回 `void` 或实体 Response

### Service 实现
- 路径: `src/main/java/com/classtask/service/impl/<Name>ServiceImpl.java`
- 使用 `@Service` + `@RequiredArgsConstructor`
- 注入对应 Mapper 和 `RedisTemplate<String, Object>`
- 使用 `LambdaQueryWrapper` 构建查询条件
- 分页使用 `PageUtil.of(page, size)`
- 删除使用逻辑删除（MyBatis-Plus `@TableLogic`）
- 写操作加 `@Transactional`
- 使用 `SecurityUtil.getCurrentUser()` 获取当前用户
- 业务异常使用 `throw new BusinessException(ErrorCode.XXX)`
- 缓存清理调用 `redisTemplate.delete("模块名:detail:" + id)`

### Controller
- 路径: `src/main/java/com/classtask/controller/<Name>Controller.java`
- 使用 `@Slf4j` + `@Tag(name = "xxx")` + `@RestController` + `@RequestMapping("/api/xxx")` + `@RequiredArgsConstructor`
- 每个方法加 `@Operation(summary = "xxx")`
- 请求参数使用 `@Valid @RequestBody` 校验
- 权限控制使用 `@PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")`
- 返回 `ApiResponse<T>` 包装
- 写操作使用 `@PostMapping`（包括更新和删除，不用 PUT/DELETE）
- 入口方法第一行打 `log.info`

### Request DTO
- 路径: `src/main/java/com/classtask/model/dto/request/<Name>XxxRequest.java`
- 使用 `@Data` + Lombok
- 字段加 `@NotBlank` / `@NotNull` / `@Size` 等校验注解

### Response DTO
- 路径: `src/main/java/com/classtask/model/dto/response/<Name>Response.java`
- 提供 `static <Name>Response fromEntity(Entity entity)` 工厂方法

## 模板

### Controller 模板
```java
package com.classtask.controller;

import com.classtask.model.dto.request.XxxCreateRequest;
import com.classtask.model.dto.response.ApiResponse;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.XxxResponse;
import com.classtask.service.XxxService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Tag(name = "xxx管理")
@RestController
@RequestMapping("/api/xxx")
@RequiredArgsConstructor
public class XxxController {

    private final XxxService xxxService;

    @Operation(summary = "创建xxx")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<XxxResponse> create(@Valid @RequestBody XxxCreateRequest request) {
        log.info("创建xxx: {}", request);
        return ApiResponse.success(xxxService.create(request));
    }

    @Operation(summary = "xxx列表")
    @GetMapping
    public ApiResponse<PageResponse<XxxResponse>> list(
            @RequestParam(required = false) Long classId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(xxxService.list(classId, page, size));
    }

    @Operation(summary = "xxx详情")
    @GetMapping("/{id}")
    public ApiResponse<XxxResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(xxxService.getById(id));
    }

    @Operation(summary = "更新xxx")
    @PostMapping("/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<XxxResponse> update(@PathVariable Long id, @Valid @RequestBody XxxUpdateRequest request) {
        log.info("更新xxx: id={}", id);
        return ApiResponse.success(xxxService.update(id, request));
    }

    @Operation(summary = "删除xxx")
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'PUBLISHER')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        log.info("删除xxx: id={}", id);
        xxxService.delete(id);
        return ApiResponse.success();
    }
}
```

### Service 实现模板
```java
package com.classtask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.classtask.exception.BusinessException;
import com.classtask.exception.ErrorCode;
import com.classtask.mapper.XxxMapper;
import com.classtask.model.dto.request.XxxCreateRequest;
import com.classtask.model.dto.response.PageResponse;
import com.classtask.model.dto.response.XxxResponse;
import com.classtask.model.entity.Xxx;
import com.classtask.service.XxxService;
import com.classtask.util.PageUtil;
import com.classtask.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class XxxServiceImpl implements XxxService {

    private final XxxMapper xxxMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional
    public XxxResponse create(XxxCreateRequest request) {
        Xxx xxx = new Xxx();
        // TODO: 字段映射
        xxxMapper.insert(xxx);
        return XxxResponse.fromEntity(xxx);
    }

    @Override
    public XxxResponse getById(Long id) {
        Xxx xxx = xxxMapper.selectById(id);
        if (xxx == null) {
            throw new BusinessException(ErrorCode.XXX_NOT_FOUND);
        }
        return XxxResponse.fromEntity(xxx);
    }

    @Override
    public PageResponse<XxxResponse> list(Long classId, int page, int size) {
        LambdaQueryWrapper<Xxx> wrapper = new LambdaQueryWrapper<>();
        if (classId != null) wrapper.eq(Xxx::getClassId, classId);
        wrapper.orderByDesc(Xxx::getCreatedAt);
        var pageResult = xxxMapper.selectPage(PageUtil.of(page, size), wrapper);
        return PageResponse.from(pageResult, pageResult.getRecords().stream()
                .map(XxxResponse::fromEntity).toList());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Xxx xxx = xxxMapper.selectById(id);
        if (xxx == null) {
            throw new BusinessException(ErrorCode.XXX_NOT_FOUND);
        }
        xxxMapper.deleteById(id);
        redisTemplate.delete("xxx:detail:" + id);
    }
}
```
