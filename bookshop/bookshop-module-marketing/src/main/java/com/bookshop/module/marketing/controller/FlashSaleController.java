package com.bookshop.module.marketing.controller;

import com.bookshop.common.result.Result;
import com.bookshop.module.marketing.entity.FlashSale;
import com.bookshop.module.marketing.service.FlashSaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/flash-sale")
@RequiredArgsConstructor
public class FlashSaleController {

    private final FlashSaleService service;

    @GetMapping
    public Result<List<FlashSale>> active() {
        return Result.ok(service.listActive());
    }

    @PostMapping("/{id}/acquire")
    public Result<Boolean> acquire(@PathVariable Long id) {
        Long uid = com.bookshop.common.context.SecurityContext.requireUserId();
        return Result.ok(service.tryAcquire(id, uid));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<FlashSale> create(@RequestBody FlashSale fs) {
        return Result.ok(service.create(fs));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<FlashSale>> listAll() {
        return Result.ok(service.listAll());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok();
    }
}
