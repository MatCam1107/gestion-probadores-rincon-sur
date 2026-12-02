package cl.duoc.gestionprobadores.grupo9.navegations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duoc.gestionprobadores.grupo9.repository.models.Usuario
import cl.duoc.gestionprobadores.grupo9.view.ui.AlertasScreen
import cl.duoc.gestionprobadores.grupo9.view.ui.CuentaFormScreen
import cl.duoc.gestionprobadores.grupo9.view.ui.CuentasScreen
import cl.duoc.gestionprobadores.grupo9.view.ui.DetalleProbadorScreen
import cl.duoc.gestionprobadores.grupo9.view.ui.ExternalApiScreen
import cl.duoc.gestionprobadores.grupo9.view.ui.HistorialScreen
import cl.duoc.gestionprobadores.grupo9.view.ui.HostSnackbarApp
import cl.duoc.gestionprobadores.grupo9.view.ui.IncidenciasScreen
import cl.duoc.gestionprobadores.grupo9.view.ui.LoginScreen
import cl.duoc.gestionprobadores.grupo9.view.ui.PanelProbadoresScreen
import cl.duoc.gestionprobadores.grupo9.view.ui.ReporteIncidenciaScreen
import cl.duoc.gestionprobadores.grupo9.view.utils.navEnterTransition
import cl.duoc.gestionprobadores.grupo9.view.utils.navExitTransition
import cl.duoc.gestionprobadores.grupo9.view.utils.navPopEnterTransition
import cl.duoc.gestionprobadores.grupo9.view.utils.navPopExitTransition
import cl.duoc.gestionprobadores.grupo9.viewmodels.IncidenciaViewModel
import cl.duoc.gestionprobadores.grupo9.viewmodels.LoginViewModel
import cl.duoc.gestionprobadores.grupo9.viewmodels.ProbadorViewModel
import cl.duoc.gestionprobadores.grupo9.viewmodels.UsuarioViewModel

object Routes {
    const val LOGIN = "login"
    const val PANEL = "panel"
    const val DETALLE = "detalle/{probadorId}"
    const val REPORTE = "reporte?probadorId={probadorId}"
    const val ALERTAS = "alertas"
    const val INCIDENCIAS = "incidencias"
    const val HISTORIAL = "historial"
    const val CUENTAS = "cuentas"
    const val CUENTA = "cuenta/{usuarioId}"
    const val EXTERNAL_API = "external-api"

    fun detalle(id: Int) = "detalle/$id"
    fun reporte(id: Int = 0) = "reporte?probadorId=$id"
    fun cuenta(id: Int = 0) = "cuenta/$id"
}

private data class Destino(
    val route: String,
    val etiqueta: String,
    val icono: androidx.compose.ui.graphics.vector.ImageVector
)

private val destinosColaborador = listOf(
    Destino(Routes.PANEL, "Panel", Icons.Default.Dashboard),
    Destino(Routes.reporte(), "Reportar", Icons.Default.ReportProblem),
    Destino(Routes.ALERTAS, "Alertas", Icons.Default.Notifications),
    Destino(Routes.HISTORIAL, "Historial", Icons.Default.History),
    Destino(Routes.EXTERNAL_API, "API externa", Icons.Default.Cloud)
)

private val destinosAdministrador = listOf(
    Destino(Routes.PANEL, "Panel", Icons.Default.Dashboard),
    Destino(Routes.INCIDENCIAS, "Incidencias", Icons.Default.ReportProblem),
    Destino(Routes.ALERTAS, "Alertas", Icons.Default.Notifications),
    Destino(Routes.HISTORIAL, "Historial", Icons.Default.History),
    Destino(Routes.CUENTAS, "Cuentas", Icons.Default.AccountCircle),
    Destino(Routes.EXTERNAL_API, "API externa", Icons.Default.Cloud)
)

private fun tituloRuta(route: String?): String = when (route) {
    Routes.PANEL -> "Vestuario"
    Routes.DETALLE -> "Detalle del probador"
    Routes.REPORTE -> "Reportar incidencia"
    Routes.ALERTAS -> "Alertas"
    Routes.INCIDENCIAS -> "Incidencias"
    Routes.HISTORIAL -> "Historial"
    Routes.CUENTAS -> "Cuentas"
    Routes.CUENTA -> "Cuenta"
    Routes.EXTERNAL_API -> "API externa"
    else -> ""
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    loginViewModel: LoginViewModel,
    probadorViewModel: ProbadorViewModel,
    incidenciaViewModel: IncidenciaViewModel,
    usuarioViewModel: UsuarioViewModel
) {
    val navController = rememberNavController()

    val login by loginViewModel.uiState.collectAsStateWithLifecycle()
    val probadores by probadorViewModel.probadores.collectAsStateWithLifecycle()
    val usos by probadorViewModel.usos.collectAsStateWithLifecycle()
    val colas by probadorViewModel.colas.collectAsStateWithLifecycle()
    val ahora by probadorViewModel.ahora.collectAsStateWithLifecycle()
    val incidencias by incidenciaViewModel.incidencias.collectAsStateWithLifecycle()
    val usuarios by usuarioViewModel.usuarios.collectAsStateWithLifecycle()

    val entrada by navController.currentBackStackEntryAsState()
    val route = entrada?.destination?.route
    val usuario = login.usuario
    val esLogin = route == null || route == Routes.LOGIN
    val esAdministrador = usuario?.esAdministrador() == true
    val destinos = if (esAdministrador) {
        destinosAdministrador
    } else {
        destinosColaborador
    }

    val rutasSuperiores = destinos
        .map { it.route.substringBefore("?") }
        .toSet()

    val rutaBase = route?.substringBefore("?")
    val esSuperior = rutaBase in rutasSuperiores
    val snackbar = remember { androidx.compose.material3.SnackbarHostState() }

    LaunchedEffect(Unit) {
        probadorViewModel.mensajes.collect {
            snackbar.showSnackbar(it)
        }
    }

    LaunchedEffect(Unit) {
        incidenciaViewModel.mensajes.collect {
            snackbar.showSnackbar(it)
        }
    }

    LaunchedEffect(Unit) {
        usuarioViewModel.mensajes.collect {
            snackbar.showSnackbar(it)
        }
    }

    fun navegarSuperior(destino: String) {
        navController.navigate(destino) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = false
            }
            launchSingleTop = true
        }
    }

    Scaffold(
        topBar = {
            if (!esLogin) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(tituloRuta(route))

                            if (esAdministrador && esSuperior) {
                                androidx.compose.material3.Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Text(
                                        text = "ADMIN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.padding(
                                            horizontal = 8.dp,
                                            vertical = 2.dp
                                        )
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        if (!esSuperior) {
                            IconButton(
                                onClick = { navController.popBackStack() }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver"
                                )
                            }
                        }
                    },
                    actions = {
                        if (esSuperior) {
                            IconButton(
                                onClick = {
                                    loginViewModel.cerrarSesion()
                                    navController.navigate(Routes.LOGIN) {
                                        popUpTo(navController.graph.id) {
                                            inclusive = true
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Cerrar sesión"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        },
        bottomBar = {
            if (!esLogin && esSuperior) {
                NavigationBar {
                    destinos.forEach { destino ->
                        val base = destino.route.substringBefore("?")

                        NavigationBarItem(
                            selected = rutaBase == base,
                            onClick = {
                                navegarSuperior(destino.route)
                            },
                            icon = {
                                Icon(
                                    imageVector = destino.icono,
                                    contentDescription = null
                                )
                            },
                            label = {
                                Text(destino.etiqueta)
                            }
                        )
                    }
                }
            }
        },
        snackbarHost = {
            HostSnackbarApp(snackbar)
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier
                .padding(padding)
                .imePadding(),
            enterTransition = { navEnterTransition },
            exitTransition = { navExitTransition },
            popEnterTransition = { navPopEnterTransition },
            popExitTransition = { navPopExitTransition }
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    login,
                    loginViewModel::cambiarEmail,
                    loginViewModel::cambiarContrasena,
                    loginViewModel::seleccionarSucursal,
                    loginViewModel::usarCuenta
                ) {
                    loginViewModel.iniciarSesion()
                }

                LaunchedEffect(login.usuario?.id) {
                    if (login.usuario != null) {
                        navController.navigate(Routes.PANEL) {
                            popUpTo(Routes.LOGIN) {
                                inclusive = true
                            }
                        }
                    }
                }
            }

            composable(Routes.PANEL) {
                val disponibles = usuario?.listaSucursales().orEmpty()
                val sucursal = login.sucursalSeleccionada

                PanelProbadoresScreen(
                    probadores = probadores,
                    sucursal = sucursal,
                    sucursalesDisponibles = disponibles,
                    esAdministrador = esAdministrador,
                    cola = if (sucursal == "Todas") {
                        colas.values.sum()
                    } else {
                        colas[sucursal] ?: 0
                    },
                    ahora = ahora,
                    seleccionarSucursal = loginViewModel::seleccionarSucursal,
                    cambiarCola = {
                        probadorViewModel.cambiarCola(sucursal, it)
                    },
                    abrirProbador = {
                        navController.navigate(Routes.detalle(it))
                    },
                    incidencias = incidencias
                )
            }

            composable(
                Routes.DETALLE,
                arguments = listOf(
                    navArgument("probadorId") {
                        type = NavType.IntType
                    }
                )
            ) { entryDetalle ->
                val id = entryDetalle.arguments?.getInt("probadorId") ?: 0
                val probador = probadores.firstOrNull { it.id == id }

                DetalleProbadorScreen(
                    probador = probador,
                    usos = usos.filter { it.probadorId == id },
                    incidencias = incidencias.filter { it.probadorId == id },
                    ahora = ahora,
                    cola = probador?.let { colas[it.sucursal] } ?: 0,
                    esAdministrador = esAdministrador,
                    registrarIngreso = { prendas, rut ->
                        probador?.let {
                            probadorViewModel.registrarIngreso(
                                it.id,
                                prendas,
                                rut,
                                it.sucursal
                            )
                        }
                    },
                    registrarSalida = { prendas ->
                        probadorViewModel.registrarSalida(
                            id,
                            prendas,
                            usuario?.nombre.orEmpty()
                        )
                    },
                    clausurar = {
                        probadorViewModel.clausurar(id, it)
                    },
                    habilitar = {
                        probadorViewModel.habilitar(id)
                    },
                    reportar = {
                        navController.navigate(Routes.reporte(id))
                    },
                    resolverIncidencia = {
                        incidenciaViewModel.resolver(
                            it,
                            usuario?.nombre.orEmpty()
                        )
                    }
                )
            }

            composable(
                Routes.REPORTE,
                arguments = listOf(
                    navArgument("probadorId") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { reporteEntry ->
                ReporteIncidenciaScreen(
                    probadores = probadores,
                    sucursal = login.sucursalSeleccionada,
                    probadorInicial = reporteEntry.arguments?.getInt("probadorId") ?: 0,
                    guardar = { probadorId, tipo, descripcion, faltantes, foto, alExito ->
                        incidenciaViewModel.guardar(
                            probadorId,
                            tipo,
                            descripcion,
                            faltantes,
                            foto,
                            usuario?.nombre.orEmpty()
                        ) {
                            alExito()

                            if (
                                (reporteEntry.arguments?.getInt("probadorId") ?: 0) > 0
                            ) {
                                navController.popBackStack()
                            }
                        }
                    },
                    incidencias = incidencias,
                    mostrarPestañas = !esAdministrador &&
                            (reporteEntry.arguments?.getInt("probadorId") ?: 0) == 0,
                    resolverIncidencia = {
                        incidenciaViewModel.resolver(
                            it,
                            usuario?.nombre.orEmpty()
                        )
                    },
                    editarIncidencia = { id, texto ->
                        incidenciaViewModel.editar(id, texto)
                    },
                    eliminarIncidencia = {
                        incidenciaViewModel.eliminar(it)
                    },
                    abrirProbador = {
                        navController.navigate(Routes.detalle(it))
                    }
                )
            }

            composable(Routes.ALERTAS) {
                AlertasScreen(
                    probadores = probadores,
                    sucursal = login.sucursalSeleccionada,
                    ahora = ahora,
                    abrirProbador = {
                        navController.navigate(Routes.detalle(it))
                    },
                    restablecerDemo = {
                        probadorViewModel.restablecerDemo()
                    },
                    esAdministrador = esAdministrador,
                    incidenciasPendientes = incidencias.count { !it.resuelta },
                    irAIncidencias = {
                        navegarSuperior(
                            if (esAdministrador) {
                                Routes.INCIDENCIAS
                            } else {
                                Routes.reporte()
                            }
                        )
                    }
                )
            }

            composable(Routes.INCIDENCIAS) {
                IncidenciasScreen(
                    incidencias = incidencias,
                    probadores = probadores,
                    sucursal = login.sucursalSeleccionada,
                    resolver = {
                        incidenciaViewModel.resolver(
                            it,
                            usuario?.nombre.orEmpty()
                        )
                    },
                    abrirProbador = {
                        navController.navigate(Routes.detalle(it))
                    },
                    editar = { id, texto ->
                        incidenciaViewModel.editar(id, texto)
                    },
                    eliminar = {
                        incidenciaViewModel.eliminar(it)
                    }
                )
            }

            composable(Routes.HISTORIAL) {
                HistorialScreen(
                    usos = usos,
                    probadores = probadores,
                    sucursal = login.sucursalSeleccionada,
                    ahora = ahora,
                    esAdministrador = esAdministrador,
                    incidencias = incidencias,
                    limpiarHistorial = {
                            ids -> probadorViewModel.limpiarHistorial(ids)
                    },
                    abrirProbador = {
                        navController.navigate(Routes.detalle(it))
                    }
                )
            }

            composable(Routes.CUENTAS) {
                CuentasScreen(
                    usuarios = usuarios,
                    nuevaCuenta = {
                        navController.navigate(Routes.cuenta())
                    },
                    editarCuenta = {
                        navController.navigate(Routes.cuenta(it))
                    },
                    cambiarEstado = usuarioViewModel::cambiarEstado,
                    eliminarCuenta = usuarioViewModel::eliminar
                )
            }

            composable(
                Routes.CUENTA,
                arguments = listOf(
                    navArgument("usuarioId") {
                        type = NavType.IntType
                    }
                )
            ) { cuentaEntry ->
                val id = cuentaEntry.arguments?.getInt("usuarioId") ?: 0

                CuentaFormScreen(
                    usuario = usuarios.firstOrNull { it.id == id },
                    esNueva = id == 0
                ) { nombre, email, clave, sucursales, activo ->
                    usuarioViewModel.guardar(
                        id,
                        nombre,
                        email,
                        clave,
                        sucursales,
                        activo
                    ) {
                        navController.popBackStack()
                    }
                }
            }

            composable(Routes.EXTERNAL_API) {
                ExternalApiScreen()
            }
        }
    }
}