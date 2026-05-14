package com.sistema.sorteos.seguridad;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.seguridad.jwt")
public record PropiedadesJwt(String secreto, long expiracionMs) {
}
