package com.toeic.platform.modules.chat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration
public class ChatTaskSchedulerConfig {

    @Bean(name = {"chatTaskScheduler", "taskScheduler"})
    public TaskScheduler chatTaskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(1);
        scheduler.setThreadNamePrefix("chat-typing-");
        scheduler.initialize();
        return scheduler;
    }
}
