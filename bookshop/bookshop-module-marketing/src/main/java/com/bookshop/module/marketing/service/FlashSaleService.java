package com.bookshop.module.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.marketing.entity.FlashSale;
import com.bookshop.module.marketing.mapper.FlashSaleMapper;
import com.bookshop.module.product.entity.BookSku;
import com.bookshop.module.product.mapper.BookSkuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FlashSaleService {

    private final FlashSaleMapper mapper;
    private final BookSkuMapper skuMapper;
    @Autowired(required = false)
    private StringRedisTemplate redis;

    public FlashSaleService(FlashSaleMapper mapper, BookSkuMapper skuMapper) {
        this.mapper = mapper;
        this.skuMapper = skuMapper;
    }

    public List<FlashSale> listActive() {
        return mapper.selectList(new LambdaQueryWrapper<FlashSale>()
                .le(FlashSale::getStartAt, LocalDateTime.now())
                .ge(FlashSale::getEndAt, LocalDateTime.now())
                .orderByDesc(FlashSale::getId));
    }

    public List<FlashSale> listAll() {
        return mapper.selectList(new LambdaQueryWrapper<FlashSale>().orderByDesc(FlashSale::getId));
    }

    /**
     * 秒杀预扣(Redis SETNX + DECR;Redis 不可用时直接报错)
     */
    public boolean tryAcquire(Long flashId, Long userId) {
        if (redis == null) throw BizException.of(ResultCode.CACHE_ERROR, "秒杀服务暂不可用");
        String stockKey = "bookshop:flash:stock:" + flashId;
        String userKey = "bookshop:flash:user:" + flashId + ":" + userId;
        Boolean first = redis.opsForValue().setIfAbsent(userKey, "1");
        if (Boolean.FALSE.equals(first)) return false;
        Long stock = redis.opsForValue().decrement(stockKey);
        if (stock == null || stock < 0) {
            redis.opsForValue().increment(stockKey);
            redis.delete(userKey);
            return false;
        }
        return true;
    }

    @Transactional
    public void commit(Long flashId, Long userId, Long skuId, int qty) {
        FlashSale fs = mapper.selectById(flashId);
        if (fs == null) throw BizException.of(ResultCode.NOT_FOUND, "活动不存在");
        if (fs.getSold() >= fs.getFlashStock()) throw BizException.of(ResultCode.STOCK_NOT_ENOUGH);
        BookSku sku = skuMapper.selectById(skuId);
        if (sku == null) throw BizException.of(ResultCode.NOT_FOUND, "SKU 不存在");
        fs.setSold(fs.getSold() + qty);
        mapper.updateById(fs);
    }

    @Transactional
    public FlashSale create(FlashSale fs) {
        fs.setSold(0);
        fs.setCreatedAt(LocalDateTime.now());
        mapper.insert(fs);
        if (redis != null) {
            redis.opsForValue().set("bookshop:flash:stock:" + fs.getId(), String.valueOf(fs.getFlashStock()));
        }
        return fs;
    }

    public void delete(Long id) {
        mapper.deleteById(id);
        if (redis != null) redis.delete("bookshop:flash:stock:" + id);
    }
}
