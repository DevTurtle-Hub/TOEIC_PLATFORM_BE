package com.toeic.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ToeicPlatformBeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ToeicPlatformBeApplication.class, args);
    }

}
