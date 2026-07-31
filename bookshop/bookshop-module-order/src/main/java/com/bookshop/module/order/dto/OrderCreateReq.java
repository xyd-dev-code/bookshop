package com.bookshop.module.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderCreateReq {

    @NotNull
    private Long addressId;
    /** 仅结算已选中的商品;传 false 时结算购物车全部(简版) */
    private Boolean checkedOnly = true;

    /** 优惠/抵扣字段,阶段 6 才用,先留接口。 */
    private String couponCode;
    private Integer usePoints = 0;

    private String remark = "";
}
