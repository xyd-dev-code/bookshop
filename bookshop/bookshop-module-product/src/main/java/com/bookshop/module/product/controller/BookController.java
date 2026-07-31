package com.bookshop.module.product.controller;

import com.bookshop.common.result.Result;
import com.bookshop.module.product.dto.BookResp;
import com.bookshop.module.product.dto.CategoryResp;
import com.bookshop.module.product.search.BookQueryService;
import com.bookshop.module.product.service.BookService;
import com.bookshop.module.product.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "11. 前台-图书")
@RestController
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final CategoryService categoryService;
    private final BookQueryService queryService;

    @Operation(summary = "图书详情")
    @GetMapping("/books/{id}")
    public Result<BookResp> detail(@PathVariable Long id) {
        return Result.ok(bookService.frontDetail(id));
    }

    @Operation(summary = "ES 搜索(可选分类/价格/评分)")
    @GetMapping("/books/search")
    public Result<Object> search(@RequestParam(required = false) String q,
                                  @RequestParam(required = false) Long categoryId,
                                  @RequestParam(required = false) BigDecimal priceMin,
                                  @RequestParam(required = false) BigDecimal priceMax,
                                  @RequestParam(required = false) BigDecimal ratingMin,
                                  @RequestParam(defaultValue = "1") int pageNum,
                                  @RequestParam(defaultValue = "12") int pageSize) {
        return Result.ok(queryService.search(q, categoryId, priceMin, priceMax, ratingMin, pageNum, pageSize));
    }

    @Operation(summary = "猜你喜欢(按销量取 top N)")
    @GetMapping("/books/recommend")
    public Result<List<BookResp>> recommend(@RequestParam(defaultValue = "6") int limit) {
        return Result.ok(bookService.recommend(limit));
    }

    @Operation(summary = "分类树")
    @GetMapping("/categories")
    public Result<List<CategoryResp>> categories() {
        return Result.ok(categoryService.tree());
    }
}
