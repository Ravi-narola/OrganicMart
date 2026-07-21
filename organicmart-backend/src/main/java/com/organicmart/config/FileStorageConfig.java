package com.organicmart.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

/**
 * Type-safe binding for {@code app.storage.*} properties.
 *
 * <pre>
 * app:
 *   storage:
 *     type: local                      # local | s3
 *     local-upload-dir: ./uploads
 *     base-url: http://localhost:8080/uploads
 *     cert-allowed-types: application/pdf,image/jpeg,image/png
 *     image-allowed-types: image/jpeg,image/png,image/webp
 *     max-images-per-product: 8
 * </pre>
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.storage")
public class FileStorageConfig {

    /** Storage backend — "local" or "s3". */
    private String type = "local";

    /** Local filesystem directory for uploads. */
    private String localUploadDir = "./uploads";

    /** Public base URL for serving files (used to construct download URLs). */
    private String baseUrl = "http://localhost:8080/uploads";

    /** Comma-separated MIME types allowed for certificate uploads. */
    private String certAllowedTypes = "application/pdf,image/jpeg,image/png,image/webp";

    /** Comma-separated MIME types allowed for product/seller image uploads. */
    private String imageAllowedTypes = "image/jpeg,image/png,image/webp";

    /** Maximum number of images per product listing. */
    private int maxImagesPerProduct = 8;

    // ── Derived helpers ───────────────────────────────────────────────────────

    public List<String> getCertAllowedTypesList() {
        return Arrays.stream(certAllowedTypes.split(","))
                .map(String::trim)
                .toList();
    }

    public List<String> getImageAllowedTypesList() {
        return Arrays.stream(imageAllowedTypes.split(","))
                .map(String::trim)
                .toList();
    }
}