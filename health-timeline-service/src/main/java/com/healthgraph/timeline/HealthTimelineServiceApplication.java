package com.healthgraph.timeline;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class HealthTimelineServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(HealthTimelineServiceApplication.class, args);
    }
}
