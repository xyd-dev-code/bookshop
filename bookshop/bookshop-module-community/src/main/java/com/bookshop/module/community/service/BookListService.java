package com.bookshop.module.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookshop.module.community.entity.BookList;
import com.bookshop.module.community.mapper.BookListMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookListService {

    private final BookListMapper mapper;

    public List<BookList> listPublic() {
        return mapper.selectList(new LambdaQueryWrapper<BookList>()
                .eq(BookList::getIsPublic, 1)
                .orderByDesc(BookList::getId));
    }

    public List<BookList> listMine(Long userId) {
        return mapper.selectList(new LambdaQueryWrapper<BookList>()
                .eq(BookList::getUserId, userId)
                .orderByDesc(BookList::getId));
    }

    public Long create(Long userId, String title, String desc, List<Long> bookIds, Boolean isPublic) {
        BookList bl = new BookList();
        bl.setUserId(userId);
        bl.setTitle(title);
        bl.setDescription(desc);
        bl.setBooks(bookIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        bl.setIsPublic(isPublic ? 1 : 0);
        bl.setCreatedAt(LocalDateTime.now());
        mapper.insert(bl);
        return bl.getId();
    }

    public List<Long> parseBooks(BookList bl) {
        if (bl.getBooks() == null || bl.getBooks().isBlank()) return List.of();
        return Arrays.stream(bl.getBooks().split(","))
                .filter(s -> !s.isBlank()).map(Long::valueOf).toList();
    }
}
