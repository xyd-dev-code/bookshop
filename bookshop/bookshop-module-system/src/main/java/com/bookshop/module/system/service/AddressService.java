package com.bookshop.module.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.system.dto.AddressReq;
import com.bookshop.module.system.entity.UserAddress;
import com.bookshop.module.system.mapper.UserAddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final UserAddressMapper mapper;

    public List<UserAddress> listByUser(Long userId) {
        return mapper.selectList(
                new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .orderByDesc(UserAddress::getIsDefault)
                        .orderByDesc(UserAddress::getId));
    }

    @Transactional
    public UserAddress create(Long userId, AddressReq req) {
        UserAddress a = new UserAddress();
        a.setUserId(userId);
        a.setReceiverName(req.getReceiverName());
        a.setReceiverPhone(req.getReceiverPhone());
        a.setProvince(req.getProvince());
        a.setCity(req.getCity());
        a.setDistrict(req.getDistrict());
        a.setDetail(req.getDetail());
        a.setIsDefault(req.getIsDefault() != null && req.getIsDefault() == 1 ? 1 : 0);
        if (a.getIsDefault() == 1) clearDefault(userId);
        mapper.insert(a);
        return a;
    }

    @Transactional
    public UserAddress update(Long userId, Long id, AddressReq req) {
        UserAddress old = mustOwn(userId, id);
        old.setReceiverName(req.getReceiverName());
        old.setReceiverPhone(req.getReceiverPhone());
        old.setProvince(req.getProvince());
        old.setCity(req.getCity());
        old.setDistrict(req.getDistrict());
        old.setDetail(req.getDetail());
        Integer def = req.getIsDefault() != null && req.getIsDefault() == 1 ? 1 : 0;
        old.setIsDefault(def);
        if (def == 1) clearDefault(userId);
        mapper.updateById(old);
        return old;
    }

    @Transactional
    public void delete(Long userId, Long id) {
        UserAddress old = mustOwn(userId, id);
        mapper.deleteById(old.getId());
    }

    @Transactional
    public void setDefault(Long userId, Long id) {
        UserAddress old = mustOwn(userId, id);
        clearDefault(userId);
        old.setIsDefault(1);
        mapper.updateById(old);
    }

    private UserAddress mustOwn(Long userId, Long id) {
        UserAddress a = mapper.selectById(id);
        if (a == null || !a.getUserId().equals(userId)) {
            throw BizException.of(ResultCode.NOT_FOUND, "地址不存在");
        }
        return a;
    }

    private void clearDefault(Long userId) {
        mapper.update(null, new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, 1)
                .set(UserAddress::getIsDefault, 0));
    }
}
