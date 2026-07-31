package com.bookshop.module.product.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class PageResult<T> {
    private long total;
    private int pageNum;
    private int pageSize;
    private List<T> records;
    private List<Map<String, String>> highlights;
}

@Service
public class BookQueryService {

    @Autowired(required = false)
    private ElasticsearchClient es;
    private final BookSearchService bookSearchService;
    private final com.bookshop.module.product.mapper.BookMapper bookMapper;

    public BookQueryService(BookSearchService bookSearchService,
                            com.bookshop.module.product.mapper.BookMapper bookMapper) {
        this.bookSearchService = bookSearchService;
        this.bookMapper = bookMapper;
    }

    public PageResult<BookDoc> search(String keyword, Long categoryId,
                                       BigDecimal priceMin, BigDecimal priceMax,
                                       BigDecimal ratingMin,
                                       int pageNum, int pageSize) {
        if (es == null) return fallback(keyword, categoryId, pageNum, pageSize);
        try {
            // 分类展开
            List<Long> chain = null;
            if (categoryId != null) chain = bookMapper.listCategoryIds(categoryId);
            final List<Long> chainRef = chain;

            var resp = es.search(s -> s
                    .index(BookIndexBootstrap.INDEX)
                    .from((pageNum - 1) * pageSize)
                    .size(pageSize)
                    .query(bookSearchService.buildSearchQuery(keyword, categoryId, priceMin, priceMax, ratingMin, chainRef))
                    .sort(so -> so.score(sc -> sc.order(co.elastic.clients.elasticsearch._types.SortOrder.Desc)))
                    .highlight(h -> h
                            .fields("title", hf -> hf.numberOfFragments(0))
                            .fields("authors", hf -> hf.numberOfFragments(0))),
                    BookDoc.class);

            List<BookDoc> list = resp.hits().hits().stream()
                    .map(h -> {
                        BookDoc d = h.source();
                        if (h.highlight() != null && !h.highlight().isEmpty() && d != null) {
                            d.setTitle(highlightFirst(h.highlight().get("title"), d.getTitle()));
                            d.setAuthors(highlightFirst(h.highlight().get("authors"), d.getAuthors()));
                        }
                        return d;
                    })
                    .toList();

            long total = resp.hits().total() != null ? resp.hits().total().value() : 0L;
            return PageResult.<BookDoc>builder()
                    .total(total).pageNum(pageNum).pageSize(pageSize)
                    .records(new ArrayList<>(list)).build();
        } catch (Exception e) {
            // ES 不可用时降级:直接走 MySQL
            return fallback(keyword, categoryId, pageNum, pageSize);
        }
    }

    private PageResult<BookDoc> fallback(String keyword, Long categoryId, int pageNum, int pageSize) {
        var qw = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.bookshop.module.product.entity.Book>();
        qw.eq(com.bookshop.module.product.entity.Book::getStatus, 1);
        if (keyword != null && !keyword.isBlank()) {
            qw.and(w -> w.like(com.bookshop.module.product.entity.Book::getTitle, keyword)
                    .or().like(com.bookshop.module.product.entity.Book::getAuthors, keyword));
        }
        if (categoryId != null) {
            List<Long> ids = bookMapper.listCategoryIds(categoryId);
            qw.in(com.bookshop.module.product.entity.Book::getCategoryId, ids == null || ids.isEmpty() ? List.of(-1L) : ids);
        }
        var page = bookMapper.selectPage(com.baomidou.mybatisplus.extension.plugins.pagination.Page.of(pageNum, pageSize), qw);
        List<BookDoc> docs = page.getRecords().stream().map(b -> BookDoc.builder()
                .id(b.getId()).title(b.getTitle()).authors(b.getAuthors()).publisher(b.getPublisher())
                .isbn(b.getIsbn()).cover(b.getCover()).description(b.getDescription())
                .categoryId(b.getCategoryId()).rating(b.getRating()).sales(b.getSales())
                .status(b.getStatus()).build()).toList();
        return PageResult.<BookDoc>builder()
                .total(page.getTotal()).pageNum(pageNum).pageSize(pageSize).records(new ArrayList<>(docs)).build();
    }

    private String highlightFirst(java.util.List<String> list, String fallback) {
        return (list == null || list.isEmpty()) ? fallback : list.get(0);
    }
}
