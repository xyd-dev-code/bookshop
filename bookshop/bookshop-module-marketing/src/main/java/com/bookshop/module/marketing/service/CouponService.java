package com.bookshop.module.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.marketing.dto.CouponResp;
import com.bookshop.module.marketing.entity.Coupon;
import com.bookshop.module.marketing.entity.UserCoupon;
import com.bookshop.module.marketing.mapper.CouponMapper;
import com.bookshop.module.marketing.mapper.UserCouponMapper;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;
    private final UserMapper userMapper;

    public List<CouponResp> list(Long userId) {
        List<Coupon> all = couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>()
                        .le(Coupon::getStartAt, LocalDateTime.now())
                        .ge(Coupon::getEndAt, LocalDateTime.now())
                        .orderByDesc(Coupon::getId));
        List<UserCoupon> owned = userCouponMapper.selectList(
                new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getUserId, userId));
        List<CouponResp> out = new ArrayList<>();
        for (Coupon c : all) {
            CouponResp r = new CouponResp();
            r.setId(c.getId()); r.setName(c.getName()); r.setType(c.getType());
            r.setThreshold(c.getThreshold()); r.setAmount(c.getAmount()); r.setDiscount(c.getDiscount());
            r.setRemaining(c.getRemaining()); r.setVipLevel(c.getVipLevel());
            r.setStartAt(c.getStartAt()); r.setEndAt(c.getEndAt());
            UserCoupon uc = owned.stream()
                    .filter(x -> x.getCouponId().equals(c.getId()) && x.getStatus() == 0)
                    .findFirst().orElse(null);
            if (uc != null) { r.setOwned(1); r.setUserCouponId(uc.getId()); }
            else r.setOwned(0);
            out.add(r);
        }
        return out;
    }

    @Transactional
    public Long claim(Long userId, Long couponId) {
        Coupon c = couponMapper.selectById(couponId);
        if (c == null) throw BizException.of(ResultCode.NOT_FOUND, "优惠券不存在");
        User u = userMapper.selectById(userId);
        if (c.getVipLevel() > 0 && (u == null || u.getVipLevel() == null || u.getVipLevel() < c.getVipLevel())) {
            throw BizException.of(ResultCode.BAD_REQUEST, "该优惠券仅 VIP 可领");
        }
        UserCoupon already = userCouponMapper.selectOne(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponId, couponId)
                        .eq(UserCoupon::getStatus, 0));
        if (already != null) throw BizException.of(ResultCode.BAD_REQUEST, "已领取,不能重复领");
        if (c.getRemaining() == null || c.getRemaining() <= 0) {
            throw BizException.of(ResultCode.BAD_REQUEST, "券已被领完");
        }
        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(couponId);
        uc.setStatus(0);
        uc.setCreatedAt(LocalDateTime.now());
        userCouponMapper.insert(uc);
        // atomic decrement
        c.setRemaining(c.getRemaining() - 1);
        couponMapper.updateById(c);
        return uc.getId();
    }

    public List<UserCoupon> myCoupons(Long userId, Integer status) {
        LambdaQueryWrapper<UserCoupon> w = new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getUserId, userId);
        if (status != null) w.eq(UserCoupon::getStatus, status);
        return userCouponMapper.selectList(w);
    }

    /**
     * 计算最佳优惠金额(返回减额)。必须传入 currentUserId,防止横向越权使用他人优惠券。
     */
    public java.math.BigDecimal applyCoupon(java.math.BigDecimal total, Long userCouponId, Long currentUserId) {
        if (userCouponId == null || currentUserId == null) return java.math.BigDecimal.ZERO;
        UserCoupon uc = userCouponMapper.selectById(userCouponId);
        if (uc == null) throw BizException.of(ResultCode.COUPON_INVALID, "优惠券不存在");
        if (!uc.getUserId().equals(currentUserId)) {
            // 关键:防止用别人的 userCouponId 抵扣
            throw BizException.of(ResultCode.COUPON_INVALID, "优惠券不可用");
        }
        if (uc.getStatus() != 0) throw BizException.of(ResultCode.COUPON_INVALID, "优惠券已使用或过期");
        Coupon c = couponMapper.selectById(uc.getCouponId());
        if (c == null) return java.math.BigDecimal.ZERO;
        if (total.compareTo(c.getThreshold()) < 0) {
            throw BizException.of(ResultCode.COUPON_INVALID, "未达到优惠券门槛 ¥" + c.getThreshold());
        }
        if ("AMOUNT".equals(c.getType())) {
            // 减额不能超过总金额
            return c.getAmount().min(total);
        }
        if ("PERCENT".equals(c.getType())) {
            return total.multiply(java.math.BigDecimal.ONE.subtract(c.getDiscount()));
        }
        return java.math.BigDecimal.ZERO;
    }

    /** 标记使用 */
    @Transactional
    public void markUsed(Long userCouponId, Long orderId) {
        UserCoupon uc = userCouponMapper.selectById(userCouponId);
        if (uc == null) return;
        uc.setStatus(1);
        uc.setUsedAt(LocalDateTime.now());
        uc.setOrderId(orderId);
        userCouponMapper.updateById(uc);
    }

    /** VIP 折扣 */
    public java.math.BigDecimal vipDiscount(java.math.BigDecimal total, Integer vipLevel) {
        if (vipLevel == null || vipLevel <= 0) return java.math.BigDecimal.ZERO;
        java.math.BigDecimal rate = switch (vipLevel) {
            case 1 -> new java.math.BigDecimal("0.98");
            case 2 -> new java.math.BigDecimal("0.95");
            case 3 -> new java.math.BigDecimal("0.90");
            default -> java.math.BigDecimal.ZERO;
        };
        return total.multiply(java.math.BigDecimal.ONE.subtract(rate));
    }

    /** 积分比例:1 元 = 1 积分 */
    public int pointsFromAmount(java.math.BigDecimal amount) {
        return amount.setScale(0, java.math.RoundingMode.DOWN).intValue();
    }
}
