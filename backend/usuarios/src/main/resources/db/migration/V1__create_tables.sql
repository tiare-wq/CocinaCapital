-- USUARIO
CREATE TABLE usuario (
                         usuario_id BIGINT PRIMARY KEY,
                         email VARCHAR(255) NOT NULL UNIQUE,
                         nombre VARCHAR(255) NOT NULL,
                         hash_password VARCHAR(255) NOT NULL,
                         url_foto VARCHAR(255),
                         ubicacion_id BIGINT
);

-- PREFERENCIA
CREATE TABLE preferencia (
                             id BIGINT PRIMARY KEY,
                             tipo_preferencia VARCHAR(50) NOT NULL,
                             subtipos TEXT,
                             usuario_id BIGINT NOT NULL,

                             CONSTRAINT fk_preferencia_usuario
                                 FOREIGN KEY (usuario_id)
                                     REFERENCES usuario(usuario_id)
                                     ON DELETE CASCADE,

                             CONSTRAINT uk_usuario_tipo_preferencia
                                 UNIQUE (usuario_id, tipo_preferencia)
);

-- TARJETA
CREATE TABLE tarjeta (
                         id BIGINT PRIMARY KEY,
                         nro_tarjeta VARCHAR(19) NOT NULL UNIQUE,
                         fecha_vencimiento DATE NOT NULL,
                         prioritaria BOOLEAN NOT NULL,
                         usuario_id BIGINT NOT NULL,

                         CONSTRAINT fk_tarjeta_usuario
                             FOREIGN KEY (usuario_id)
                                 REFERENCES usuario(usuario_id)
                                 ON DELETE CASCADE
);