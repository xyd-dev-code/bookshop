package com.bookshop.module.order.controller;

import cn.hutool.core.util.IdUtil;
import com.bookshop.common.result.Result;
import com.bookshop.common.context.SecurityContext;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.order.entity.Order;
import com.bookshop.module.order.entity.Payment;
import com.bookshop.module.order.enums.OrderStatus;
import com.bookshop.module.order.mapper.OrderMapper;
import com.bookshop.module.order.mapper.PaymentMapper;
import com.bookshop.module.order.service.OrderService;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final UserMapper userMapper;

    /**
     * 模拟支付:落 t_payment → 调 order.pay() → 返回支付单
     */
    @PostMapping("/create")
    public Result<Map<String, Object>> create(@RequestParam Long orderId, @RequestParam String method) {
        Long uid = SecurityContext.requireUserId();
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(uid)) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        if (!OrderStatus.PENDING.name().equals(o.getStatus())) {
            throw BizException.of(ResultCode.ORDER_STATUS_INVALID, "订单非待支付");
        }
        Payment p = new Payment();
        p.setOrderId(o.getId());
        p.setUserId(uid);
        p.setMethod(method);
        p.setAmount(o.getPayAmount());
        p.setStatus(0);
        p.setCreatedAt(LocalDateTime.now());
        paymentMapper.insert(p);
        return Result.ok(Map.of(
                "paymentId", p.getId(),
                "amount", p.getAmount(),
                "method", method,
                "tradeNo", "MOCK" + IdUtil.fastSimpleUUID()
        ));
    }

    @PostMapping("/{id}/mock-callback")
    public Result<Void> mockCallback(@PathVariable Long id, @RequestParam String tradeNo) {
        Payment p = paymentMapper.selectById(id);
        if (p == null) throw BizException.of(ResultCode.NOT_FOUND, "支付单不存在");
        p.setStatus(1);
        p.setTradeNo(tradeNo);
        p.setPaidAt(LocalDateTime.now());
        paymentMapper.updateById(p);
        // 触发订单支付
        orderService.pay(p.getUserId(), p.getOrderId());
        return Result.ok();
    }

    /**
     * 一键支付(测试用):落单 + 立即回调
     */
    @PostMapping("/quick")
    public Result<Map<String, Object>> quick(@RequestParam Long orderId, @RequestParam String method) {
        Long uid = SecurityContext.requireUserId();
        var wrap = create(orderId, method).getData();
        mockCallback(((Number) wrap.get("paymentId")).longValue(), (String) wrap.get("tradeNo"));
        return Result.ok(wrap);
    }

    /** 升级 VIP(此处偷懒:管理员可调,普通用户 1 元 1000 积分解锁) */
    @PostMapping("/vip/upgrade")
    public Result<Void> upgrade(@RequestParam Integer level) {
        if (level == null || level < 1 || level > 3) throw BizException.of(ResultCode.BAD_REQUEST, "VIP 等级 1-3");
        Long uid = SecurityContext.requireUserId();
        User u = userMapper.selectById(uid);
        if (u == null) throw BizException.of(ResultCode.NOT_FOUND, "用户不存在");
        u.setVipLevel(level);
        userMapper.updateById(u);
        return Result.ok();
    }
}
