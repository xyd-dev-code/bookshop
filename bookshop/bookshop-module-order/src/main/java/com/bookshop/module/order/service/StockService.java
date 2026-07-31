package com.bookshop.module.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.bookshop.common.constants.Constants;
import com.bookshop.module.product.entity.BookSku;
import com.bookshop.module.product.mapper.BookSkuMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 库存预扣服务。
 *  - Redis 在线:用 Lua 原子预扣,失败释放。Redis 是预扣,真正扣减在支付时落库。
 *  - Redis 不可用:降级走 MySQL 的乐观锁(原子 UPDATE ... WHERE stock>=qty),
 *    单 SKU 量小时足够,大并发场景必须启用 Redis。
 */
@Slf4j
@Service
public class StockService {

    @Autowired(required = false)
    private StringRedisTemplate redis;
    private final BookSkuMapper skuMapper;

    public StockService(BookSkuMapper skuMapper) {
        this.skuMapper = skuMapper;
    }

    private static final String LUA_DEDUCT = """
        local cur = tonumber(redis.call('GET', KEYS[1]))
        if cur == nil then return -1 end
        local need = tonumber(ARGV[1])
        if cur >= need then
            redis.call('DECRBY', KEYS[1], need)
            return cur - need
        else
            return -2
        end
    """;

    private static final String LUA_RELEASE = """
        return redis.call('INCRBY', KEYS[1], ARGV[1])
    """;

    @SuppressWarnings({"rawtypes", "unchecked"})
    public boolean tryDeduct(Long skuId, int qty) {
        if (redis != null) {
            try {
                RedisScript<Long> script = new DefaultRedisScript<>(LUA_DEDUCT, Long.class);
                Long r = redis.execute(script, List.of(stockKey(skuId)), String.valueOf(qty));
                return r != null && r >= 0;
            } catch (Exception e) {
                log.warn("[StockService] redis fail, fall back to DB: {}", e.getMessage());
            }
        }
        // DB 乐观锁:CAS update,返回 1 表示成功
        int rows = skuMapper.update(null, new LambdaUpdateWrapper<BookSku>()
                .eq(BookSku::getId, skuId)
                .ge(BookSku::getStockNum, qty)
                .setSql("stock_num = stock_num - " + qty));
        return rows > 0;
    }

    public void release(Long skuId, int qty) {
        if (redis != null) {
            try {
                RedisScript<Long> script = new DefaultRedisScript<>(LUA_RELEASE, Long.class);
                redis.execute(script, List.of(stockKey(skuId)), String.valueOf(qty));
                return;
            } catch (Exception e) {
                log.warn("[StockService] redis release fail, fall back to DB: {}", e.getMessage());
            }
        }
        skuMapper.update(null, new LambdaUpdateWrapper<BookSku>()
                .eq(BookSku::getId, skuId)
                .setSql("stock_num = stock_num + " + qty));
    }

    public void init(Long skuId, int stock) {
        if (redis == null) return;
        try {
            redis.opsForValue().setIfAbsent(stockKey(skuId), String.valueOf(Math.max(stock, 0)));
        } catch (Exception ignored) {}
    }

    public int current(Long skuId) {
        if (redis != null) {
            try {
                String v = redis.opsForValue().get(stockKey(skuId));
                if (v != null) return Integer.parseInt(v);
            } catch (Exception ignored) {}
        }
        BookSku s = skuMapper.selectOne(new LambdaQueryWrapper<BookSku>().eq(BookSku::getId, skuId));
        return s == null || s.getStockNum() == null ? -1 : s.getStockNum();
    }

    private String stockKey(Long skuId) {
        return Constants.CACHE_PREFIX + "stock:" + skuId;
    }
}
