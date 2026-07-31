package com.bookshop.module.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookshop.module.product.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BookMapper extends BaseMapper<Book> {

    /** 一次性把分类链展开,搜索时按 category_id + 子分类过滤。 */
    @org.apache.ibatis.annotations.Select(
            "SELECT id FROM t_category WHERE (id = #{id} OR parent_id = #{id}) AND deleted = 0")
    List<Long> listCategoryIds(@Param("id") Long id);

    @org.apache.ibatis.annotations.Select(
            "SELECT * FROM t_book WHERE deleted = 0 AND status = 1 ORDER BY sales DESC LIMIT #{limit}")
    List<Book> topSales(@Param("limit") int limit);
}
