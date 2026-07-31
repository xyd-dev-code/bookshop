package com.bookshop.module.order.controller;

import com.bookshop.common.context.SecurityContext;
import com.bookshop.common.result.Result;
import com.bookshop.module.order.dto.OrderCreateReq;
import com.bookshop.module.order.dto.OrderResp;
import com.bookshop.module.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "21. 前台-订单")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单(从购物车)")
    @PostMapping
    public Result<OrderResp> create(@Valid @RequestBody OrderCreateReq req) {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(orderService.create(uid, req));
    }

    @Operation(summary = "我的订单列表")
    @GetMapping
    public Result<List<OrderResp>> list() {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(orderService.list(uid));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderResp> detail(@PathVariable Long id) {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(orderService.detail(id, uid));
    }

    @Operation(summary = "模拟支付(阶段 4 用)")
    @PostMapping("/{id}/pay")
    public Result<OrderResp> pay(@PathVariable Long id) {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(orderService.pay(uid, id));
    }

    @Operation(summary = "取消未支付订单")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        Long uid = SecurityContext.requireUserId();
        orderService.cancel(uid, id);
        return Result.ok();
    }

    @Operation(summary = "确认收货")
    @PostMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        Long uid = SecurityContext.requireUserId();
        orderService.userConfirm(uid, id);
        return Result.ok();
    }

    @Operation(summary = "申请退款(订单已付款可退)")
    @PostMapping("/{id}/refund")
    public Result<Void> refund(@PathVariable Long id, @RequestParam String reason) {
        Long uid = SecurityContext.requireUserId();
        orderService.requestRefund(uid, id, reason);
        return Result.ok();
    }

    @Operation(summary = "查看物流")
    @GetMapping("/{id}/logistics")
    public Result<java.util.Map<String, String>> logistics(@PathVariable Long id) {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(orderService.logistics(uid, id));
    }
}
