package com.quizmanagement.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@Slf4j
public class StartupConfigValidator implements ApplicationRunner {

    private final Environment environment;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    public StartupConfigValidator(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean isProd = Arrays.asList(environment.getActiveProfiles()).contains("prod");
        if (jwtSecret != null && jwtSecret.startsWith("dev-only-insecure-secret")) {
            if (isProd) {
                throw new IllegalStateException("FATAL: Default dev JWT_SECRET must not be used in production profile.");
            }
            log.warn("Using default development JWT_SECRET. Override JWT_SECRET before deploying to production.");
        }
    }
}
