package com.sistema.sorteos.configuracion;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(0)
public class AjusteEsquemaUsuarios implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public AjusteEsquemaUsuarios(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        jdbcTemplate.execute("""
                DO $$
                BEGIN
                    IF EXISTS (
                        SELECT 1
                        FROM information_schema.columns
                        WHERE table_schema = 'public'
                          AND table_name = 'usuarios'
                          AND column_name = 'correo'
                    ) THEN
                        ALTER TABLE usuarios ALTER COLUMN correo DROP NOT NULL;
                    END IF;
                END
                $$;
                """);
    }
}
