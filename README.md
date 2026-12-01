# Gestión de Probadores — Rincón Sur

Aplicación móvil Android para gestionar la ocupación y operación de los probadores de la tienda Rincón Sur.

## Tecnologías

- Kotlin
- Jetpack Compose
- Arquitectura MVVM
- Room para persistencia local
- Retrofit para consumo de APIs REST
- StateFlow y corrutinas
- JUnit y Kotest para pruebas unitarias

## Funcionalidades

- Inicio de sesión de usuarios.
- Gestión de cuentas y roles.
- Administración de sucursales.
- Visualización del estado de los probadores.
- Registro de prendas y tiempos de uso.
- Reporte de incidencias.
- Historial y alertas.
- Funcionamiento local mediante Room cuando el backend no está disponible.
- Consumo de una API REST externa mediante la pantalla “API externa”.

## API externa

La aplicación consume la API pública JSONPlaceholder mediante Retrofit y muestra publicaciones externas dentro de la pantalla **API externa**.

## Pruebas unitarias

El proyecto incluye pruebas con JUnit y Kotest para validar:

- Correos corporativos.
- Contraseñas.
- Nombres y descripciones.
- RUT.
- Reglas de usuarios.
- Duración y estado de uso de los probadores.

## Estructura principal

- `repository`: acceso a datos locales y remotos.
- `repository/data`: base de datos Room y DAOs.
- `repository/models`: entidades del proyecto.
- `repository/remote`: servicios Retrofit.
- `viewmodels`: lógica de presentación y estados reactivos.
- `view`: pantallas construidas con Jetpack Compose.
- `test`: pruebas unitarias.

## Ejecución

1. Abrir el proyecto en Android Studio.
2. Sincronizar Gradle.
3. Seleccionar un emulador Android.
4. Ejecutar la configuración `app`.

Para ejecutar las pruebas:

    app > Tasks > other > testDebugUnitTest

## Integrantes

- Nicolás Rojas
- Elvira San Martín

Proyecto desarrollado para la asignatura DSY1105 — Desarrollo de Aplicaciones Móviles, Duoc UC.
