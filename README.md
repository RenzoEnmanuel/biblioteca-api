# Biblioteca Universitaria API

Backend REST de biblioteca universitaria desarrollado con Java 21, Spring Boot, Spring Security, JWT, Spring Data JPA, Hibernate y PostgreSQL. Organiza las responsabilidades en modelos, repositorios, servicios y controladores.

## Pasos para ejecutar la API

### 1. Instalar los requisitos

- Java JDK 21 y confirmar con `java -version`.
- Docker Desktop iniciado, para levantar PostgreSQL con Docker Compose.
- Postman, si quieres ejecutar las solicitudes de ejemplo.

El proyecto incluye Maven Wrapper (`mvnw.cmd`), así que no necesitas instalar Maven por separado.

### 2. Abrir la carpeta del proyecto

Abre PowerShell en la carpeta `biblioteca`, la misma carpeta donde están `pom.xml` y `docker-compose.yml`. Por ejemplo:

```powershell
cd "C:\ruta\donde\clonaste\biblioteca"
```

### 3. Iniciar la base de datos

```powershell
docker compose up -d postgres
docker compose ps
```

Espera a que el contenedor `biblioteca-postgres` aparezca como `healthy`. La configuración local crea la base `biblioteca_db` con usuario `postgres` y contraseña `postgres`.

### 4. Iniciar la API

En la misma carpeta, ejecuta:

```powershell
.\mvnw.cmd spring-boot:run
```

La primera ejecución puede tardar mientras Maven descarga las dependencias. Cuando Spring Boot indique que inició, la API estará disponible en `http://localhost:8081`.

### 5. Abrir la documentación interactiva

Abre [Swagger UI](http://localhost:8081/swagger-ui.html). Desde allí puedes revisar los endpoints y enviar solicitudes. Para las rutas protegidas, usa **Authorize** y pega el JWT que recibas al iniciar sesión.

> ⚠️ **Advertencia: si la base de datos no arranca**
>
> Si `docker compose up -d postgres` muestra un error, revisa estos casos:
>
> | Mensaje de error | Causa | Solución |
> |---|---|---|
> | `port is already allocated` o `Only one usage of each socket address` | Otro programa usa el puerto `5450` | Usar otro puerto (ver abajo) |
> | `container name "/biblioteca-postgres" is already in use` | Quedó un contenedor anterior con ese nombre | `docker rm -f biblioteca-postgres` y repetir el comando |
> | `Cannot connect to the Docker daemon` | Docker Desktop no está abierto | Abrir Docker Desktop, esperar a que inicie y repetir |
>
> **Cambiar el puerto de la base de datos** (ejemplo con `5460`, y la API en `8090`):
>
> ```powershell
> docker compose down
> $env:DB_PORT = "5460"
> $env:DB_URL = "jdbc:postgresql://localhost:5460/biblioteca_db"
> $env:PORT = "8090"
> docker compose up -d postgres
> .\mvnw.cmd spring-boot:run
> ```
>
> En ese caso Swagger queda en `http://localhost:8090/swagger-ui.html`.
>
> El PostgreSQL instalado en Windows usa el puerto `5432`, por lo que **no** debería chocar con este proyecto.
⚠️ Dos cosas importantes
Ese texto asume que ya cambiaste la línea del docker-compose.yml a "${DB_PORT:-5450}:5432". Sin ese cambio, DB_PORT no hace nada.
Los mensajes de error de la tabla son los más comunes, pero no los probamos todos. Si te acuerdas de qué decía tu error real, dímelo y lo ajusto para que sea exacto.

### 6. Probar el flujo básico

1. En Postman importa `postman/Biblioteca.postman_collection.json`.
2. Ejecuta **Registro usuario** para crear una cuenta con rol `USUARIO`.
3. Ejecuta **Login admin** con las credenciales iniciales locales: usuario `admin`, contraseña `Admin123!`. El sistema crea esta cuenta al iniciar por primera vez.
4. Con el token del administrador, ejecuta **Crear libro (ADMIN)**.
5. Ejecuta **GET `/api/usuarios`** con el token ADMIN para consultar el ID del usuario registrado y actualiza la variable `usuarioId` de la colección.
6. Ejecuta **Registrar préstamo (ADMIN)**, **Mis préstamos** y luego **Registrar devolución (ADMIN)**.

También puedes importar la colección y ejecutar solicitudes individuales. El token es una variable de colección; vuelve a hacer login con el usuario que corresponda cuando cambies de rol.

### 7. Detener la aplicación

Detén Spring Boot con `Ctrl+C`. Para detener PostgreSQL, desde la carpeta del proyecto ejecuta:

```powershell
docker compose down
```

Para eliminar también los datos de la base local (incluidos libros y usuarios), usa `docker compose down -v`.

### Ejecutar desde IntelliJ IDEA (alternativa)

1. *File > Open* y elige la carpeta `biblioteca`; espera a que Maven importe las dependencias.
2. En *File > Project Structure > Project* selecciona un **SDK 21** (si no aparece, *Add SDK > Download JDK > versión 21*).
3. Abre `BibliotecaApplication.java` y pulsa el botón ▶ junto al método `main`.

### Configuración

La aplicación lee estas variables de entorno: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION_MINUTES`, `ADMIN_USERNAME` y `ADMIN_PASSWORD`. `JWT_SECRET` debe tener al menos 32 bytes. Puedes configurarlas en PowerShell antes de iniciar el backend, por ejemplo:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5450/biblioteca_db"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "postgres"
$env:JWT_SECRET = "cambia-esta-clave-por-una-clave-segura-de-mas-de-32-bytes"
$env:ADMIN_USERNAME = "admin"
$env:ADMIN_PASSWORD = "Admin123!"
.\mvnw.cmd spring-boot:run
```

La cuenta ADMIN se crea solo si el nombre configurado todavía no existe. Cambia las credenciales locales antes de exponer el servicio.

## Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/registro` | Público | Registra usuario con rol USUARIO |
| POST | `/api/auth/login` | Público | Autentica y entrega JWT |
| GET | `/api/libros?q=` | Público | Lista y busca por título o autor |
| GET | `/api/libros/{id}` | Público | Consulta detalle de libro |
| POST | `/api/libros` | ADMIN | Crea libro |
| PUT | `/api/libros/{id}` | ADMIN | Actualiza libro y ejemplares |
| DELETE | `/api/libros/{id}` | ADMIN | Da de baja el libro (baja lógica) |
| POST | `/api/prestamos` | ADMIN | Registra préstamo por usuario y libro, plazo de 14 días |
| PATCH | `/api/prestamos/{id}/devolucion` | ADMIN | Registra devolución y libera ejemplar |
| GET | `/api/prestamos/mios` | ADMIN/USUARIO | Historial de la cuenta autenticada |
| GET | `/api/prestamos` | ADMIN | Historial completo |
| GET | `/api/usuarios` | ADMIN | Lista usuarios y sus IDs para registrar préstamos |
| GET | `/api/usuarios/{id}` | ADMIN | Consulta usuario |

Para rutas protegidas envía `Authorization: Bearer <token>`. El alta pública asigna siempre USUARIO. Las contraseñas se almacenan con BCrypt; JWT no mantiene sesión. Validaciones y errores se responden como JSON con estados HTTP apropiados.

## Modelo entidad-relación

```mermaid
erDiagram
  USUARIO ||--o{ PRESTAMO : realiza
  LIBRO ||--o{ PRESTAMO : corresponde
  USUARIO { bigint id PK string username UK string password string nombre string correo UK string rol }
  LIBRO { bigint id PK string isbn UK string titulo string autor int ejemplares int disponibles }
  PRESTAMO { bigint id PK bigint usuario_id FK bigint libro_id FK date fecha_prestamo date fecha_vencimiento date fecha_devolucion string estado }
```

## Postman e informe

Importa `postman/Biblioteca.postman_collection.json`; la colección documenta registro, login, catálogo y flujos de administración. Al ejecutar registro/login conserva el token en una variable. Inicia sesión como administrador para probar altas, préstamos y devoluciones.

Para entregar, publica esta carpeta en GitHub con permisos de lectura para el docente y agrega al informe técnico capturas de ejecuciones reales de Postman y el enlace del repositorio. El enlace y las capturas dependen de la cuenta/ejecución de tu equipo.
