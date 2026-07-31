package com.bookshop.module.order.service;

import cn.hutool.json.JSONUtil;
import com.bookshop.common.constants.Constants;
import com.bookshop.common.context.SecurityContext;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 购物车(Redis hash),key = bookshop:cart:&lt;userId&gt;
 * field = skuId, value = JSON {qty, checked, ...}
 * Redis 不可用时抛错(购物车功能不可用,业务主链路不可继续)。
 */
@Slf4j
@Service
public class CartService {

    @Autowired(required = false)
    private StringRedisTemplate redis;

    private static class Item {
        public int qty;
        public int checked;
        public long bookId;
        public String binding;
        public String title;
        public String cover;
        public java.math.BigDecimal price;
        public Integer stockNum;
    }

    private String key() {
        return Constants.CACHE_PREFIX + "cart:" + SecurityContext.requireUserId();
    }

    public List<Map<String, Object>> list() {
        if (redis == null) throw BizException.of(ResultCode.CACHE_ERROR, "购物车暂不可用,请稍后再试");
        Map<Object, Object> raw = redis.opsForHash().entries(key());
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object k : raw.keySet()) {
            String value = String.valueOf(raw.get(k));
            Item it = JSONUtil.toBean(value, Item.class);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("skuId", Long.parseLong(String.valueOf(k)));
            m.put("qty", it.qty);
            m.put("checked", it.checked);
            m.put("bookId", it.bookId);
            m.put("binding", it.binding);
            m.put("title", it.title);
            m.put("cover", it.cover);
            m.put("price", it.price);
            m.put("stockNum", it.stockNum);
            out.add(m);
        }
        return out;
    }

    public void upsert(Long skuId, int qty, boolean checked, Map<String, Object> meta) {
        if (redis == null) throw BizException.of(ResultCode.CACHE_ERROR, "购物车暂不可用");
        Item it = new Item();
        it.qty = qty;
        it.checked = checked ? 1 : 0;
        it.bookId = ((Number) meta.get("bookId")).longValue();
        it.binding = String.valueOf(meta.getOrDefault("binding", ""));
        it.title = String.valueOf(meta.getOrDefault("title", ""));
        it.cover = String.valueOf(meta.getOrDefault("cover", ""));
        Object p = meta.get("price");
        it.price = p == null ? java.math.BigDecimal.ZERO : new java.math.BigDecimal(p.toString());
        it.stockNum = ((Number) meta.getOrDefault("stockNum", 0)).intValue();
        redis.opsForHash().put(key(), String.valueOf(skuId), JSONUtil.toJsonStr(it));
    }

    public void remove(Long skuId) {
        if (redis == null) throw BizException.of(ResultCode.CACHE_ERROR, "购物车暂不可用");
        redis.opsForHash().delete(key(), String.valueOf(skuId));
    }

    public void clearChecked() {
        if (redis == null) return;
        Map<Object, Object> raw = redis.opsForHash().entries(key());
        for (Object k : raw.keySet()) {
            String value = String.valueOf(raw.get(k));
            Item it = JSONUtil.toBean(value, Item.class);
            if (it.checked == 1) redis.opsForHash().delete(key(), String.valueOf(k));
        }
    }
}
