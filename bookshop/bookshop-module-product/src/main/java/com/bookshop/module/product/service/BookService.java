package com.bookshop.module.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.product.dto.BookResp;
import com.bookshop.module.product.dto.BookSaveReq;
import com.bookshop.module.product.dto.BookSkuResp;
import com.bookshop.module.product.dto.BookSkuSaveReq;
import com.bookshop.module.product.entity.Book;
import com.bookshop.module.product.entity.BookSku;
import com.bookshop.module.product.entity.Category;
import com.bookshop.module.product.mapper.BookMapper;
import com.bookshop.module.product.mapper.BookSkuMapper;
import com.bookshop.module.product.mapper.CategoryMapper;
import com.bookshop.module.product.search.BookSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookMapper bookMapper;
    private final BookSkuMapper skuMapper;
    private final CategoryMapper categoryMapper;
    private final BookSearchService searchService;

    // ==================== 后台 ====================

    @Transactional
    public BookResp create(BookSaveReq req) {
        Book b = new Book();
        copyToEntity(req, b);
        b.setStockTotal(0L);
        b.setSales(0L);
        b.setRating(req.getRating() != null ? req.getRating() : new BigDecimal("5.00"));
        bookMapper.insert(b);
        long totalStock = 0L;
        if (req.getSkus() != null) {
            for (BookSaveReq.SkuSaveReq s : req.getSkus()) {
                BookSku sku = new BookSku();
                sku.setBookId(b.getId());
                sku.setBinding(s.getBinding());
                sku.setPrice(s.getPrice());
                sku.setOriginalPrice(s.getOriginalPrice() == null ? s.getPrice() : s.getOriginalPrice());
                sku.setStockNum(s.getStockNum() == null ? 0 : s.getStockNum());
                sku.setSales(0);
                skuMapper.insert(sku);
                totalStock += sku.getStockNum();
            }
        }
        b.setStockTotal(totalStock);
        bookMapper.updateById(b);

        searchService.upsert(b.getId());
        return toResp(b, skuMapper.listByBook(b.getId()));
    }

    @Transactional
    public BookResp update(Long id, BookSaveReq req) {
        Book b = bookMapper.selectById(id);
        if (b == null) throw BizException.of(ResultCode.NOT_FOUND, "图书不存在");
        copyToEntity(req, b);
        bookMapper.updateById(b);
        searchService.upsert(b.getId());
        return toResp(b, skuMapper.listByBook(b.getId()));
    }

    @Transactional
    public void delete(Long id) {
        Book b = bookMapper.selectById(id);
        if (b == null) throw BizException.of(ResultCode.NOT_FOUND, "图书不存在");
        b.setStatus(0);
        bookMapper.updateById(b);
        searchService.delete(id);
    }

    public BookResp adminDetail(Long id) {
        Book b = bookMapper.selectById(id);
        if (b == null) throw BizException.of(ResultCode.NOT_FOUND, "图书不存在");
        return toResp(b, skuMapper.listByBook(b.getId()));
    }

    public Page<BookResp> adminPage(long pageNum, long pageSize, String keyword) {
        LambdaQueryWrapper<Book> qw = new LambdaQueryWrapper<Book>()
                .orderByDesc(Book::getUpdatedAt);
        if (keyword != null && !keyword.isBlank()) {
            qw.and(w -> w.like(Book::getTitle, keyword).or().like(Book::getIsbn, keyword));
        }
        Page<Book> page = bookMapper.selectPage(Page.of(pageNum, pageSize), qw);
        List<BookResp> list = page.getRecords().stream()
                .map(b -> toResp(b, skuMapper.listByBook(b.getId())))
                .collect(Collectors.toList());
        Page<BookResp> r = Page.of(pageNum, pageSize, page.getTotal());
        r.setRecords(list);
        return r;
    }

    @Transactional
    public void addSku(Long bookId, BookSkuSaveReq req) {
        if (bookMapper.selectById(bookId) == null) throw BizException.of(ResultCode.NOT_FOUND, "图书不存在");
        BookSku s = new BookSku();
        s.setBookId(bookId);
        s.setBinding(req.getBinding());
        s.setPrice(req.getPrice());
        s.setOriginalPrice(req.getOriginalPrice() == null ? req.getPrice() : req.getOriginalPrice());
        s.setStockNum(req.getStockNum() == null ? 0 : req.getStockNum());
        s.setSales(0);
        skuMapper.insert(s);
        searchService.upsert(bookId);
    }

    @Transactional
    public void updateSku(Long bookId, Long skuId, BookSkuSaveReq req) {
        BookSku s = skuMapper.selectById(skuId);
        if (s == null || !s.getBookId().equals(bookId)) throw BizException.of(ResultCode.NOT_FOUND, "SKU 不存在");
        s.setBinding(req.getBinding());
        s.setPrice(req.getPrice());
        s.setOriginalPrice(req.getOriginalPrice() == null ? req.getPrice() : req.getOriginalPrice());
        if (req.getStockNum() != null) s.setStockNum(req.getStockNum());
        skuMapper.updateById(s);
        searchService.upsert(bookId);
    }

    @Transactional
    public void deleteSku(Long bookId, Long skuId) {
        BookSku s = skuMapper.selectById(skuId);
        if (s == null || !s.getBookId().equals(bookId)) throw BizException.of(ResultCode.NOT_FOUND, "SKU 不存在");
        skuMapper.deleteById(skuId);
        searchService.upsert(bookId);
    }

    public void reindex(Long bookId) {
        searchService.upsert(bookId);
    }

    // ==================== 前台 ====================

    public BookResp frontDetail(Long id) {
        BookResp r = adminDetail(id);
        if (r.getStatus() == null || r.getStatus() == 0) {
            throw BizException.of(ResultCode.NOT_FOUND, "图书已下架");
        }
        return r;
    }

    public List<BookResp> recommend(int limit) {
        return bookMapper.topSales(limit).stream()
                .map(b -> toResp(b, skuMapper.listByBook(b.getId())))
                .collect(Collectors.toList());
    }

    // ==================== 工具 ====================

    private void copyToEntity(BookSaveReq req, Book b) {
        b.setIsbn(req.getIsbn());
        b.setTitle(req.getTitle());
        b.setAuthors(req.getAuthors());
        b.setPublisher(req.getPublisher());
        b.setPubDate(req.getPubDate());
        b.setCategoryId(req.getCategoryId());
        b.setCover(req.getCover());
        b.setDescription(req.getDescription());
        b.setCatalog(req.getCatalog());
        if (req.getRating() != null) b.setRating(req.getRating());
        if (req.getStatus() != null) b.setStatus(req.getStatus());
    }

    private BookResp toResp(Book b, List<BookSku> skus) {
        Category c = b.getCategoryId() != null ? categoryMapper.selectById(b.getCategoryId()) : null;
        List<BookSkuResp> skuResps = skus.stream().map(s -> BookSkuResp.builder()
                .id(s.getId()).bookId(s.getBookId()).binding(s.getBinding())
                .price(s.getPrice()).originalPrice(s.getOriginalPrice())
                .stockNum(s.getStockNum()).sales(s.getSales())
                .build()).collect(Collectors.toList());

        return BookResp.builder()
                .id(b.getId()).isbn(b.getIsbn()).title(b.getTitle()).authors(b.getAuthors())
                .publisher(b.getPublisher()).pubDate(b.getPubDate()).categoryId(b.getCategoryId())
                .categoryName(c == null ? null : c.getName())
                .cover(b.getCover()).description(b.getDescription()).catalog(b.getCatalog())
                .rating(b.getRating()).sales(b.getSales()).stockTotal(b.getStockTotal())
                .status(b.getStatus()).skus(skuResps).createdAt(b.getCreatedAt())
                .build();
    }
}
