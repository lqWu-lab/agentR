package com.lqwu.ai.agent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Ragent 核心应用启动类
 */
@SpringBootApplication
@EnableScheduling
@MapperScan(basePackages = {
        "com.lqwu.ai.ragent.rag.dao.mapper",
        "com.lqwu.ai.ragent.ingestion.dao.mapper",
        "com.lqwu.ai.ragent.knowledge.dao.mapper",
        "com.lqwu.ai.ragent.user.dao.mapper"
})
public class AgentRApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentRApplication.class, args);
    }
}
