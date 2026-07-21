package com.organicmart.config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Razorpay Payment Gateway Configuration.
 *
 * <p>Creates a singleton {@link RazorpayClient} bean that is injected into
 * {@code PaymentService}. The bean is only created when both
 * {@code app.razorpay.key-id} and {@code app.razorpay.key-secret} are set.
 *
 * <p>In development, leave the keys empty and use the mock payment flow.
 * In production, inject the keys via environment variables:
 * <pre>
 *   RAZORPAY_KEY_ID=rzp_live_xxxxx
 *   RAZORPAY_KEY_SECRET=xxxxx
 * </pre>
 */
@Slf4j
@Configuration
public class RazorpayConfig {

    @Value("${app.razorpay.key-id:}")
    private String keyId;

    @Value("${app.razorpay.key-secret:}")
    private String keySecret;

    /**
     * Razorpay client bean — only registered if key-id is non-empty.
     * Allows the app to start cleanly in dev without Razorpay credentials.
     */
    @Bean
    @ConditionalOnProperty(name = "app.razorpay.key-id", matchIfMissing = false)
    public RazorpayClient razorpayClient() {
        try {
            log.info("Initializing Razorpay client with key ID: {}...",
                    keyId.substring(0, Math.min(keyId.length(), 8)));
            return new RazorpayClient(keyId, keySecret);
        } catch (RazorpayException e) {
            throw new IllegalStateException(
                    "Failed to initialize Razorpay client. Check key-id and key-secret.", e);
        }
    }
}