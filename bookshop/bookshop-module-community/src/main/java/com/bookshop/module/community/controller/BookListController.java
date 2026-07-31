package com.bookshop.module.community.controller;

import com.bookshop.common.result.Result;
import com.bookshop.common.context.SecurityContext;
import com.bookshop.module.community.entity.BookList;
import com.bookshop.module.community.service.BookListService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/book-lists")
@RequiredArgsConstructor
public class BookListController {

    private final BookListService service;

    @GetMapping
    public Result<List<BookList>> publicList() {
        return Result.ok(service.listPublic());
    }

    @GetMapping("/mine")
    public Result<List<BookList>> mine() {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(service.listMine(uid));
    }

    @PostMapping
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        Long uid = SecurityContext.requireUserId();
        String title = String.valueOf(body.get("title"));
        String desc = String.valueOf(body.getOrDefault("description", ""));
        List<Integer> raw = (List<Integer>) body.get("bookIds");
        List<Long> ids = raw.stream().map(Integer::longValue).toList();
        Boolean isPublic = Boolean.valueOf(String.valueOf(body.getOrDefault("isPublic", true)));
        return Result.ok(service.create(uid, title, desc, ids, isPublic));
    }
}
