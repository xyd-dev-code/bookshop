package com.bookshop.module.marketing.controller;

import com.bookshop.common.result.Result;
import com.bookshop.common.context.SecurityContext;
import com.bookshop.module.marketing.dto.CouponResp;
import com.bookshop.module.marketing.entity.UserCoupon;
import com.bookshop.module.marketing.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    public Result<List<CouponResp>> list() {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(couponService.list(uid));
    }

    @PostMapping("/{id}/claim")
    public Result<Long> claim(@PathVariable Long id) {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(couponService.claim(uid, id));
    }

    @GetMapping("/mine")
    public Result<List<UserCoupon>> mine(@RequestParam(required = false) Integer status) {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(couponService.myCoupons(uid, status));
    }

    @PostMapping("/preview")
    public Result<Map<String, Object>> preview(@RequestParam(required = false) Long userCouponId, @RequestParam java.math.BigDecimal total) {
        Long uid = SecurityContext.requireUserId();
        java.math.BigDecimal off = couponService.applyCoupon(total, userCouponId, uid);
        return Result.ok(Map.of("off", off, "payAmount", total.subtract(off)));
    }
}
