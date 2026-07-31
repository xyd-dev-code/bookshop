package com.bookshop.module.order.controller;

import com.bookshop.common.context.SecurityContext;
import com.bookshop.common.result.Result;
import com.bookshop.module.order.dto.CartAddReq;
import com.bookshop.module.order.dto.CartPatchReq;
import com.bookshop.module.order.service.CartService;
import com.bookshop.module.product.entity.BookSku;
import com.bookshop.module.product.mapper.BookSkuMapper;
import com.bookshop.module.product.mapper.BookMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "20. 前台-购物车")
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final BookSkuMapper skuMapper;
    private final BookMapper bookMapper;

    @Operation(summary = "购物车列表")
    @GetMapping
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(cartService.list());
    }

    @Operation(summary = "加入购物车")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody CartAddReq req) {
        SecurityContext.requireUserId();
        BookSku sku = skuMapper.selectById(req.getSkuId());
        if (sku == null) throw new com.bookshop.common.exception.BizException(com.bookshop.common.result.ResultCode.NOT_FOUND, "SKU 不存在");
        var b = bookMapper.selectById(sku.getBookId());
        Map<String, Object> meta = new HashMap<>();
        meta.put("bookId", b.getId());
        meta.put("title", b.getTitle());
        meta.put("cover", b.getCover());
        meta.put("binding", sku.getBinding());
        meta.put("price", sku.getPrice());
        meta.put("stockNum", sku.getStockNum());
        cartService.upsert(req.getSkuId(), req.getQty() == null || req.getQty() <= 0 ? 1 : req.getQty(), true, meta);
        return Result.ok();
    }

    @Operation(summary = "修改购物车项")
    @PatchMapping("/{skuId}")
    public Result<Void> patch(@PathVariable Long skuId, @RequestBody CartPatchReq req) {
        BookSku sku = skuMapper.selectById(skuId);
        if (sku == null) throw new com.bookshop.common.exception.BizException(com.bookshop.common.result.ResultCode.NOT_FOUND);
        var b = bookMapper.selectById(sku.getBookId());
        int newQty = req.getQty() == null ? 1 : Math.max(req.getQty(), 1);
        Boolean checked = req.getChecked() == null ? true : req.getChecked();
        Map<String, Object> meta = new HashMap<>();
        meta.put("bookId", b.getId());
        meta.put("title", b.getTitle());
        meta.put("cover", b.getCover());
        meta.put("binding", sku.getBinding());
        meta.put("price", sku.getPrice());
        meta.put("stockNum", sku.getStockNum());
        cartService.upsert(skuId, newQty, checked, meta);
        return Result.ok();
    }

    @Operation(summary = "删除购物车项")
    @DeleteMapping("/{skuId}")
    public Result<Void> remove(@PathVariable Long skuId) {
        cartService.remove(skuId);
        return Result.ok();
    }
}
