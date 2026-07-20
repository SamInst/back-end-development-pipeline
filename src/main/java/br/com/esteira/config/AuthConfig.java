package br.com.esteira.config;

import br.com.esteira.security.JwtAuthFilter;
import br.com.esteira.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Wires authentication without the full Spring Security starter: just the
 * {@link BCryptPasswordEncoder} (from spring-security-crypto) for password
 * verification and the {@link JwtAuthFilter} for bearer-token gating.
 */
@Configuration
public class AuthConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtAuthFilter(JwtService jwtService, ObjectMapper objectMapper) {
        FilterRegistrationBean<JwtAuthFilter> registration =
                new FilterRegistrationBean<>(new JwtAuthFilter(jwtService, objectMapper));
        registration.addUrlPatterns("/api/v1/*");
        // Run after the CORS filter (HIGHEST_PRECEDENCE) so 401 responses still
        // carry the CORS headers the browser needs to read them.
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }
}
