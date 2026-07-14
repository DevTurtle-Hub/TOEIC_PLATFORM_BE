package com.toeic.platform.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Cấu hình xử lý tác vụ bất đồng bộ (Asynchronous Task Execution Configuration).
 * Thiết lập Thread Pool quản lý các luồng chạy ngầm (gửi Email, xử lý log, AI scoring...)
 * giúp giải phóng luồng xử lý API chính, tối ưu trải nghiệm người dùng.
 *
 * @author YourName
 * @version 1.0
 */
@Configuration
@EnableAsync // Bật tính năng chạy bất đồng bộ bằng annotation @Async trong dự án
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Số lượng luồng chạy thường trực (luôn sẵn sàng làm việc trong RAM)
        executor.setCorePoolSize(5);

        // Số lượng luồng tối đa hệ thống có thể phình ra khi hàng loạt học viên cùng làm bài/gửi request
        executor.setMaxPoolSize(20);

        // Sức chứa của hàng đợi. Nếu vượt quá số luồng thường trực, tác vụ sẽ nằm chờ ở đây
        executor.setQueueCapacity(500);

        // Tiền tố đặt tên luồng trong hệ thống giúp bạn dễ đọc Log và debug gỡ lỗi
        executor.setThreadNamePrefix("ToeicAsyncThread-");

        // Kích hoạt khởi tạo luồng
        executor.initialize();

        return executor;
    }
}
