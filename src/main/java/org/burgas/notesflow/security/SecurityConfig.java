package org.burgas.notesflow.security;

import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.service.IdentityDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final IdentityDetailsService identityDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/auth/login",
                                "/api/v1/identities/create",

                                "/v3/api-docs/**", "/swagger-ui/**", "/swagger"
                        ).permitAll()
                        .requestMatchers(
                                "/api/v1/auth/logout",

                                "/api/v1/images/by-id", "/api/v1/files/by-id",

                                "/api/v1/identities/by-id", "/api/v1/identities/change-password",
                                "/api/v1/identities/update", "/api/v1/identities/delete",
                                "/api/v1/identities/upload-image", "/api/v1/identities/remove-image",

                                "/api/v1/notes/by-id", "/api/v1/notes/create", "/api/v1/notes/update",
                                "/api/v1/notes/delete", "/api/v1/notes/upload-image", "/api/v1/notes/remove-image",
                                "/api/v1/notes/upload-file", "/api/v1/notes/remove-file",

                                "/api/v1/notifications/by-id",
                                "/api/v1/notifications/read",
                                "/api/v1/notifications/read-all",
                                "/api/v1/notifications/ws/by-identity"
                        )
                        .hasAnyAuthority("ADMIN", "USER")
                        .requestMatchers(
                                "/api/v1/identities", "/api/v1/identities/change-status",
                                "/api/v1/notes", "/api/v1/notifications"
                        )
                        .hasAnyAuthority("ADMIN")
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(identityDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
