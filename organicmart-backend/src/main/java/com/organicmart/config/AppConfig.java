package com.organicmart.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.Executor;

/**
 * General application configuration.
 *
 * <p>Provides:
 * <ul>
 *   <li>Async task executor for @Async notification dispatch</li>
 *   <li>Static resource handler to serve uploaded files at /uploads/**</li>
 * </ul>
 */
@Configuration
public class AppConfig implements WebMvcConfigurer {

    @Value("${app.storage.local-upload-dir:./uploads}")
    private String uploadDir;

    // ── Async Task Executor ───────────────────────────────────────────────────

    /**
     * Thread pool for @Async methods (primarily notification dispatch).
     * Named "notificationExecutor" for clarity in thread dumps.
     *
     * <p>Core pool = 5 threads (always alive, handles notification bursts).
     * Max pool = 20 threads (scales under load).
     * Queue = 100 tasks (buffer before rejection).
     */
    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("om-async-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    // ── Static Resource Handler ───────────────────────────────────────────────

    /**
     * Serves locally-stored uploads at {@code /uploads/**}.
     * In production this should be replaced by a CDN / S3 presigned URLs,
     * but local serving works for dev and small production deployments.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = uploadDir.startsWith("/")
                ? "file:" + uploadDir + "/"
                : "file:./" + uploadDir + "/";

        registry
            .addResourceHandler("/uploads/**")
            .addResourceLocations(uploadPath)
            .setCachePeriod(3600);  // 1 hour client-side caching
    }
}