package com.bookshop.module.product.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BookSkuSaveReq {
    @NotNull
    private String binding;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stockNum;
}
