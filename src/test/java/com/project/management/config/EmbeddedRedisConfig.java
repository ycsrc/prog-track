package com.project.management.config;

import org.springframework.boot.test.context.TestConfiguration;
import redis.embedded.RedisServer;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.io.IOException;

/**
 * 嵌入式Redis测试配置
 * 用于集成测试中启动内嵌Redis服务器
 */
@TestConfiguration
public class EmbeddedRedisConfig {

    private RedisServer redisServer;

    @PostConstruct
    public void startRedis() throws IOException {
        try {
            redisServer = new RedisServer(6370); // 使用不同端口避免冲突
            redisServer.start();
        } catch (Exception e) {
            // Redis already running or port in use, ignore
            System.out.println("Embedded Redis server failed to start: " + e.getMessage());
        }
    }

    @PreDestroy
    public void stopRedis() {
        if (redisServer != null && redisServer.isActive()) {
            redisServer.stop();
        }
    }
}
