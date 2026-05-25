package com.iset.gestion_projet.config;

// CORS is fully handled by SecurityConfig.corsConfigurationSource()
// This file is intentionally left empty to avoid conflicting CORS configurations.

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    // intentionally empty
}