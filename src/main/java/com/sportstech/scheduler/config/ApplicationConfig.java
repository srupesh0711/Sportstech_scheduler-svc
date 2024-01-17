package com.sportstech.scheduler.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;

@Configuration
@EnableJpaRepositories("com.sportstech.scheduler.repository")
@ComponentScan(basePackages = { "com.sportstech.config", "com.sportstech.scheduler.config" })
@EnableKafka
public class ApplicationConfig {}
