# MS-Productos — Cocina Capital
Java 21, Spring Boot 3.5.7, Maven, PostgreSQL. Catálogo para componer promociones, no venta individual.
## Arranque
Crear `db_productos` en PostgreSQL (`CREATE DATABASE db_productos;`). Configurar DB_USER, DB_PASSWORD y opcionalmente DB_URL. Abrir pom.xml como proyecto Maven y ejecutar MsProductosApplication, o `mvn spring-boot:run`. Puerto 8083.
## API
GET /api/productos (filtros opcionales localId, categoria, disponible); GET /api/productos/{id}; POST /api/productos; PUT /api/productos/{id}; PATCH /api/productos/{id}/estado con {"disponible":false}; DELETE /api/productos/{id} (baja lógica, reversible). GET por ID incluye productos deshabilitados para conservar referencias.
Ejemplo POST:
```json
{"nombre":"Leche Asada","descr":"Postre tradicional chileno","localId":1,"precio":2990,"categoria":"POSTRE","subtipo":"REPOSTERIA"}
```
Los IDs se generan en BD; no coinciden necesariamente con los IDs del catálogo Android anterior. No hay carga inicial. El localId no se verifica remotamente todavía. No hay autenticación: solo desarrollo local, no exponer públicamente. No se ha compilado ni ejecutado. Integración futura: ms-promocion consulta GET por ID y verifica disponible y localId. No se implementa todavía comunicación remota ni invalidación de promociones.
