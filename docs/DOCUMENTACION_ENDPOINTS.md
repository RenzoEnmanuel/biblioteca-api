# Documentación de endpoints – Biblioteca Universitaria API

- **URL base:** `http://localhost:8081`
- **Documentación interactiva (Swagger UI):** `http://localhost:8081/swagger-ui.html`
- **Especificación OpenAPI (JSON):** `http://localhost:8081/v3/api-docs`
- **Autenticación:** JWT. Enviar el encabezado `Authorization: Bearer <token>` en las rutas protegidas.
- **Formato:** todas las solicitudes y respuestas usan JSON. Los errores devuelven `{ "error": "mensaje" }`.

## Resumen

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/registro` | Público | Registra un usuario con rol USUARIO |
| POST | `/api/auth/login` | Público | Inicia sesión y devuelve un JWT |
| GET | `/api/libros?q=` | Público | Lista o busca libros por título o autor |
| GET | `/api/libros/{id}` | Público | Consulta un libro |
| POST | `/api/libros` | ADMIN | Crea un libro |
| PUT | `/api/libros/{id}` | ADMIN | Actualiza un libro y sus ejemplares |
| DELETE | `/api/libros/{id}` | ADMIN | Da de baja un libro (baja lógica) |
| POST | `/api/prestamos` | ADMIN | Registra un préstamo (14 días) |
| PATCH | `/api/prestamos/{id}/devolucion` | ADMIN | Registra la devolución |
| GET | `/api/prestamos/mios` | ADMIN / USUARIO | Historial de la cuenta autenticada |
| GET | `/api/prestamos` | ADMIN | Historial completo |
| GET | `/api/usuarios` | ADMIN | Lista usuarios |
| GET | `/api/usuarios/{id}` | ADMIN | Consulta un usuario |

## Códigos de respuesta

| Código | Significado |
|---|---|
| 200 / 201 / 204 | Operación correcta (OK / creado / sin contenido) |
| 400 | Datos inválidos |
| 401 | Falta el token, es inválido o expiró; o credenciales incorrectas en el login |
| 403 | Token válido, pero el rol no tiene permiso |
| 404 | Recurso no encontrado |
| 409 | Conflicto (ISBN o usuario duplicado, sin ejemplares, préstamo ya devuelto) |

## Autenticación

### POST `/api/auth/registro` (público)
Solicitud:
```json
{ "username": "estudiante01", "password": "ClaveSegura123",
  "nombre": "Estudiante Uno", "correo": "estudiante01@correo.com" }
```
Respuesta **201**:
```json
{ "token": "eyJhbGciOi...", "tipo": "Bearer", "expiraEnSegundos": 3600,
  "username": "estudiante01", "rol": "USUARIO" }
```
Errores: 400 (datos inválidos), 409 (usuario o correo ya existe).

### POST `/api/auth/login` (público)
Solicitud:
```json
{ "username": "admin", "password": "Admin123!" }
```
Respuesta **200:** igual que el registro, con `"rol": "ADMIN"`. Error: 401 (credenciales incorrectas).

## Libros

### GET `/api/libros?q=clean` (público)
Respuesta **200:**
```json
[ { "id": 1, "titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "9780132350884",
    "editorial": "Prentice Hall", "anioPublicacion": 2008, "ejemplares": 3,
    "disponibles": 3, "activo": true } ]
```

### GET `/api/libros/{id}` (público)
Respuesta **200:** un libro (mismo formato). Error: 404.

### POST `/api/libros` (ADMIN)
Solicitud:
```json
{ "titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "9780132350884",
  "editorial": "Prentice Hall", "anioPublicacion": 2008, "ejemplares": 3 }
```
Respuesta **201:** el libro creado. Errores: 400, 401, 403, 409 (ISBN duplicado).

### PUT `/api/libros/{id}` (ADMIN)
Mismo cuerpo que el POST (el ISBN no se modifica). Respuesta **200:** el libro actualizado.
Errores: 400 (ejemplares menores a los prestados), 401, 403, 404.

### DELETE `/api/libros/{id}` (ADMIN)
Respuesta **204** sin cuerpo. El libro deja de aparecer en el catálogo, pero se conserva en la base de datos.
Errores: 401, 403, 404.

## Préstamos

### POST `/api/prestamos` (ADMIN)
Solicitud:
```json
{ "libroId": 1, "usuarioId": 2 }
```
Respuesta **201:**
```json
{ "id": 1, "libroId": 1, "titulo": "Clean Code", "username": "estudiante01",
  "fechaPrestamo": "2026-12-07", "fechaVencimiento": "2026-12-21",
  "fechaDevolucion": null, "estado": "ACTIVO" }
```
Errores: 400, 401, 403, 404 (libro o usuario inexistente), 409 (sin ejemplares o el usuario ya tiene ese libro).

### PATCH `/api/prestamos/{id}/devolucion` (ADMIN)
Sin cuerpo. Respuesta **200:** el préstamo con `"estado": "DEVUELTO"` y `fechaDevolucion`.
Errores: 401, 403, 404, 409 (ya devuelto).

### GET `/api/prestamos/mios` (ADMIN / USUARIO)
Devuelve solo los préstamos de la cuenta autenticada. Respuesta **200:** lista de préstamos. Error: 401.

### GET `/api/prestamos` (ADMIN)
Devuelve todos los préstamos. Respuesta **200:** lista de préstamos. Errores: 401, 403.

## Usuarios (solo ADMIN)

### GET `/api/usuarios`
Respuesta **200:**
```json
[ { "id": 1, "username": "admin", "nombre": "Administrador",
    "correo": "admin@biblioteca.local", "rol": "ADMIN", "activo": true } ]
```

### GET `/api/usuarios/{id}`
Respuesta **200:** un usuario. Errores: 401, 403, 404.

## Reglas de negocio
- El registro público siempre asigna el rol USUARIO.
- Un préstamo dura 14 días y descuenta un ejemplar disponible.
- Un usuario no puede tener el mismo libro prestado dos veces a la vez.
- La devolución libera el ejemplar y solo puede registrarse una vez.
- Los ejemplares de un libro no pueden ser menos que los prestados.
