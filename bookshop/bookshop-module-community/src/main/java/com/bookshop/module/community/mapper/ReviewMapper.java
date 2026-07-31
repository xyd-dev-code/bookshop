package com.bookshop.module.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.bookshop.module.community.entity.Review;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReviewMapper extends BaseMapper<Review> {
    IPage<Review> pageByBook(IPage<Review> page, @Param("bookId") Long bookId);
    List<Review> latest(@Param("limit") int limit);
}
