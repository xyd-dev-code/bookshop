package com.bookshop.module.order.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bookshop.common.result.Result;
import com.bookshop.common.context.SecurityContext;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.order.entity.Order;
import com.bookshop.module.order.enums.OrderStatus;
import com.bookshop.module.order.mapper.OrderMapper;
import com.bookshop.module.product.entity.Book;
import com.bookshop.module.product.entity.BookSku;
import com.bookshop.module.product.mapper.BookMapper;
import com.bookshop.module.product.mapper.BookSkuMapper;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final BookMapper bookMapper;
    private final BookSkuMapper skuMapper;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        SecurityContext.requireAdmin();
        Map<String, Object> res = new HashMap<>();
        // 总注册 / 今日下单 / GMV
        long userCount = userMapper.selectCount(null);
        long bookCount = bookMapper.selectCount(null);
        long skuCount = skuMapper.selectCount(null);

        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        long orderToday = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreatedAt, startOfToday));
        long paidCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.PAID.name())
                .or().eq(Order::getStatus, OrderStatus.SHIPPED.name())
                .or().eq(Order::getStatus, OrderStatus.COMPLETED.name()));

        BigDecimal gmv = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, OrderStatus.PAID.name())
                        .or().eq(Order::getStatus, OrderStatus.SHIPPED.name())
                        .or().eq(Order::getStatus, OrderStatus.COMPLETED.name()))
                .stream().map(Order::getPayAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        res.put("userCount", userCount);
        res.put("bookCount", bookCount);
        res.put("skuCount", skuCount);
        res.put("orderToday", orderToday);
        res.put("paidCount", paidCount);
        res.put("gmv", gmv);
        return Result.ok(res);
    }

    @GetMapping("/top-selling")
    public Result<List<Map<String, Object>>> topSelling() {
        SecurityContext.requireAdmin();
        List<BookSku> top = skuMapper.topSales(10);
        List<Map<String, Object>> out = new ArrayList<>();
        for (BookSku s : top) {
            Book b = bookMapper.selectById(s.getBookId());
            Map<String, Object> m = new HashMap<>();
            m.put("skuId", s.getId());
            m.put("bookId", s.getBookId());
            m.put("title", b == null ? "未知" : b.getTitle());
            m.put("cover", b == null ? null : b.getCover());
            m.put("sales", s.getSales());
            m.put("stock", s.getStockNum());
            out.add(m);
        }
        return Result.ok(out);
    }

    @GetMapping("/inventory-warning")
    public Result<List<Map<String, Object>>> inventoryWarning() {
        SecurityContext.requireAdmin();
        List<BookSku> skus = skuMapper.selectList(new LambdaQueryWrapper<BookSku>()
                .le(BookSku::getStockNum, 10));
        List<Map<String, Object>> out = new ArrayList<>();
        for (BookSku s : skus) {
            Book b = bookMapper.selectById(s.getBookId());
            Map<String, Object> m = new HashMap<>();
            m.put("skuId", s.getId());
            m.put("title", b == null ? "未知" : b.getTitle());
            m.put("binding", s.getBinding());
            m.put("stock", s.getStockNum());
            out.add(m);
        }
        return Result.ok(out);
    }

    @GetMapping("/hot-keywords")
    public Result<List<Map<String, Object>>> hotKeywords() {
        // 简化:用最近订单图书标题做"伪热搜"
        SecurityContext.requireAdmin();
        List<Order> recent = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getId).last("LIMIT 200"));
        Map<String, Integer> cnt = new HashMap<>();
        for (Order o : recent) {
            String title = o.getReceiverName() == null ? "" : o.getReceiverName();
            title = o.getDetail() == null ? "" : o.getDetail();
            for (String w : title.split("[\\s,　]")) {
                if (w.length() >= 2) cnt.merge(w, 1, Integer::sum);
            }
        }
        return Result.ok(cnt.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(20)
                .map(e -> Map.<String, Object>of("word", e.getKey(), "count", e.getValue()))
                .toList());
    }
}
