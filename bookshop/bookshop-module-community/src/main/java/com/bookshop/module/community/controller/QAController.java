package com.bookshop.module.community.controller;

import com.bookshop.common.result.Result;
import com.bookshop.common.context.SecurityContext;
import com.bookshop.module.community.entity.QA;
import com.bookshop.module.community.service.QAService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/qa")
@RequiredArgsConstructor
public class QAController {

    private final QAService service;

    @GetMapping
    public Result<List<QA>> list(@RequestParam(required = false) Long bookId,
                                 @RequestParam(required = false) String keyword) {
        return Result.ok(service.list(bookId, keyword));
    }

    @PostMapping
    public Result<Long> ask(@RequestBody Map<String, Object> body) {
        Long uid = SecurityContext.requireUserId();
        Long bookId = body.get("bookId") == null ? null : Long.valueOf(String.valueOf(body.get("bookId")));
        String title = String.valueOf(body.get("title"));
        String content = String.valueOf(body.get("content"));
        return Result.ok(service.ask(uid, bookId, title, content));
    }

    @PostMapping("/{id}/answer")
    public Result<Void> answer(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Long uid = SecurityContext.requireUserId();
        service.answer(id, uid, body.get("answer"));
        return Result.ok();
    }
}
