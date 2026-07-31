package com.bookshop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 线上书城销售系统入口。
 * <p>
 * scanBasePackages 显式写到 com.bookshop,确保 common / security / 各业务模块都被扫到。
 * MapperScan 限定 mapper 接口所在包,避免把第三方 jar 里的接口误扫。
 */
@SpringBootApplication(scanBasePackages = "com.bookshop")
@MapperScan(basePackages = "com.bookshop.module.**.mapper")
@ConfigurationPropertiesScan(basePackages = "com.bookshop")
@EnableAsync
@EnableScheduling
public class BookshopApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookshopApplication.class, args);
    }
}
