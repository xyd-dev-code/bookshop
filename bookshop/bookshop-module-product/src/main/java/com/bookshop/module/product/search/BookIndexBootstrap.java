package com.bookshop.module.product.search;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.mapping.*;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 创建并维护 book 索引。建索引失败不影响业务启动。
 * ES 不可用时此 Bean 会被静默跳过(可选依赖)。
 */
@Slf4j
@Component
public class BookIndexBootstrap {

    public static final String INDEX = "books_v1";

    @Autowired(required = false)
    private ElasticsearchClient es;

    @PostConstruct
    public void ensureIndex() {
        if (es == null) {
            log.info("[ES] client not available, skip bootstrap");
            return;
        }
        try {
            boolean exists = es.indices().exists(ExistsRequest.of(b -> b.index(INDEX))).value();
            if (exists) {
                log.info("[ES] index={} already exists", INDEX);
                return;
            }
            Map<String, Property> props = new HashMap<>();
            props.put("id",         Property.of(p -> p.long_(l -> l)));
            props.put("isbn",       Property.of(p -> p.keyword(k -> k)));
            props.put("title",      Property.of(p -> p.text(t -> t.analyzer("standard").fields("kw", Property.of(pp -> pp.keyword(k -> k.ignoreAbove(255)))))));
            props.put("authors",    Property.of(p -> p.text(t -> t.analyzer("standard"))));
            props.put("publisher",  Property.of(p -> p.text(t -> t.analyzer("standard"))));
            props.put("cover",      Property.of(p -> p.keyword(k -> k.ignoreAbove(512))));
            props.put("description",Property.of(p -> p.text(t -> t.analyzer("standard"))));
            props.put("categoryId", Property.of(p -> p.long_(l -> l)));
            props.put("categoryChain", Property.of(p -> p.long_(l -> l)));
            props.put("rating",     Property.of(p -> p.scaledFloat(s -> s.scalingFactor(100.0))));
            props.put("sales",      Property.of(p -> p.long_(l -> l)));
            props.put("minPrice",   Property.of(p -> p.scaledFloat(s -> s.scalingFactor(100.0))));
            props.put("maxPrice",   Property.of(p -> p.scaledFloat(s -> s.scalingFactor(100.0))));
            props.put("status",     Property.of(p -> p.integer(i -> i)));

            CreateIndexResponse resp = es.indices().create(c -> c
                    .index(INDEX)
                    .mappings(TypeMapping.of(t -> t.properties(props)))
            );
            log.info("[ES] created index={} acknowledged={}", INDEX, resp.acknowledged());
        } catch (Exception e) {
            log.warn("[ES] ensure index failed, ignore. {}", e.getMessage());
        }
    }
}
