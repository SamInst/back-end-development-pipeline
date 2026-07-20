package br.com.esteira.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;

/**
 * CORS is driven by app.cors.allowed-origins (comma-separated). It is empty in
 * prod by default and set to http://localhost:5173 in the dev profile, so
 * cross-origin access stays closed unless explicitly opened.
 *
 * <p>Implemented as a high-precedence servlet {@link CorsFilter} (rather than a
 * WebMvc interceptor) so it runs BEFORE {@code JwtAuthFilter}; that way even the
 * 401 responses the JWT filter produces still carry the CORS headers the browser
 * needs to read them.
 */
@Configuration
public class CorsConfig {

    private final List<String> allowedOrigins;

    public CorsConfig(@Value("${app.cors.allowed-origins:}") String allowedOrigins) {
        this.allowedOrigins = StringUtils.hasText(allowedOrigins)
                ? Arrays.stream(allowedOrigins.split(",")).map(String::trim).toList()
                : List.of();
    }

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        if (!allowedOrigins.isEmpty()) {
            CorsConfiguration config = new CorsConfiguration();
            config.setAllowedOrigins(allowedOrigins);
            config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
            config.setAllowedHeaders(List.of("*"));
            source.registerCorsConfiguration("/api/**", config);
        }
        FilterRegistrationBean<CorsFilter> registration = new FilterRegistrationBean<>(new CorsFilter(source));
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}
