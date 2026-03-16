package com.tetriax.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableJpaAuditing
@ComponentScan(basePackages = {"com.tetriax.core", "com.tetriax.custom"})
@EntityScan(basePackages = {"com.tetriax.core", "com.tetriax.custom"})
@EnableJpaRepositories(basePackages = {"com.tetriax.core", "com.tetriax.custom"})
public class TetrIAxApplication {
    public static void main(String[] args) {
        SpringApplication.run(TetrIAxApplication.class, args);
    }
}
