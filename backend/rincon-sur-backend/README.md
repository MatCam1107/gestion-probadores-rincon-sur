# Gestión de Probadores — Backend Spring Boot (Tienda Departamental Rincón Sur)

Microservicio backend desarrollado para la asignatura **DSY1105 - Desarrollo de Aplicaciones Móviles** (Duoc UC), estructurado bajo el patrón por capas de `BackendSpringbootAtiendeAndroid`.

## 1. Arquitectura de Paquetes
- `controller/`: Controladores REST exponiendo endpoints para probadores, incidencias, usos y usuarios.
- `model/`: Entidades JPA (`Probador`, `Incidencia`, `UsoProbador`, `Usuario`, enum `EstadoProbador`) y DTO (`LoginRequest`).
- `repository/`: Interfaces que extienden `JpaRepository` con métodos derivados para consultas optimizadas.
- `service/`: Lógica de negocio transaccional (`@Transactional`), control de reglas de sala y excepciones.
- `exception/`: Excepciones de dominio (`ResourceNotFoundException`, `ConflictException`, `UnauthorizedException`) y `GlobalExceptionHandler` (`@RestControllerAdvice`).

## 2. Requisitos y Ejecución
1. Base de datos MySQL en `localhost:3306` con credenciales configuradas en `src/main/resources/application.properties`.
2. Para ejecutar con Maven Wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
   O en Windows PowerShell:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
3. El servicio inicia en `http://localhost:8080/`. Desde el emulador Android de Android Studio se accede vía `http://10.0.2.2:8080/`.

## 3. Endpoints Principales
- **Autenticación:** `POST /api/usuarios/login`
- **Probadores:** `GET /api/probadores`, `GET /api/probadores?sucursal={nombre}`, `GET /api/probadores/{id}`, `POST /api/probadores`, `PUT /api/probadores/{id}`, `PATCH /api/probadores/{id}/estado`, `DELETE /api/probadores/{id}`
- **Incidencias:** `GET /api/incidencias`, `GET /api/incidencias/{id}`, `POST /api/incidencias`, `PUT /api/incidencias/{id}`, `PATCH /api/incidencias/{id}/resolver`, `DELETE /api/incidencias/{id}`
- **Usos / Historial:** `GET /api/usos`, `GET /api/usos/{id}`, `POST /api/usos`, `DELETE /api/usos/{id}`, `DELETE /api/usos/probadores`
- **Usuarios:** `GET /api/usuarios`, `GET /api/usuarios/{id}`, `POST /api/usuarios`, `PUT /api/usuarios/{id}`, `DELETE /api/usuarios/{id}`
