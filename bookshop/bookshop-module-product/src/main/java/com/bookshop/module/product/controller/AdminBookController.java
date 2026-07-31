package com.bookshop.module.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookshop.common.result.Result;
import com.bookshop.module.product.dto.*;
import com.bookshop.module.product.service.BookService;
import com.bookshop.module.product.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "10. 后台-图书管理")
@RestController
@RequestMapping("/admin/books")
@RequiredArgsConstructor
public class AdminBookController {

    private final BookService bookService;
    private final CategoryService categoryService;

    @Operation(summary = "分页图书")
    @GetMapping
    public Result<Page<BookResp>> page(@RequestParam(defaultValue = "1") long pageNum,
                                       @RequestParam(defaultValue = "10") long pageSize,
                                       @RequestParam(required = false) String keyword) {
        return Result.ok(bookService.adminPage(pageNum, pageSize, keyword));
    }

    @Operation(summary = "图书详情")
    @GetMapping("/{id}")
    public Result<BookResp> detail(@PathVariable Long id) {
        return Result.ok(bookService.adminDetail(id));
    }

    @Operation(summary = "新增图书(含 SKU)")
    @PostMapping
    public Result<BookResp> create(@Valid @RequestBody BookSaveReq req) {
        return Result.ok(bookService.create(req));
    }

    @Operation(summary = "修改图书")
    @PatchMapping("/{id}")
    public Result<BookResp> update(@PathVariable Long id, @Valid @RequestBody BookSaveReq req) {
        return Result.ok(bookService.update(id, req));
    }

    @Operation(summary = "下架")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return Result.ok();
    }

    @Operation(summary = "新增 SKU")
    @PostMapping("/{id}/skus")
    public Result<Void> addSku(@PathVariable Long id, @Valid @RequestBody BookSkuSaveReq req) {
        bookService.addSku(id, req);
        return Result.ok();
    }

    @Operation(summary = "修改 SKU")
    @PatchMapping("/{id}/skus/{skuId}")
    public Result<Void> updateSku(@PathVariable Long id, @PathVariable Long skuId, @Valid @RequestBody BookSkuSaveReq req) {
        bookService.updateSku(id, skuId, req);
        return Result.ok();
    }

    @Operation(summary = "删除 SKU")
    @DeleteMapping("/{id}/skus/{skuId}")
    public Result<Void> deleteSku(@PathVariable Long id, @PathVariable Long skuId) {
        bookService.deleteSku(id, skuId);
        return Result.ok();
    }

    @Operation(summary = "推送 ES 索引")
    @PostMapping("/{id}/reindex")
    public Result<Void> reindex(@PathVariable Long id) {
        bookService.reindex(id);
        return Result.ok();
    }

    @Operation(summary = "分类树")
    @GetMapping("/categories/tree")
    public Result<List<CategoryResp>> tree() {
        return Result.ok(categoryService.tree());
    }

    @Operation(summary = "新增分类")
    @PostMapping("/categories")
    public Result<Long> createCategory(@Valid @RequestBody CategorySaveReq req) {
        return Result.ok(categoryService.create(req));
    }
}
