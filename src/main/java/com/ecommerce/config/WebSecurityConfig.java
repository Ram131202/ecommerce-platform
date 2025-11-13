package com.ecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disabling CSRF for API simplicity; production web apps typically enable this.
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                // Public access for homepage, static assets, and catalog views
                .requestMatchers("/", "/login", "/register", "/products", "/css/**", "/js/**", "/api/products/**").permitAll()
                // Admin access control
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // All other requests require authentication (e.g., /cart, /profile)
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage("/login") // Custom login page URL
                .defaultSuccessUrl("/", true) // Redirect to homepage after successful login
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/") // Redirect to homepage after logout
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}