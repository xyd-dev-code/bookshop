package com.bookshop.module.product.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookshop.module.product.entity.Book;
import com.bookshop.module.product.entity.BookSku;
import com.bookshop.module.product.entity.Category;
import com.bookshop.module.product.mapper.BookMapper;
import com.bookshop.module.product.mapper.BookSkuMapper;
import com.bookshop.module.product.mapper.CategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 把 MySQL 的图书数据投影到 ES 索引。失败不阻断事务。
 */
@Slf4j
@Service
public class BookSearchService {

    @Autowired(required = false)
    private ElasticsearchClient es;
    private final BookMapper bookMapper;
    private final BookSkuMapper skuMapper;
    private final CategoryMapper categoryMapper;

    public BookSearchService(BookMapper bookMapper, BookSkuMapper skuMapper, CategoryMapper categoryMapper) {
        this.bookMapper = bookMapper;
        this.skuMapper = skuMapper;
        this.categoryMapper = categoryMapper;
    }

    @Async
    public void upsert(Long bookId) {
        if (es == null) return;
        try {
            Book b = bookMapper.selectById(bookId);
            if (b == null) { delete(bookId); return; }
            List<BookSku> skus = skuMapper.listByBook(bookId);
            BigDecimal min = null, max = null;
            for (BookSku s : skus) {
                if (s.getPrice() == null) continue;
                if (min == null || s.getPrice().compareTo(min) < 0) min = s.getPrice();
                if (max == null || s.getPrice().compareTo(max) > 0) max = s.getPrice();
            }
            List<Long> chain = new ArrayList<>();
            chain.add(b.getCategoryId());
            Category c = b.getCategoryId() != null ? categoryMapper.selectById(b.getCategoryId()) : null;
            while (c != null && c.getParentId() != null && c.getParentId() != 0) {
                chain.add(c.getParentId());
                c = categoryMapper.selectById(c.getParentId());
            }

            BookDoc doc = BookDoc.builder()
                    .id(b.getId()).isbn(b.getIsbn())
                    .title(b.getTitle()).authors(b.getAuthors()).publisher(b.getPublisher())
                    .cover(b.getCover()).description(b.getDescription())
                    .categoryId(b.getCategoryId())
                    .categoryChain(chain)
                    .rating(b.getRating()).sales(b.getSales())
                    .minPrice(min == null ? BigDecimal.ZERO : min)
                    .maxPrice(max == null ? BigDecimal.ZERO : max)
                    .status(b.getStatus())
                    .build();
            es.index(i -> i.index(BookIndexBootstrap.INDEX).id(String.valueOf(b.getId())).document(doc));
        } catch (Exception e) {
            log.warn("[ES] upsert book {} fail: {}", bookId, e.getMessage());
        }
    }

    @Async
    public void delete(Long bookId) {
        if (es == null) return;
        try {
            es.delete(d -> d.index(BookIndexBootstrap.INDEX).id(String.valueOf(bookId)));
        } catch (Exception e) {
            log.warn("[ES] delete book {} fail: {}", bookId, e.getMessage());
        }
    }

    public Query buildSearchQuery(String keyword, Long categoryId, BigDecimal priceMin, BigDecimal priceMax,
                                  BigDecimal ratingMin, List<Long> categoryIdsOrChain) {
        return Query.of(q -> q.bool(b -> {
            b.must(m -> m.term(t -> t.field("status").value(1)));
            if (keyword != null && !keyword.isBlank()) {
                b.must(m -> m.multiMatch(mm -> mm
                        .query(keyword)
                        .fields("title^3", "authors^2", "description", "publisher")));
            } else {
                b.must(m -> m.matchAll(ma -> ma));
            }
            if (categoryIdsOrChain != null && !categoryIdsOrChain.isEmpty()) {
                b.must(m -> m.terms(t -> t.field("categoryChain")
                        .terms(tt -> tt.value(categoryIdsOrChain.stream()
                                .map(id -> co.elastic.clients.elasticsearch._types.FieldValue.of(id.longValue()))
                                .toList()))));
            }
            if (priceMin != null || priceMax != null) {
                b.must(m -> m.range(r -> {
                    r.field("minPrice");
                    if (priceMin != null) r.gte(co.elastic.clients.json.JsonData.of(priceMin));
                    if (priceMax != null) r.lte(co.elastic.clients.json.JsonData.of(priceMax));
                    return r;
                }));
            }
            if (ratingMin != null) {
                b.must(m -> m.range(r -> r.field("rating").gte(co.elastic.clients.json.JsonData.of(ratingMin))));
            }
            return b;
        }));
    }
}
