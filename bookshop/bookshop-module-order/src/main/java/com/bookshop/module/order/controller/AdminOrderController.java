package com.bookshop.module.order.controller;

import com.bookshop.common.result.Result;
import com.bookshop.module.order.dto.OrderResp;
import com.bookshop.module.order.enums.OrderStatus;
import com.bookshop.module.order.service.OrderService;
import com.bookshop.common.context.SecurityContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final OrderService orderService;

    @GetMapping
    public Result<List<OrderResp>> list(@RequestParam(required = false) String status,
                                        @RequestParam(required = false) String orderNo) {
        SecurityContext.requireAdmin();
        return Result.ok(orderService.adminList(status, orderNo));
    }

    @GetMapping("/{id}")
    public Result<OrderResp> detail(@PathVariable Long id) {
        SecurityContext.requireAdmin();
        return Result.ok(orderService.adminDetail(id));
    }

    @PostMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id, @RequestParam String carrier, @RequestParam String trackingNo) {
        SecurityContext.requireAdmin();
        orderService.ship(id, carrier, trackingNo);
        return Result.ok();
    }

    @PostMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        SecurityContext.requireAdmin();
        orderService.complete(id);
        return Result.ok();
    }

    @PostMapping("/{id}/refund/approve")
    public Result<Void> approveRefund(@PathVariable Long id) {
        SecurityContext.requireAdmin();
        orderService.approveRefund(id);
        return Result.ok();
    }

    @PostMapping("/{id}/refund/reject")
    public Result<Void> rejectRefund(@PathVariable Long id, @RequestParam(required = false) String reason) {
        SecurityContext.requireAdmin();
        orderService.rejectRefund(id, reason);
        return Result.ok();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        SecurityContext.requireAdmin();
        orderService.adminCancel(id);
        return Result.ok();
    }
}
