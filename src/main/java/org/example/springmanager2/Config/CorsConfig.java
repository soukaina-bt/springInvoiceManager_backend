package org.example.springmanager2.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
public class CorsConfig {
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(
                Arrays.asList("*")
                                );
        config.setAllowedMethods(
                Arrays.asList("GET","POST","PUT","DELETE","OPTIONS")
                                );
        config.setAllowedHeaders(
                Arrays.asList("Authorization","Content-Type")
                                );
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source
                         = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}

