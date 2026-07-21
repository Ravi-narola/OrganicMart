package com.organicmart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * OrganicMart Application Entry Point.
 *
 * <p>Bootstraps the entire Spring context. Key capabilities enabled here:
 * <ul>
 *   <li>{@code @SpringBootApplication} — component scan, auto-configuration, config</li>
 *   <li>{@code @EnableJpaAuditing} — activates @CreatedDate / @LastModifiedDate</li>
 *   <li>{@code @EnableAsync} — allows @Async for notification dispatch</li>
 *   <li>{@code @EnableScheduling} — enables @Scheduled for OTP cleanup &amp;
 *       certificate expiry reminders</li>
 * </ul>
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
@EnableScheduling
public class OrganicMartApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrganicMartApplication.class, args);
    }
}