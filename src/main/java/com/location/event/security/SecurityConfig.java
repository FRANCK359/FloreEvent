package com.location.event.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/register",
                                "/login",
                                "/forgot-password",
                                "/reset-password",
                                "/chat",
                                "/uploads/**",
                                "/css/**",
                                "/js/**",
                                "/reviews",
                                "/cart",
                                "/cart/add/**",
                                "/cart/remove/**",
                                "/cart/clear",
                                "/categories",
                                "/products",
                                "/stripe-webhook",
                                "/stripe-success",
                                "/stripe-cancel",
                                "/contact",
                                "/cgu",
                                "/privacy"
                        ).permitAll()
                        
                        .requestMatchers(
                                "/dashboard",
                                "/reservations",
                                "/reserve",
                                "/reserve/**",
                                "/reservation/**",
                                "/profile",
                                "/notifications",
                                "/api/notifications/**"
                        ).hasAnyRole("USER", "ADMIN")
                        
                        .requestMatchers(
                                "/admin/**"
                        ).hasRole("ADMIN")
                        
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {
                            if (authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                                response.sendRedirect("/admin");
                            } else {
                                response.sendRedirect("/dashboard");
                            }
                        })
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(
            org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder.BCryptVersion.$2A, 
            10
        );
    }
}
