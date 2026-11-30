-- INSERTAR USUARIOS
INSERT INTO usuario (
    usuario_id,
    email,
    nombre,
    hash_password,
    url_foto,
    ubicacion_id
)
VALUES
    (
        1,
        'ana@outlook.com',
        'Ana',
        '$2y$10$WIKLJ2C3VJ2Si5Q3JI9qBOCbXRU3lg99ZnCTvJwCyqcE8E.USiV5W',
        NULL,
        1
    ),
    (
        2,
        'miguelangel@gmail.com',
        'Miguel Angelo',
        '$2y$10$lF4GNPQdTyhLBE5yclPNmuFZMI3JFJWCGUwqreEruTPHDVcew7AIq',
        NULL,
        2
    ),
    (
        3,
        'leonardo_dicaprio@outlook.com',
        'Lobo Wallstreet',
        '$2y$10$6d0FapmgQU3a.P1dOGS7gOxtXZMjEg1.tzPCXXM3crd2pDnmbxcUG',
        NULL,
        NULL
    );

-- INSERTAR PREFERENCIAS
INSERT INTO preferencia (
    id,
    tipo_preferencia,
    subtipos,
    usuario_id
)
VALUES
    (1, 'CULINARIA', 'CHILENA,ITALIANA,JAPONESA', 1),
    (2, 'MONETARIA', 'MENOS_5000,BETWEEN_5000_10000', 1),
    (3, 'EXPERIENCIA', 'DESCUBRIR,COMER_SOLO', 1);

-- INSERTAR TARJETAS
INSERT INTO tarjeta (
    id,
    nro_tarjeta,
    fecha_vencimiento,
    prioritaria,
    usuario_id
)
VALUES
    (
        1,
        1998282718811234,
        '2030-12-23',
        TRUE,
        1
    ),
    (
        2,
        1234123412341234,
        '2032-08-13',
        FALSE,
        2
    );