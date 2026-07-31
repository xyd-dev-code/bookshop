package com.bookshop.module.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookshop.module.community.entity.QA;
import com.bookshop.module.community.mapper.QAMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QAService {

    private final QAMapper qaMapper;

    public List<QA> list(Long bookId, String keyword) {
        LambdaQueryWrapper<QA> w = new LambdaQueryWrapper<QA>().orderByDesc(QA::getId);
        if (bookId != null) w.eq(QA::getBookId, bookId);
        if (keyword != null && !keyword.isBlank()) w.and(q -> q.like(QA::getTitle, keyword).or().like(QA::getContent, keyword));
        return qaMapper.selectList(w);
    }

    public Long ask(Long userId, Long bookId, String title, String content) {
        QA q = new QA();
        q.setUserId(userId);
        q.setBookId(bookId);
        q.setTitle(title);
        q.setContent(content);
        q.setCreatedAt(LocalDateTime.now());
        qaMapper.insert(q);
        return q.getId();
    }

    public void answer(Long qaId, Long adminId, String answer) {
        QA q = qaMapper.selectById(qaId);
        if (q == null) return;
        q.setAnswer(answer);
        q.setAnsweredBy(adminId);
        q.setAnsweredAt(LocalDateTime.now());
        qaMapper.updateById(q);
    }
}
