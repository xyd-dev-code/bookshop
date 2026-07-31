package com.bookshop.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.system.dto.UpdateUserReq;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    public User get(Long id) {
        User u = userMapper.selectById(id);
        if (u == null) throw BizException.of(ResultCode.NOT_FOUND, "用户不存在");
        return u;
    }

    public void update(Long id, UpdateUserReq req) {
        User u = new User();
        u.setId(id);
        boolean changed = false;
        if (req.getNickname() != null && !req.getNickname().isBlank()) {
            u.setNickname(req.getNickname());
            changed = true;
        }
        if (req.getAvatar() != null) {
            u.setAvatar(req.getAvatar());
            changed = true;
        }
        if (req.getPhone() != null) {
            u.setPhone(req.getPhone());
            changed = true;
        }
        if (!changed) {
            throw BizException.of(ResultCode.BAD_REQUEST, "没有可修改的字段");
        }
        userMapper.updateById(u);
    }

    @org.springframework.transaction.annotation.Transactional
    public void toggleStatus(Long id) {
        User u = userMapper.selectById(id);
        if (u == null) throw BizException.of(ResultCode.NOT_FOUND, "用户不存在");
        int next = (u.getStatus() == null || u.getStatus() == 1) ? 0 : 1;
        userMapper.updateById(new User() {{
            setId(id);
            setStatus(next);
        }});
    }
}
