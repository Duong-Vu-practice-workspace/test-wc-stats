package com.wcstats.executor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = "com.wcstats")
@EnableJpaRepositories(basePackages = "com.wcstats.core.repository")
@EntityScan(basePackages = "com.wcstats.core.entity")
public class WcStatsExecutorApplication {
    public static void main(String[] args) {
        SpringApplication.run(WcStatsExecutorApplication.class, args);
    }
}
