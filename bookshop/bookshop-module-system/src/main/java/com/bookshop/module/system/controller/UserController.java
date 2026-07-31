package com.bookshop.module.system.controller;

import com.bookshop.common.context.SecurityContext;
import com.bookshop.common.result.Result;
import com.bookshop.module.system.dto.UpdateUserReq;
import com.bookshop.module.system.dto.UserInfoResp;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "02. 用户-个人信息")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取我的信息")
    @GetMapping("/me")
    public Result<UserInfoResp> me() {
        Long uid = SecurityContext.requireUserId();
        User u = userService.get(uid);
        return Result.ok(UserInfoResp.builder()
                .id(u.getId()).email(u.getEmail()).nickname(u.getNickname())
                .avatar(u.getAvatar()).phone(u.getPhone())
                .vipLevel(u.getVipLevel()).points(u.getPoints())
                .status(u.getStatus()).lastLoginAt(u.getLastLoginAt())
                .build());
    }

    @Operation(summary = "修改我的昵称/头像/手机")
    @PatchMapping("/me")
    public Result<Void> updateMe(@Valid @RequestBody UpdateUserReq req) {
        Long uid = SecurityContext.requireUserId();
        userService.update(uid, req);
        return Result.ok();
    }
}
