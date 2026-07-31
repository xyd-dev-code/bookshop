package com.bookshop.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.system.entity.Role;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.entity.UserAddress;
import com.bookshop.module.system.mapper.RoleMapper;
import com.bookshop.module.system.mapper.UserAddressMapper;
import com.bookshop.module.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务 — 负责注册、登录校验、刷新、获取用户信息。
 *
 * <p>Refresh token 落地在 Redis(`bookshop:auth:refresh:<jti>` → userId),登出时删除。</p>
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final UserAddressMapper addressMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(String email, String rawPassword, String nickname) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (count != null && count > 0) {
            throw BizException.of(ResultCode.DUPLICATE, "该邮箱已被注册");
        }

        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setNickname(nickname);
        u.setVipLevel(0);
        u.setPoints(0);
        u.setStatus(1);
        u.setAvatar("");
        u.setPhone("");
        userMapper.insert(u);
        return u;
    }

    public User verifyLogin(String email, String rawPassword) {
        User u = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (u == null) {
            throw BizException.of(ResultCode.BAD_CREDENTIALS);
        }
        if (!passwordEncoder.matches(rawPassword, u.getPasswordHash())) {
            throw BizException.of(ResultCode.BAD_CREDENTIALS);
        }
        if (u.getStatus() != null && u.getStatus() == 0) {
            throw BizException.of(ResultCode.USER_DISABLED);
        }
        // 刷新 last_login_at
        u.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(u);
        return u;
    }

    public User getById(Long userId) {
        User u = userMapper.selectById(userId);
        if (u == null) throw BizException.of(ResultCode.NOT_FOUND, "用户不存在");
        return u;
    }

    public List<String> rolesOf(Long userId) {
        return roleMapper.listRoleCodesByUserId(userId);
    }

    public UserAddress getAddress(Long userId, Long addressId) {
        UserAddress a = addressMapper.selectById(addressId);
        if (a == null || !a.getUserId().equals(userId)) {
            throw BizException.of(ResultCode.NOT_FOUND, "地址不存在");
        }
        return a;
    }
}
