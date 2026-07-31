package com.bookshop.module.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookResp {
    private Long id;
    private String isbn;
    private String title;
    private String authors;
    private String publisher;
    private LocalDate pubDate;
    private Long categoryId;
    private String categoryName;
    private String cover;
    private String description;
    private String catalog;
    private BigDecimal rating;
    private Long sales;
    private Long stockTotal;
    private Integer status;
    private List<BookSkuResp> skus;
    private LocalDateTime createdAt;
}
