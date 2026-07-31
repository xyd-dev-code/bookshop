package com.bookshop.module.order.dto;

import lombok.Data;

@Data
public class CartPatchReq {
    private Integer qty;
    private Boolean checked;
}
