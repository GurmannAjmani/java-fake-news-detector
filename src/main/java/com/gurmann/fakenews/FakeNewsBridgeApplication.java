package com.gurmann.fakenews;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class FakeNewsBridgeApplication {

    public static void main(String[] args) {
        SpringApplication.run(FakeNewsBridgeApplication.class, args);
    }
}
