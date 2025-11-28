package com.progtrack;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 双界面项目管理系统主入口
 */
@SpringBootApplication
@MapperScan("com.progtrack.mapper")
public class ProgTrackApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProgTrackApplication.class, args);
    }
}
