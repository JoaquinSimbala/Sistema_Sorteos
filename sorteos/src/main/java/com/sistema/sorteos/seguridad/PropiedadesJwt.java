package com.sistema.sorteos.seguridad;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.seguridad.jwt")
@Getter
@Setter
public class PropiedadesJwt {
    private String secreto;
    private long expiracionAccesoMs;
    private long expiracionRefreshMs;
    private boolean cookiesSeguras;
}
