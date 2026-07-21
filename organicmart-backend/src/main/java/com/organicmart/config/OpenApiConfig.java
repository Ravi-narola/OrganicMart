package com.organicmart.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * SpringDoc / OpenAPI 3 Configuration.
 *
 * <p>Generates interactive Swagger UI at {@code /swagger-ui.html}
 * and machine-readable spec at {@code /api-docs}.
 *
 * <p>Includes JWT Bearer security scheme so all protected endpoints
 * can be tested from Swagger UI after pasting an access token.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI organicMartOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local development server"),
                        new Server()
                                .url("https://api.organicmart.in")
                                .description("Production server")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, jwtSecurityScheme())
                );
    }

    private Info apiInfo() {
        return new Info()
                .title("OrganicMart API")
                .version("1.0.0")
                .description("""
                        **OrganicMart** — Hybrid B2B + B2C Marketplace for Verified Organic Sellers.
                        
                        ## Authentication
                        OrganicMart uses **mobile OTP-based authentication**.
                        1. POST `/api/v1/auth/send-otp` with your mobile number.
                        2. POST `/api/v1/auth/verify-otp` with the OTP to receive a JWT access token.
                        3. Include the token as: `Authorization: Bearer <token>` in all subsequent requests.
                        
                        ## Roles
                        - **ADMIN** — Full platform control
                        - **SELLER** — Must complete certificate verification before listing products
                        - **BUYER** — Browse, cart, checkout, inquiries, RFQs
                        """)
                .contact(new Contact()
                        .name("OrganicMart Dev Team")
                        .email("dev@organicmart.in")
                        .url("https://organicmart.in"))
                .license(new License()
                        .name("Proprietary")
                        .url("https://organicmart.in/terms"));
    }

    private SecurityScheme jwtSecurityScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .name(SECURITY_SCHEME_NAME)
                .description("Enter the JWT access token obtained from /api/v1/auth/verify-otp");
    }
}