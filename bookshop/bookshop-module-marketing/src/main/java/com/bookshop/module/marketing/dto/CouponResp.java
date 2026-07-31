package com.bookshop.module.marketing.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponResp {
    private Long id;
    private String name;
    private String type;
    private BigDecimal threshold;
    private BigDecimal amount;
    private BigDecimal discount;
    private Integer remaining;
    private Integer vipLevel;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    /** 当前用户持有 0=未领取 1=已领取未使用 2=已使用 */
    private Integer owned;
    private Long userCouponId;
}
