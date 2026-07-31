package com.bookshop.web;

import com.bookshop.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 阶段 1 健康检查 — 不依赖任何中间件,纯内存返回,用于核对项目可启动。
 * 阶段 6 会扩展为聚合检查(MySQL/Redis/ES/RMQ)。
 */
@Tag(name = "00. 系统-健康检查")
@RestController
@RequestMapping("/health")
public class HealthController {

    @Operation(summary = "探活")
    @GetMapping
    public Result<String> health() {
        return Result.ok("stage-1-ok");
    }
}
