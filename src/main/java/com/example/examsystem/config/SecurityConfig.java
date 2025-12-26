package com.example.examsystem.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/admin/upload").permitAll()  // upload endpoint tam açıqdır
                        .requestMatchers("/api/admin/test/delete").permitAll()

                        .anyRequest().permitAll() // hələlik digər endpointləri də açıq saxlayırıq
                );

        return http.build();
    }
}

