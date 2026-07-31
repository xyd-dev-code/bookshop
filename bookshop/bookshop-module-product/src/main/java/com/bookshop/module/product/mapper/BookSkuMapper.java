package com.bookshop.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookshop.module.product.entity.BookSku;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface BookSkuMapper extends BaseMapper<BookSku> {

    @org.apache.ibatis.annotations.Select(
            "SELECT * FROM t_book_sku WHERE book_id = #{bookId} AND deleted = 0 ORDER BY price ASC")
    List<BookSku> listByBook(Long bookId);

    @org.apache.ibatis.annotations.Select(
            "SELECT * FROM t_book_sku WHERE deleted = 0 ORDER BY sales DESC LIMIT #{limit}")
    List<BookSku> topSales(int limit);
}
