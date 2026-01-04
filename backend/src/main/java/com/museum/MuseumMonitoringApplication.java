package com.museum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling//启用定时任务功能，用于传感器数据模拟器
@SpringBootApplication//Spring Boot主应用注解
public class MuseumMonitoringApplication {
    public static void main(String[] args) {
        SpringApplication.run(MuseumMonitoringApplication.class, args);
    }
}