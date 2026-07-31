package com.bookshop.module.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookshop.module.product.dto.CategoryResp;
import com.bookshop.module.product.dto.CategorySaveReq;
import com.bookshop.module.product.entity.Category;
import com.bookshop.module.product.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper mapper;

    public List<CategoryResp> tree() {
        List<Category> all = mapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
        List<Category> roots = all.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0)
                .collect(Collectors.toList());

        return roots.stream().map(r -> build(r, all)).collect(Collectors.toList());
    }

    private CategoryResp build(Category node, List<Category> all) {
        CategoryResp r = CategoryResp.builder()
                .id(node.getId())
                .parentId(node.getParentId())
                .name(node.getName())
                .sort(node.getSort())
                .children(new ArrayList<>())
                .build();
        for (Category c : all) {
            if (c.getParentId() != null && c.getParentId().equals(node.getId())) {
                r.getChildren().add(build(c, all));
            }
        }
        return r;
    }

    public Long create(CategorySaveReq req) {
        Category c = new Category();
        c.setName(req.getName());
        c.setParentId(req.getParentId() == null ? 0L : req.getParentId());
        c.setSort(req.getSort());
        c.setIcon(req.getIcon());
        mapper.insert(c);
        return c.getId();
    }

    public void update(Long id, CategorySaveReq req) {
        Category c = mapper.selectById(id);
        if (c == null) throw new com.bookshop.common.exception.BizException(
                com.bookshop.common.result.ResultCode.NOT_FOUND, "分类不存在");
        if (req.getName() != null) c.setName(req.getName());
        if (req.getParentId() != null) c.setParentId(req.getParentId());
        if (req.getSort() != null) c.setSort(req.getSort());
        if (req.getIcon() != null) c.setIcon(req.getIcon());
        mapper.updateById(c);
    }

    public void delete(Long id) {
        // 不允许删有子分类 / 有图书的分类
        long childCount = mapper.selectCount(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, id));
        if (childCount > 0) {
            throw new com.bookshop.common.exception.BizException(
                    com.bookshop.common.result.ResultCode.BAD_REQUEST, "请先删除子分类");
        }
        mapper.deleteById(id);
    }
}
