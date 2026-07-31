package com.bookshop.web;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j (基于 springdoc-openapi) 配置。
 * 阶段 1 提供 metadata;阶段 2+ 在每个 controller 上加 @Tag/@Operation 后,接口分组按
 *    default / user / product / order / admin / marketing 自动列出。
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI bookshopOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("线上书城销售系统 API")
                        .description("毕业设计/课程设计 - Spring Boot 3.2 + Nuxt 3 全栈项目")
                        .version("1.0.0")
                        .contact(new Contact().name("bookshop").email("[email protected]"))
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")));
    }

    @Bean
    public GroupedOpenApi defaultApi() {
        return GroupedOpenApi.builder().group("default").pathsToMatch("/**").build();
    }
}
