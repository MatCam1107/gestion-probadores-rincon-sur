# Gestión de Probadores — Tienda Departamental Rincón Sur

Aplicación móvil Android nativa integrada con un microservicio REST en Spring Boot y base de datos MariaDB para digitalizar y controlar en tiempo real la ocupación de probadores, tiempos de espera, conteo de prendas e incidencias en sala de la tienda departamental **Rincón Sur**.

Proyecto desarrollado por el **Grupo 9** para la asignatura **DSY1105 — Desarrollo de Aplicaciones Móviles (Duoc UC)**.

---

## Integrantes y Distribución de Responsabilidades

| Integrante | Rol / Módulo Principal | Aportes Clave |
| :--- | :--- | :--- |
| **Nicolás Rojas** | Backend, Operaciones, Sincronización y Release | Microservicio Spring Boot + MariaDB, cliente Retrofit central (`ApiService` / `RetrofitInstance`), repositorio híbrido Room + Retrofit (`ProbadorRepository`), `ProbadorViewModel`, `IncidenciaViewModel`, pruebas unitarias con MockK (`ProbadorRepositoryTest`, `IncidenciaViewModelTest`), generación de llave `.jks` y compilación de `app-release.apk`. |
| **Elvira San Martín** | Usuarios, API Externa, Validaciones y Documentación | `UsuarioRepository` (Login/CRUD con Retrofit + fallback Room), `LoginViewModel` y `UsuarioViewModel`, integración de API REST externa (`ExternalApiService` / `ExternalApiScreen`), pruebas unitarias con Kotest (`ValidacionesKotest`, `ModelosKotest`), recursos UI y documentación. |

---

## Stack Tecnológico

### Aplicación Móvil (Frontend Android)
* **Lenguaje:** Kotlin 2.0.21 (JDK 17)
* **Interfaz de Usuario:** Jetpack Compose + Material Design 3 (tema claro para Colaborador, tema oscuro ejecutivo para Administrador)
* **Arquitectura:** MVVM (Model-View-ViewModel) con flujo unidireccional de estado (`StateFlow` y `SharedFlow`) y corrutinas
* **Persistencia Local:** Room (SQLite, versión 2) con KSP y estrategia *offline-first*
* **Consumo REST:** Retrofit 2.11.0 + Converter Gson
* **Recursos Nativos:** CameraX (captura fotográfica de evidencias), Coil (carga de imágenes), Notificaciones locales (`POST_NOTIFICATIONS`) y alertas hápticas/vibración
* **Pruebas Unitarias:** JUnit 4/5 (`useJUnitPlatform()`), Kotest 5.8.0, MockK 1.13.10 y `kotlinx-coroutines-test`

### Microservicio (Backend)
* **Framework:** Spring Boot 3.3.5 (Java 17, Maven)
* **Persistencia:** Spring Data JPA, Hibernate ORM y MariaDB / MySQL
* **Validación y Manejo de Errores:** Jakarta Validation y `GlobalExceptionHandler` centralizado

---

## Funcionalidades Principales

### Perfil Colaborador (Tema Claro)
* **Autenticación corporativa:** Validación de correo `@rinconsur.cl`, contraseña mínima de 8 caracteres y verificación de cuenta activa.
* **Panel de probadores en tiempo real:** Visualización por sucursal asignada con 5 estados (`LIBRE`, `OCUPADO`, `EXCEDIDO`, `REVISAR`, `CLAUSURADO`) y control de fila de espera con asignación rápida.
* **Registro de ingreso y salida:** Conteo de prendas de entrada/salida, validación de RUT chileno con dígito verificador (módulo 11) y cronómetro automático con límite de 15 minutos.
* **Reporte y gestión de incidencias (CRUD):** Registro de prenda olvidada de tienda, objeto del cliente o prendas faltantes con captura de fotografía mediante **CameraX**. Al reportar una incidencia, el probador pasa automáticamente a estado `REVISAR` y vuelve a `LIBRE` cuando no quedan incidencias pendientes.
* **Alertas e historial:** Detección automática de probadores excedidos en tiempo, notificaciones locales con vibración e historial de usos con trazabilidad de faltantes.

### Perfil Administrador (Tema Oscuro)
* **Supervisión multisucursal:** Vista consolidada de las 4 sucursales (*Plaza Norte*, *Mall Vespucio*, *Mall Tobalaba*, *Costanera Center* — 21 probadores en total) con métricas en vivo.
* **Gestión de cuentas (CRUD):** Creación, edición, activación/desactivación y asignación de roles y sucursales para colaboradores.
* **Control de incidencias e historial:** Revisión, resolución y seguimiento histórico de toda la operación.

### Integración Híbrida y API Externa
* **Sincronización Room + Retrofit:** Las operaciones se persisten localmente en Room y se sincronizan con el backend Spring Boot; si el servidor no está disponible, la aplicación continúa operando de forma local sin interrupciones.
* **Pantalla API Externa:** Consumo en vivo de la API pública **JSONPlaceholder** mediante un cliente Retrofit independiente (`ExternalRetrofitInstance`).

---

## Endpoints Utilizados

### 1. Microservicio Propio — Rincón Sur Backend
* **URL Base (Emulador Android):** `http://10.0.2.2:8080/`
* **URL Base (Localhost PC):** `http://localhost:8080/`

| Recurso | Método | Endpoint | Descripción |
| :--- | :--- | :--- | :--- |
| **Probadores** | `GET` | `/api/probadores` | Lista todos los probadores y su estado actual. |
| **Probadores** | `PUT` | `/api/probadores/{id}` | Actualiza estado, prendas, hora de inicio, motivo de clausura o RUT del cliente. |
| **Usos (Historial)** | `GET` | `/api/usos` | Obtiene el historial de usos registrados. |
| **Usos (Historial)** | `POST` | `/api/usos` | Registra un uso completado al liberar un probador. |
| **Usos (Historial)** | `DELETE` | `/api/usos` | Elimina registros de historial por lista de probadores. |
| **Incidencias** | `GET` | `/api/incidencias` | Lista todas las incidencias registradas. |
| **Incidencias** | `POST` | `/api/incidencias` | Crea una nueva incidencia asociada a un probador. |
| **Incidencias** | `PUT` | `/api/incidencias/{id}` | Edita la descripción o marca una incidencia como resuelta. |
| **Incidencias** | `DELETE` | `/api/incidencias/{id}` | Elimina una incidencia por su ID. |
| **Usuarios** | `POST` | `/api/usuarios/login` | Valida credenciales (`LoginRequest`) y retorna el usuario autenticado. |
| **Usuarios** | `GET` | `/api/usuarios` | Lista las cuentas registradas en el sistema. |
| **Usuarios** | `POST` | `/api/usuarios` | Crea una nueva cuenta de colaborador o administrador. |
| **Usuarios** | `PUT` | `/api/usuarios/{id}` | Actualiza los datos, rol o estado de una cuenta. |
| **Usuarios** | `DELETE` | `/api/usuarios/{id}` | Elimina una cuenta de usuario. |

### 2. API REST Externa — JSONPlaceholder
* **URL Base:** `https://jsonplaceholder.typicode.com/`

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/posts` | Obtiene publicaciones externas mostradas en la pantalla **API externa** (`ExternalApiScreen.kt`). |

---

## Estructura del Repositorio

```text
gestion-probadores-rincon-sur/
├── backend/
│   └── rincon-sur-backend/                 # Microservicio Spring Boot (Java 17 + Maven)
│       ├── pom.xml
│       └── src/main/
│           ├── java/com/rinconsur/probadores/
│           │   ├── controller/             # Endpoints REST (Probador, Incidencia, Uso, Usuario)
│           │   ├── service/                # Lógica de negocio
│           │   ├── repository/             # Repositorios Spring Data JPA
│           │   ├── model/                  # Entidades JPA y DTOs
│           │   └── exception/              # Manejo global de excepciones
│           └── resources/
│               ├── application.properties  # Configuración MariaDB / JPA / Puerto 8080
│               └── data.sql                # Carga inicial de sucursales, probadores y usuarios
│
└── mobile/
    └── GestionProbadores_Grupo9/           # App Android (Kotlin + Jetpack Compose + MVVM)
        └── app/src/
            ├── main/java/cl/duoc/gestionprobadores/grupo9/
            │   ├── MainActivity.kt
            │   ├── navegations/            # Grafo de navegación (AppNavigation.kt)
            │   ├── repository/
            │   │   ├── data/               # Room: AppDatabase, DAOs y Converters
            │   │   ├── models/             # Entidades: Probador, Incidencia, UsoProbador, Usuario
            │   │   ├── remote/             # Retrofit: ApiService, RetrofitInstance, ExternalApiService
            │   │   ├── ProbadorRepository.kt
            │   │   └── UsuarioRepository.kt
            │   ├── viewmodels/             # Login, Probador, Incidencia, Usuario, ExternalApi, Validaciones
            │   └── view/
            │       ├── ui/                 # Pantallas Jetpack Compose
            │       ├── theme/              # Paleta de colores y temas Claro/Oscuro (M3)
            │       └── utils/              # CameraCapture, PhotoBox, Animations, Formatos, Notificaciones
            └── test/java/cl/duoc/gestionprobadores/grupo9/
                ├── IncidenciaViewModelTest.kt
                ├── ProbadorRepositoryTest.kt
                ├── ModelosKotest.kt
                ├── ValidacionesKotest.kt
                ├── UsoProbadorTest.kt
                └── ValidacionesTest.kt
```

---

## Pasos para Ejecutar el Proyecto

### 1. Levantar la Base de Datos (MariaDB)
Asegúrate de tener MariaDB corriendo en el puerto `3306` con el usuario `root` (sin contraseña por defecto, según `application.properties`). La base de datos y las tablas se inicializan automáticamente junto con `data.sql`.

### 2. Ejecutar el Backend Spring Boot
Desde una terminal en la carpeta del microservicio:
```bash
cd backend/rincon-sur-backend
mvn spring-boot:run
```
Verifica que el servidor esté activo abriendo en tu navegador:
`http://localhost:8080/api/probadores`

### 3. Ejecutar la Aplicación Android
1. Abre **Android Studio** y selecciona la carpeta `mobile/GestionProbadores_Grupo9`.
2. Espera a que termine la sincronización de **Gradle**.
3. Verifica que `RetrofitInstance.kt` apunte a `http://10.0.2.2:8080/` para conectar el emulador con tu backend local.
4. Selecciona un emulador Android (API 33 o superior) y presiona **Run 'app'** (`Shift + F10`).

### Credenciales de Prueba Precargadas

| Correo Electrónico | Contraseña | Rol | Sucursales Asignadas |
| :--- | :--- | :--- | :--- |
| `admin@rinconsur.cl` | `12345678` | `ADMINISTRADOR` | Todas (Plaza Norte, Mall Vespucio, Mall Tobalaba, Costanera Center) |
| `ana.rojas@rinconsur.cl` | `12345678` | `COLABORADOR` | Plaza Norte |
| `carlos.perez@rinconsur.cl` | `12345678` | `COLABORADOR` | Plaza Norte, Mall Vespucio, Mall Tobalaba |
| `maria.lopez@rinconsur.cl` | `12345678` | `COLABORADOR` | Mall Vespucio |

---

## Pruebas Unitarias

La suite de pruebas unitarias valida la lógica de negocio, validaciones de formularios, sincronización con repositorios simulados y comportamiento de ViewModels utilizando **JUnit 4/5**, **Kotest** y **MockK**:

* **`ValidacionesKotest.kt` / `ValidacionesTest.kt`:** Correos `@rinconsur.cl`, contraseñas, nombres, descripciones y validación de RUT chileno (módulo 11).
* **`ModelosKotest.kt` / `UsoProbadorTest.kt`:** Cálculo de duración de uso, detección de prendas faltantes, exceso de tiempo (>15 min) y roles/sucursales de usuario.
* **`ProbadorRepositoryTest.kt`:** Pruebas con MockK sobre sincronización Room + Retrofit y manejo seguro ante fallos de red.
* **`IncidenciaViewModelTest.kt`:** Pruebas con MockK + Coroutines Test validando que descripciones vacías no inserten ni actualicen registros.

### Cómo ejecutar las pruebas
Desde Android Studio (`Gradle > app > Tasks > verification > testDebugUnitTest`) o por terminal:
```bash
cd mobile/GestionProbadores_Grupo9
./gradlew testDebugUnitTest
```
*(En Windows PowerShell: `.\gradlew.bat testDebugUnitTest`)*

---

## Generación del APK Firmado y Llave `.jks`

La aplicación fue compilada en variante **`release`** y firmada digitalmente desde Android Studio (`Build > Generate Signed App Bundle or APK > APK`):

* **Ejecutable generado:** `app-release.apk`
* **Keystore utilizada:** `rincon_sur_release.jks`
* **Alias de firma:** `rinconsur_key`

### Evidencia de APK Firmado y Keystore
*(Reemplaza esta línea arrastrando tu captura de `app-release.apk` y `rincon_sur_release.jks` al editar el `README.md` en GitHub, o guárdala en `docs/evidencia-apk-jks.png`)*:

![Evidencia APK firmado y archivo JKS](docs/evidencia-apk-jks.png)

---

## Control de Versiones

* **Repositorio GitHub:** [MatCam1107/gestion-probadores-rincon-sur](https://github.com/MatCam1107/gestion-probadores-rincon-sur)
* **Estrategia de ramas:** Desarrollo en ramas por integrante (`feature/nicolas-operaciones` y `feature/elvira-integracion`) integradas en `main` tras validación de pruebas unitarias.