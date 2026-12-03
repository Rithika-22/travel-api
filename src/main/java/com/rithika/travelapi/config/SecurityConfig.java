package com.rithika.travelapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Browsing destinations and reading reviews is public; the
                // front end needs it before anyone logs in.
                .requestMatchers(HttpMethod.GET, "/api/destinations/**").permitAll()
                .requestMatchers("/api/auth/register").permitAll()
                .requestMatchers("/api/bookings/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/destinations/*/reviews")
                    .authenticated()
                .anyRequest().permitAll())
            .httpBasic(basic -> { });
        return http.build();
    }
}
