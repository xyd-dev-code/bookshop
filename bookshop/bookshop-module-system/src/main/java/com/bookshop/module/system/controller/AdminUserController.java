package com.bookshop.module.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookshop.common.result.Result;
import com.bookshop.module.system.dto.UserInfoResp;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.mapper.UserMapper;
import com.bookshop.module.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserMapper userMapper;
    private final UserService userService;

    @GetMapping
    public Result<Map<String, Object>> page(@RequestParam(defaultValue = "1") int pageNo,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<User> w = new LambdaQueryWrapper<User>().orderByDesc(User::getId);
        if (keyword != null && !keyword.isBlank()) w.like(User::getEmail, keyword);
        Page<User> p = userMapper.selectPage(new Page<>(pageNo, pageSize), w);
        List<UserInfoResp> rows = p.getRecords().stream().map(u -> UserInfoResp.builder()
                .id(u.getId()).email(u.getEmail()).nickname(u.getNickname())
                .avatar(u.getAvatar()).createdAt(u.getCreatedAt()).build()).toList();
        return Result.ok(Map.of("list", rows, "total", p.getTotal()));
    }

    @PostMapping("/{id}/toggle")
    public Result<Void> toggle(@PathVariable Long id) {
        userService.toggleStatus(id);
        return Result.ok();
    }
}
