package com.sistema.sorteos.configuracion;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class AjusteEsquemaMetodoSorteos implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public AjusteEsquemaMetodoSorteos(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        jdbcTemplate.execute("""
                DO $$
                DECLARE
                    columna_hora_en_sorteos boolean;
                    columna_hora_en_metodos boolean;
                    columna_sorteo_en_metodos boolean;
                    r record;
                    metodo_id bigint;
                    hora_defecto time := '20:00:00';
                BEGIN
                    SELECT EXISTS (
                        SELECT 1
                        FROM information_schema.columns
                        WHERE table_schema = 'public'
                          AND table_name = 'sorteos'
                          AND column_name = 'hora_realizacion'
                    ) INTO columna_hora_en_sorteos;

                    IF NOT columna_hora_en_sorteos THEN
                        ALTER TABLE sorteos ADD COLUMN hora_realizacion time;
                    END IF;

                    SELECT EXISTS (
                        SELECT 1
                        FROM information_schema.columns
                        WHERE table_schema = 'public'
                          AND table_name = 'metodo_sorteos'
                          AND column_name = 'hora_realizacion'
                    ) INTO columna_hora_en_metodos;

                    SELECT EXISTS (
                        SELECT 1
                        FROM information_schema.columns
                        WHERE table_schema = 'public'
                          AND table_name = 'metodo_sorteos'
                          AND column_name = 'sorteo_id'
                    ) INTO columna_sorteo_en_metodos;

                    IF columna_hora_en_metodos THEN
                        UPDATE sorteos s
                        SET hora_realizacion = COALESCE(s.hora_realizacion, ms.hora_realizacion, hora_defecto)
                        FROM metodo_sorteos ms
                        WHERE ms.id = s.metodo_sorteo_id
                          AND s.hora_realizacion IS NULL;

                        IF EXISTS (SELECT 1 FROM sorteos WHERE hora_realizacion IS NULL) THEN
                            UPDATE sorteos SET hora_realizacion = hora_defecto WHERE hora_realizacion IS NULL;
                        END IF;

                        ALTER TABLE metodo_sorteos DROP COLUMN hora_realizacion;
                    END IF;

                    IF columna_sorteo_en_metodos THEN
                        UPDATE sorteos s
                        SET metodo_sorteo_id = ms.id
                        FROM metodo_sorteos ms
                        WHERE ms.sorteo_id = s.id
                          AND s.metodo_sorteo_id IS NULL;
                    END IF;

                    IF NOT EXISTS (SELECT 1 FROM metodo_sorteos) THEN
                        INSERT INTO metodo_sorteos (descripcion_metodo, fecha_creacion)
                        VALUES (
                            'Transmisión en vivo por TikTok. Se anunciará el ganador en directo y se mostrará el proceso completo del sorteo.',
                            now()
                        ) RETURNING id INTO metodo_id;
                    ELSE
                        SELECT id INTO metodo_id
                        FROM metodo_sorteos
                        ORDER BY id ASC
                        LIMIT 1;
                    END IF;

                    UPDATE sorteos
                    SET metodo_sorteo_id = metodo_id
                    WHERE metodo_sorteo_id IS NULL;

                    UPDATE sorteos
                    SET hora_realizacion = COALESCE(hora_realizacion, hora_defecto)
                    WHERE hora_realizacion IS NULL;

                    ALTER TABLE sorteos
                        DROP CONSTRAINT IF EXISTS fk_sorteos_metodo_sorteo_id;

                    ALTER TABLE sorteos
                        ADD CONSTRAINT fk_sorteos_metodo_sorteo_id
                        FOREIGN KEY (metodo_sorteo_id) REFERENCES metodo_sorteos(id);

                    ALTER TABLE sorteos
                        ALTER COLUMN metodo_sorteo_id SET NOT NULL;

                    ALTER TABLE sorteos
                        ALTER COLUMN hora_realizacion SET NOT NULL;

                    IF columna_sorteo_en_metodos THEN
                        ALTER TABLE metodo_sorteos DROP CONSTRAINT IF EXISTS metodo_sorteos_sorteo_id_key;
                        ALTER TABLE metodo_sorteos DROP CONSTRAINT IF EXISTS fk_metodo_sorteos_sorteo_id;
                        ALTER TABLE metodo_sorteos DROP COLUMN sorteo_id;
                    END IF;
                END
                $$;
                """);
    }
}