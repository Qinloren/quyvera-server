package com.zeeyeh.quyvera.auth;

import com.zeeyeh.quyvera.auth.config.properties.AppTokenProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * @author Qinloren
 * @date 2026/10/23 16:56
 */
@SpringBootApplication(scanBasePackages = {
        "com.zeeyeh.quyvera.common",
        "com.zeeyeh.quyvera.auth"
})
@EnableConfigurationProperties(value = {
        AppTokenProperties.class
})
public class AuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
