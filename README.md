# reparaya-user-service

Microservicio de gestión de usuarios del sistema ReparaYa.
Complementa la identidad gestionada por Keycloak con datos adicionales persistidos en PostgreSQL.

## Puerto: `8084`

## Responsabilidades

- Registrar usuarios del sistema con su `keycloakId` como referencia
- Gestionar roles: AUTORIDAD, SUPERVISOR, EMPRESA, ADMIN
- Controlar estado: ACTIVO, INACTIVO, SUSPENDIDO
- Registrar último acceso
- Proveer endpoints de consulta a otros microservicios

## Arquitectura

```
src/main/java/pe/edu/reparaya/user/
├── domain/
│   ├── model/          Usuario, RolEnum, UsuarioEstadoEnum
│   └── port/           UsuarioRepository (interfaz)
├── application/
│   ├── usecase/        UsuarioUseCase
│   ├── dto/            UserDtos (request/response)
│   └── mapper/         UsuarioMapper (MapStruct)
├── infrastructure/
│   ├── persistence/    UsuarioEntity, JpaRepository, Adapter
│   └── web/            UsuarioController
└── config/             SecurityConfig
```

## Endpoints

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| GET | `/api/users` | ADMIN | Listar todos |
| GET | `/api/users/{id}` | ADMIN, AUTORIDAD | Obtener por ID |
| GET | `/api/users/keycloak/{id}` | ADMIN, AUTORIDAD | Obtener por Keycloak ID |
| GET | `/api/users/by-role/{rol}` | ADMIN | Listar por rol |
| POST | `/api/users` | ADMIN | Crear usuario |
| PATCH | `/api/users/{id}` | ADMIN | Actualizar nombre |
| PATCH | `/api/users/{id}/role` | ADMIN | Cambiar rol |
| PATCH | `/api/users/{id}/status` | ADMIN | Cambiar estado |
| POST | `/api/users/access/{keycloakId}` | ADMIN, AUTORIDAD | Registrar acceso |

**Públicos (sin token):**
- `GET /actuator/health`
- `GET /swagger-ui.html`
- `GET /v3/api-docs`

## Configuración local

### 1. Ejecutar el schema SQL en Neon
```sql
-- Ejecutar src/main/resources/schema-users.sql en tu BD Neon
```

### 2. Crear `.env` desde el ejemplo
```powershell
copy .env.example .env
# Completar con tus datos de Neon y Keycloak
```

### 3. Levantar
```powershell
mvn spring-boot:run
```

### 4. Verificar
```
http://localhost:8084/actuator/health
http://localhost:8084/swagger-ui.html
```

## Obtener token JWT para pruebas

```powershell
# En Postman: POST http://localhost:8080/realms/reparaya/protocol/openid-connect/token
# Body x-www-form-urlencoded:
# grant_type=password
# client_id=reparaya-web
# username=admin
# password=admin123
```

## Variables de entorno

| Variable | Descripción | Default |
|---|---|---|
| `DB_URL` | JDBC URL de Neon con schema=users | localhost:5432 |
| `DB_USER` | Usuario de PostgreSQL | postgres |
| `DB_PASSWORD` | Contraseña de PostgreSQL | postgres |
| `KEYCLOAK_URL` | URL base de Keycloak | http://localhost:8080 |
| `KEYCLOAK_REALM` | Nombre del realm | reparaya |

## Dependencias

- `reparaya-shared:1.0.0` — desde GitHub Packages
- Spring Boot 3.4.1
- Spring Security OAuth2 Resource Server
- Spring Data JPA + PostgreSQL
- MapStruct + Lombok
- OpenAPI/Swagger
