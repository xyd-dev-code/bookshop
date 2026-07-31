package com.bookshop.module.order.dto;

import lombok.Data;

@Data
public class CartAddReq {
    private Long skuId;
    private Integer qty = 1;
}
