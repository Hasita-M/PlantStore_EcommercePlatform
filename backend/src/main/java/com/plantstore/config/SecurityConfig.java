package com.plantstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(jakarta.servlet.DispatcherType.FORWARD,
                        jakarta.servlet.DispatcherType.ERROR).permitAll()//matches get requests and jsp
                .requestMatchers(
                        "/",
                        "/products",
                        "/css/**",
                        "/images/**",
                        "/api/health",
                        "/actuator/health",
                        "/products/**",
                        "/cart/**",
                        "/login", "/register", "/checkout"
                ).permitAll()

                .requestMatchers("/api/admin/**")
                .hasRole("ADMIN")

                .anyRequest().authenticated()
        );

        return http.build();
    }
}