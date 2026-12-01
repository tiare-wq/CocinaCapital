-- Sincronizar secuencia de USUARIO
SELECT setval(
               pg_get_serial_sequence('usuario', 'usuario_id'),
               COALESCE(MAX(usuario_id), 1),
               MAX(usuario_id) IS NOT NULL
       )
FROM usuario;


-- Sincronizar secuencia de PREFERENCIA
SELECT setval(
               pg_get_serial_sequence('preferencia', 'id'),
               COALESCE(MAX(id), 1),
               MAX(id) IS NOT NULL
       )
FROM preferencia;


-- Sincronizar secuencia de TARJETA
SELECT setval(
               pg_get_serial_sequence('tarjeta', 'id'),
               COALESCE(MAX(id), 1),
               MAX(id) IS NOT NULL
       )
FROM tarjeta;
