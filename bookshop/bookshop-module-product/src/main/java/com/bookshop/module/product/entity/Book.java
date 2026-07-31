package com.bookshop.module.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_book")
public class Book implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private String isbn;
    private String title;
    private String authors;
    private String publisher;

    @TableField("pub_date")
    private LocalDate pubDate;

    @TableField("category_id")
    private Long categoryId;

    private String cover;
    private String description;
    private String catalog;
    private BigDecimal rating;
    private Long sales;

    @TableField("stock_total")
    private Long stockTotal;

    /** 1=上架 0=下架 */
    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableField("updated_at")
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
