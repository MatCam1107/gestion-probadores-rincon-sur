# GestionProbadores_Grupo9 · Cambios de la v9

La v9 hace lo mismo que la v8. No cambian pantallas, reglas de negocio ni la base de datos
(misma versión de esquema, así que no se pierden datos). Lo que cambia es la organización del
código, para que siga la misma estructura que el proyecto de referencia del curso.

## Archivos modificados (10) y nuevo (1)

| Archivo | Cambio |
|---|---|
| `view/utils/CameraCapture.kt` | Nueva función `rememberCameraCapture()`: pide el permiso y abre la cámara. Antes esa lógica estaba dentro de `ReporteIncidenciaScreen.kt`. `guardarFotoTemporal()` queda igual. |
| `view/utils/PhotoBox.kt` (nuevo) | Componente reutilizable: foto tomada + botones Tomar / Cambiar / Quitar foto. |
| `view/utils/Animations.kt` | Ahora reúne las 3 animaciones: `AnimacionEntradaFormulario` (nueva), `Modifier.pulsoYRotacion()` (nueva) y las transiciones de navegación (sin cambios). |
| `view/ui/ReporteIncidenciaScreen.kt` | Usa `rememberCameraCapture`, `PhotoBox` y `AnimacionEntradaFormulario`. El formulario privado pasa a llamarse `IncidenciaFormScreen`. Variables con `rememberSaveable`. |
| `view/ui/CuentaFormScreen.kt` | Usa `AnimacionEntradaFormulario`. Variables con `rememberSaveable` y bandera `cargado` para no pisar lo editado. |
| `view/ui/LoginScreen.kt` | El logo usa `pulsoYRotacion()`. |
| `viewmodels/IncidenciaViewModel.kt` | Acceso a la base de datos en `Dispatchers.IO`. |
| `viewmodels/ProbadorViewModel.kt` | Acceso a la base de datos en `Dispatchers.IO`. |
| `viewmodels/UsuarioViewModel.kt` | Acceso a la base de datos en `Dispatchers.IO`. |
| `viewmodels/LoginViewModel.kt` | Acceso a la base de datos en `Dispatchers.IO`. |

## Detalle que conviene saber

- En el formulario de incidencia, la foto se descarta al tocar otro tipo de incidencia
  (en el `onClick` del chip). Antes lo hacía un `LaunchedEffect(tipo)`, que con
  `rememberSaveable` habría borrado la foto restaurada después de rotar el teléfono.
- Las funciones del ViewModel que terminan navegando (`alTerminar`) hacen la escritura con
  `withContext(Dispatchers.IO)` y vuelven al hilo principal antes de navegar.

## Sin cambios (en esta parte, la v9)

`Converters`, `MainActivity`, `AndroidManifest.xml`, `build.gradle.kts`, `libs.versions.toml`,
`ProbadorDao`, `UsoProbadorDao`, el resto de las pantallas y las pruebas unitarias.

---

# Adición posterior · RUT del cliente al ingresar (sobre la v9)

**Idea:** al asignar un probador, se pide el RUT de la persona (formato + dígito
verificador real), para tener trazabilidad si algo se pierde. Se guarda como texto simple
por ahora — sin tabla de clientes — pensado como base para una futura base de datos de
personas.

## Archivos modificados (7)

| Archivo | Cambio |
|---|---|
| `viewmodels/Validaciones.kt` | Nueva `errorRut(valor): String?` (formato `12345678-9` + módulo 11) y `normalizarRut(valor): String`. Mismo estilo `when {...}` que las demás validaciones. |
| `repository/models/Probador.kt` | Nuevo campo `rutCliente: String? = null`. Transiente: se llena en `registrarIngreso`, se limpia en `registrarSalida` (mismo patrón que `horaInicio`/`cantidadPrendas`). |
| `repository/models/UsoProbador.kt` | Nuevo campo `rutCliente: String = ""`. Permanente: queda en el historial de cada uso. |
| `repository/data/AppDatabase.kt` | `version` sube de `1` a `2` (nuevas columnas). Usa `fallbackToDestructiveMigration()`, así que solo reconstruye y resiembra los datos demo; no hace falta escribir una migración manual. |
| `viewmodels/ProbadorViewModel.kt` | `registrarIngreso(probadorId, prendas, rutCliente, sucursal)` ahora recibe y guarda el RUT normalizado. `registrarSalida` copia `probador.rutCliente` al `UsoProbador` que crea, y lo limpia del `Probador` al liberarlo. |
| `view/ui/Componentes.kt` | Nuevo `DialogoIngreso` (igual a `DialogoContador` + un `OutlinedTextField` de RUT con error en vivo). `DialogoContador` queda igual y se sigue usando para la salida. |
| `view/ui/DetalleProbadorScreen.kt` | `registrarIngreso` pasa de `(Int) -> Unit` a `(Int, String) -> Unit`. El diálogo de ingreso usa `DialogoIngreso`. Se muestra el RUT del cliente que está dentro (si hay) y en "Usos recientes". |
| `view/ui/HistorialScreen.kt` | Cada fila de uso muestra el RUT del cliente si quedó guardado. |
| `navegations/AppNavigation.kt` | La lambda que conecta la pantalla con el ViewModel ahora pasa también el `rut`. |

## Por qué el RUT vive en dos lugares

`UsoProbador` (el historial) solo se crea al **salir**, no al entrar — igual que pasaba con
`horaInicio`/`cantidadPrendas` antes de este cambio. Por eso el RUT se guarda primero como
dato transiente en `Probador` (mientras el cliente está adentro) y se copia al `UsoProbador`
recién al momento de la salida, cuando ese registro histórico se crea.

## Validación del RUT (para disertar)

`errorRut()` normaliza quitando puntos y pasando a mayúsculas, exige el formato
`cuerpo-dv` (1 a 8 dígitos, guion, dígito o K), y recalcula el dígito verificador con el
algoritmo módulo 11 estándar (multiplicadores 2 a 7 de derecha a izquierda; resto 11→"0",
10→"K"). Si no calza, muestra el error directamente bajo el campo del diálogo — no se cierra
hasta que el RUT sea válido.

## Sin cambios en esta adición

`ProbadorDao`, `UsoProbadorDao` (ambos usan `@Update`/`@Insert` sobre el objeto completo, sin
listar columnas), `Converters`, el resto de pantallas y ViewModels.
