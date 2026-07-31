package com.bookshop.module.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class BookSaveReq {
    @NotBlank
    private String title;
    @NotBlank
    private String isbn;
    private String authors;
    private String publisher;
    private LocalDate pubDate;

    @NotNull
    private Long categoryId;

    private String cover;
    private String description;
    private String catalog;
    private BigDecimal rating;
    private Integer status;

    /** 至少含 1 个 SKU */
    private List<SkuSaveReq> skus;

    @Data
    public static class SkuSaveReq {
        @NotBlank
        private String binding;
        @NotNull
        private BigDecimal price;
        private BigDecimal originalPrice;
        private Integer stockNum;
    }
}
