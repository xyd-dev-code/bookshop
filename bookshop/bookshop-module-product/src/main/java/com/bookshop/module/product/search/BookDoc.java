package com.bookshop.module.product.search;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 阶段 3 ES 索引文档(只保留搜索需要的扁平字段;
 * 详情展示不依赖 ES,仍走 MySQL,保证事务一致)。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookDoc {
    private Long id;
    private String isbn;
    private String title;
    private String authors;
    private String publisher;
    private String cover;
    private String description;
    private Long categoryId;
    private BigDecimal rating;
    private Long sales;
    /** 冗余:所有 SKU 中最低售价 */
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    /** 该分类与所有父分类的链,方便按父分类过滤 */
    private List<Long> categoryChain;
    private Integer status;
}
