package com.bookshop.module.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResp {
    private Long id;
    private Long bookId;
    private Long skuId;
    private String bookTitle;
    private String skuBinding;
    private String cover;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal amount;
}
