package com.bookshop.module.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.community.entity.Review;
import com.bookshop.module.community.mapper.ReviewMapper;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;
    private final UserMapper userMapper;

    public IPage<Review> pageByBook(Long bookId, int pageNo, int pageSize) {
        IPage<Review> p = reviewMapper.pageByBook(new Page<>(pageNo, pageSize), bookId);
        if (!p.getRecords().isEmpty()) {
            List<Long> userIds = p.getRecords().stream().map(Review::getUserId).distinct().toList();
            Map<Long, String> nickMap = new HashMap<>();
            for (User u : userMapper.selectBatchIds(userIds)) nickMap.put(u.getId(), u.getNickname());
            p.getRecords().forEach(r -> r.setNickname(nickMap.get(r.getUserId())));
        }
        return p;
    }

    public List<Review> latest(int limit) {
        List<Review> list = reviewMapper.latest(limit);
        if (!list.isEmpty()) {
            List<Long> userIds = list.stream().map(Review::getUserId).distinct().toList();
            Map<Long, String> nickMap = new HashMap<>();
            for (User u : userMapper.selectBatchIds(userIds)) nickMap.put(u.getId(), u.getNickname());
            list.forEach(r -> r.setNickname(nickMap.get(r.getUserId())));
        }
        return list;
    }

    public Long create(Long userId, Long bookId, Integer rating, String content) {
        if (rating == null || rating < 1 || rating > 5) throw BizException.of(ResultCode.BAD_REQUEST, "评分 1-5");
        Review r = new Review();
        r.setUserId(userId);
        r.setBookId(bookId);
        r.setRating(rating);
        r.setContent(content);
        r.setCreatedAt(LocalDateTime.now());
        reviewMapper.insert(r);
        return r.getId();
    }
}
