package com.bookshop.module.product.controller;

import com.bookshop.common.result.Result;
import com.bookshop.module.product.dto.CategoryResp;
import com.bookshop.module.product.dto.CategorySaveReq;
import com.bookshop.module.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public Result<List<CategoryResp>> tree() {
        return Result.ok(categoryService.tree());
    }

    @PostMapping
    public Result<Long> create(@RequestBody CategorySaveReq req) {
        return Result.ok(categoryService.create(req));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody CategorySaveReq req) {
        categoryService.update(id, req);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.ok();
    }
}
