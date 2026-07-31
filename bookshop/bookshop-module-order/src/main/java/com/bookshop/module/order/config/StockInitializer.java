package com.bookshop.module.order.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookshop.module.product.entity.BookSku;
import com.bookshop.module.product.mapper.BookSkuMapper;
import com.bookshop.module.order.service.StockService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时把 SKU.stock_num 同步到 Redis。
 * 如果 Redis 已有 key(SETIFABSENT),不会覆盖;否则首次会用 DB 中的库存初始化。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StockInitializer {

    private final BookSkuMapper skuMapper;
    private final StockService stockService;

    @PostConstruct
    public void bootstrap() {
        try {
            List<BookSku> all = skuMapper.selectList(
                    new LambdaQueryWrapper<BookSku>().ge(BookSku::getStockNum, 0));
            int n = 0;
            for (BookSku s : all) {
                stockService.init(s.getId(), s.getStockNum() == null ? 0 : s.getStockNum());
                n++;
            }
            log.info("[StockInitializer] sync {} skus to redis", n);
        } catch (Exception e) {
            log.warn("[StockInitializer] skipped: {}", e.getMessage());
        }
    }
}
