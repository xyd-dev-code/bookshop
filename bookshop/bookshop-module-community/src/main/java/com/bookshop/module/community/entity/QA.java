package com.bookshop.module.community.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_qa")
public class QA implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    @TableField("book_id")
    private Long bookId;
    private String title;
    private String content;
    private String answer;
    @TableField("answered_by")
    private Long answeredBy;
    @TableField("answered_at")
    private LocalDateTime answeredAt;
    @TableField("created_at")
    private LocalDateTime createdAt;
    @TableLogic
    private Integer deleted;
}
