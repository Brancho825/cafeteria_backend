package com.cafeteria.CafeteriaAPI.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "cafeteria.info") // Lee todo lo que empieza con "cafeteria.info"
public class CafeteriaConfig {
    private String nombre;
    private String ruc;
    private String ubicacion;
}