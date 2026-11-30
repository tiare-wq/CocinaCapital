# MS Promoción — Cocina Capital
Java 21, Spring Boot 3.5.7, Spring Cloud 2025.0.0, PostgreSQL.

## Arranque
Crear `ms_promocion` en PostgreSQL. Configurar DB_USER, DB_PASSWORD y ADMIN_PASSWORD (obligatoria); ADMIN_USER por defecto admin. Levantar ms-productos en 8083, con su catálogo cargado. PRODUCTOS_URL permite cambiar la URL. Ejecutar `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). Puerto 8082.

## API
GET /api/promociones, /activas, /inactivas, /{id}: públicos.
POST /api/promociones, PUT /api/promociones/{id}, PATCH /api/promociones/{id}/estado?habilitada=false, DELETE /api/promociones/{id}: HTTP Basic administrador provisional, solo desarrollo local.
Ejemplo POST (usar IDs reales de productos del mismo local):
```json
{"localId":1,"productoIds":[1,2],"titulo":"Sabores Chilenos","descripcion":"Combo","descuento":20,"imagen":"promo1","fechaInicio":"2026-11-01T00:00:00","fechaTermino":"2027-12-31T23:59:59"}
```
OpenFeign consulta GET /api/productos/{id} al crear, modificar o habilitar. Producto inexistente, no disponible o de otro local: 400; error remoto: 503. Vigencia calculada en America/Santiago, extremos inclusivos. Los cambios posteriores del catálogo no se sincronizan automáticamente; falta revalidar al canjear. El descuento es porcentual; no se calcula ni persiste el precio final. DELETE elimina físicamente; usar deshabilitación para preservar referencias. No hay canje ni autenticación de usuarios implementados aquí.

## Integración futura
Android: Retrofit, DTO y mapeo a modelos existentes; emulador usa http://10.0.2.2:8082/. Usuarios debe exponer API de login y emitir tokens; validar tokens y roles en servicios protegidos. No enviar credenciales de administrador dentro del APK. HTTP local solamente; HTTPS en producción.

## Verificación
No se pudo ejecutar Maven en el entorno de generación: descarga del wrapper bloqueada. Compilar y probar antes de integrar.
