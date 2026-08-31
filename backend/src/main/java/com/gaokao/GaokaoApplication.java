package com.gaokao;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 高考志愿智能推荐与数据分析平台 - 后端启动类
 */
@SpringBootApplication
@MapperScan("com.gaokao.mapper")
public class GaokaoApplication {

    public static void main(String[] args) {
        SpringApplication.run(GaokaoApplication.class, args);
    }
}
