package com.bookshop.module.product.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategorySaveReq {
    @NotBlank
    private String name;
    /** 0=顶级 */
    private Long parentId = 0L;
    private Integer sort = 0;
    private String icon;
}
