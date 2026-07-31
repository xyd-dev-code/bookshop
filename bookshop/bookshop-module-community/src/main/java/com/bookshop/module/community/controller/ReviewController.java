package com.bookshop.module.community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookshop.common.result.Result;
import com.bookshop.common.context.SecurityContext;
import com.bookshop.module.community.entity.Review;
import com.bookshop.module.community.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService service;

    @GetMapping("/book/{bookId}")
    public Result<Map<String, Object>> byBook(@PathVariable Long bookId,
                                              @RequestParam(defaultValue = "1") int pageNo,
                                              @RequestParam(defaultValue = "10") int pageSize) {
        IPage<Review> p = service.pageByBook(bookId, pageNo, pageSize);
        return Result.ok(Map.of("list", p.getRecords(), "total", p.getTotal()));
    }

    @GetMapping("/latest")
    public Result<List<Review>> latest(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(service.latest(limit));
    }

    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        Long uid = SecurityContext.requireUserId();
        Long bookId = Long.valueOf(String.valueOf(body.get("bookId")));
        Integer rating = Integer.valueOf(String.valueOf(body.get("rating")));
        String content = String.valueOf(body.get("content"));
        return Result.ok(service.create(uid, bookId, rating, content));
    }
}
