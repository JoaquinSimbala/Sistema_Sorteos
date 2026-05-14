package com.sistema.sorteos.configuracion;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class AjusteEsquemaSorteos implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public AjusteEsquemaSorteos(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        jdbcTemplate.execute("""
                DO $$
                DECLARE
                    columna_qr_yape_id_existe boolean;
                    columna_qr_admin_url_existe boolean;
                    qr_id_default bigint;
                BEGIN
                    SELECT EXISTS (
                        SELECT 1
                        FROM information_schema.columns
                        WHERE table_schema = 'public'
                          AND table_name = 'sorteos'
                          AND column_name = 'qr_yape_id'
                    ) INTO columna_qr_yape_id_existe;

                    SELECT EXISTS (
                        SELECT 1
                        FROM information_schema.columns
                        WHERE table_schema = 'public'
                          AND table_name = 'sorteos'
                          AND column_name = 'qr_admin_url'
                    ) INTO columna_qr_admin_url_existe;

                    IF NOT columna_qr_yape_id_existe THEN
                        ALTER TABLE sorteos ADD COLUMN qr_yape_id bigint;
                    END IF;

                    IF EXISTS (SELECT 1 FROM qr_yape) THEN
                        SELECT id INTO qr_id_default
                        FROM qr_yape
                        WHERE activo = true
                        ORDER BY id ASC
                        LIMIT 1;
                    ELSE
                        INSERT INTO qr_yape (nombre, url_qr, activo, fecha_creacion)
                        VALUES ('QR principal del administrador', 'https://dummyimage.com/600x600/062c43/ffffff.png&text=QR+YAPE', true, now())
                        RETURNING id INTO qr_id_default;
                    END IF;

                    UPDATE sorteos
                    SET qr_yape_id = qr_id_default
                    WHERE qr_yape_id IS NULL;

                    IF columna_qr_admin_url_existe THEN
                        ALTER TABLE sorteos DROP COLUMN qr_admin_url;
                    END IF;

                    ALTER TABLE sorteos
                        DROP CONSTRAINT IF EXISTS fk_sorteos_qr_yape_id;

                    ALTER TABLE sorteos
                        ADD CONSTRAINT fk_sorteos_qr_yape_id
                        FOREIGN KEY (qr_yape_id) REFERENCES qr_yape(id);

                    ALTER TABLE sorteos
                        ALTER COLUMN qr_yape_id SET NOT NULL;
                END
                $$;
                """);
    }
}