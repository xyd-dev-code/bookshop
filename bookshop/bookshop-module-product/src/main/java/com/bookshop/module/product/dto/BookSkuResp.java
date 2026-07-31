package com.bookshop.module.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookSkuResp {
    private Long id;
    private Long bookId;
    private String binding;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stockNum;
    private Integer sales;
}
