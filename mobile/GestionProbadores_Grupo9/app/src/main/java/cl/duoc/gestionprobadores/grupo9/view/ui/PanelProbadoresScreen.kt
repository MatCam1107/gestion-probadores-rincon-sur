package cl.duoc.gestionprobadores.grupo9.view.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.gestionprobadores.grupo9.repository.models.EstadoProbador
import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.view.theme.AzulMarinoOscuro
import cl.duoc.gestionprobadores.grupo9.view.theme.Blanco
import cl.duoc.gestionprobadores.grupo9.view.theme.DivisorAdmin
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoClausurado
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoExcedido
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoLibre
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoOcupado
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoRevisar
import cl.duoc.gestionprobadores.grupo9.view.theme.NaranjoAcento
import cl.duoc.gestionprobadores.grupo9.view.theme.SuperficieAdminCard
import cl.duoc.gestionprobadores.grupo9.view.theme.TextoSobreNaranjo
import cl.duoc.gestionprobadores.grupo9.view.utils.formatearDuracion

@Composable
fun PanelProbadoresScreen(
    probadores: List<Probador>,
    sucursal: String,
    sucursalesDisponibles: List<String>,
    esAdministrador: Boolean,
    cola: Int,
    ahora: Long,
    seleccionarSucursal: (String) -> Unit,
    cambiarCola: (Int) -> Unit,
    abrirProbador: (Int) -> Unit,
    incidencias: List<Incidencia> = emptyList()
) {
    val visiblesSucursal = probadores.filter { sucursal == "Todas" || it.sucursal == sucursal }
    val conteos = EstadoProbador.entries.associateWith { estado -> visiblesSucursal.count { it.estado == estado } }

    if (esAdministrador && sucursal == "Todas") {
        PanelAdminTodasSucursales(probadores, sucursal, sucursalesDisponibles, seleccionarSucursal, incidencias, ahora)
        return
    }
    if (esAdministrador) {
        PanelAdminDashboard(visiblesSucursal, conteos, sucursal, sucursalesDisponibles, cola, ahora, seleccionarSucursal, abrirProbador, incidencias)
        return
    }
    PanelColaborador(visiblesSucursal, conteos, sucursal, sucursalesDisponibles, cola, ahora, seleccionarSucursal, cambiarCola, abrirProbador)
}

@Composable
private fun PanelAdminTodasSucursales(
    probadores: List<Probador>,
    sucursal: String,
    sucursalesDisponibles: List<String>,
    seleccionarSucursal: (String) -> Unit,
    incidencias: List<Incidencia>,
    ahora: Long
) {
    val ocupadosConTiempo = probadores.filter { it.horaInicio != null }
    val promedioMs = if (ocupadosConTiempo.isNotEmpty()) {
        ocupadosConTiempo.map { ahora - (it.horaInicio ?: ahora) }.average().toLong()
    } else 0L
    val pendientesTotal = incidencias.count { !it.resuelta }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SelectorSucursal(
                seleccionada = sucursal,
                opciones = listOf("Todas") + SUCURSALES,
                alSeleccionar = seleccionarSucursal,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperficieAdminCard),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Tiempo promedio", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                        Text(
                            if (promedioMs > 0L) formatearDuracion(promedioMs) else "—",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Blanco
                        )
                    }
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperficieAdminCard),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Incidencias pend.", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                        Text(
                            "$pendientesTotal activas",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EstadoRevisar
                        )
                    }
                }
            }
        }
        item { Text("${probadores.size} probadores · límite de 15 min", style = MaterialTheme.typography.bodyMedium) }
        item { Text("Sucursales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
        items(SUCURSALES) { nombreSucursal ->
            val salas = probadores.filter { it.sucursal == nombreSucursal }
            val libres = salas.count { it.estado == EstadoProbador.LIBRE }
            val ocupados = salas.count { it.estado == EstadoProbador.OCUPADO }
            val problemas = salas.count { it.estado == EstadoProbador.EXCEDIDO || it.estado == EstadoProbador.REVISAR }
            Card(
                onClick = { seleccionarSucursal(nombreSucursal) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SuperficieAdminCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(nombreSucursal, fontWeight = FontWeight.Bold, color = Blanco)
                    Text(
                        "${salas.size} probadores · $libres libres · $ocupados ocupados · $problemas por revisar",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }
        }
    }
}

/** Panel del colaborador: chips compactos de 5 estados, botón circular pulsante y grid cuadrado con "Probador X". */
@Composable
private fun PanelColaborador(
    visiblesSucursal: List<Probador>,
    conteos: Map<EstadoProbador, Int>,
    sucursal: String,
    sucursalesDisponibles: List<String>,
    cola: Int,
    ahora: Long,
    seleccionarSucursal: (String) -> Unit,
    cambiarCola: (Int) -> Unit,
    abrirProbador: (Int) -> Unit
) {
    var filtro by remember { mutableStateOf<EstadoProbador?>(null) }
    val libres = visiblesSucursal.filter { it.estado == EstadoProbador.LIBRE }
    var probadorElegido by remember(libres.map { it.id }) { mutableStateOf(libres.firstOrNull()?.id) }
    val visibles = visiblesSucursal.filter { filtro == null || it.estado == filtro }

    val transicionPulso = rememberInfiniteTransition(label = "pulsoCompartido")
    val pulsoAlpha by transicionPulso.animateFloat(
        initialValue = 1f,
        targetValue = 0.58f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsoAlpha"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SelectorSucursal(
                seleccionada = sucursal,
                opciones = sucursalesDisponibles,
                alSeleccionar = seleccionarSucursal,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        item {
            Text("${visiblesSucursal.size} probadores · límite de 15 min", style = MaterialTheme.typography.bodyMedium)
            ResumenCompacto(conteos, Modifier.padding(top = 6.dp))
        }
        if (sucursal != "Todas") {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Blanco),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Clientes en espera", fontWeight = FontWeight.Bold, color = AzulMarinoOscuro)
                            Text(
                                if (cola == 0) "Sin espera por ahora"
                                else "Espera estimada: ${cola * 10 / visiblesSucursal.size.coerceAtLeast(1)} min",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        IconButton(onClick = { cambiarCola(-1) }) { Icon(Icons.Default.Remove, "Restar") }
                        Text(cola.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = AzulMarinoOscuro)
                        IconButton(onClick = { cambiarCola(1) }) { Icon(Icons.Default.Add, "Sumar") }
                    }
                }
            }
            if (cola > 0 && libres.isNotEmpty()) {
                item {
                    BotonPanico(
                        libres = libres,
                        elegido = probadorElegido ?: libres.first().id,
                        cola = cola,
                        onElegir = { probadorElegido = it },
                        onAsignar = { abrirProbador(probadorElegido ?: libres.first().id) }
                    )
                }
            }
        }
        item {
            Text("Probadores", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = filtro == null, onClick = { filtro = null }, label = { Text("Todos") })
                listOf(
                    EstadoProbador.LIBRE,
                    EstadoProbador.OCUPADO,
                    EstadoProbador.EXCEDIDO,
                    EstadoProbador.REVISAR,
                    EstadoProbador.CLAUSURADO
                ).forEach { estado ->
                    FilterChip(
                        selected = filtro == estado,
                        onClick = { filtro = estado },
                        label = { Text(textoEstado(estado)) }
                    )
                }
            }
        }
        items(visibles.chunked(3)) { fila ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                fila.forEach { probador ->
                    TarjetaProbadorCuadrada(
                        probador = probador,
                        ahora = ahora,
                        pulsoAlpha = pulsoAlpha,
                        modifier = Modifier.weight(1f),
                        onClick = { abrirProbador(probador.id) }
                    )
                }
                repeat(3 - fila.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * Chips compactos de resumen de los 5 estados (con ícono + color + cantidad).
 */
@Composable
private fun ResumenCompacto(conteos: Map<EstadoProbador, Int>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EstadoProbador.entries.forEach { estado ->
            ResumenChip(estado = estado, cantidad = conteos[estado] ?: 0)
        }
    }
}

@Composable
private fun TarjetaProbadorCuadrada(
    probador: Probador,
    ahora: Long,
    pulsoAlpha: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colorVivo = colorVivoEstado(probador.estado)
    val alphaBorde = if (probador.estado == EstadoProbador.EXCEDIDO) pulsoAlpha else 1f
    val colorFondo by animateColorAsState(
        targetValue = if (probador.estado == EstadoProbador.EXCEDIDO) {
            colorEstado(probador.estado).copy(alpha = pulsoAlpha)
        } else {
            colorEstado(probador.estado)
        },
        label = "fondoTarjetaProbador"
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .aspectRatio(1f)
            .border(2.dp, colorVivo.copy(alpha = alphaBorde), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorFondo,
            contentColor = AzulMarinoOscuro
        )
    ) {
        Column(
            Modifier.fillMaxSize().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Probador ${probador.numero}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = AzulMarinoOscuro
                )
                Icon(
                    imageVector = iconoEstado(probador.estado),
                    contentDescription = textoEstado(probador.estado),
                    tint = colorVivo.copy(alpha = alphaBorde),
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                probador.horaInicio?.let {
                    Text(
                        formatearDuracion(ahora - it),
                        fontWeight = FontWeight.ExtraBold,
                        color = AzulMarinoOscuro
                    )
                }
                if (probador.cantidadPrendas > 0) {
                    Text(
                        "${probador.cantidadPrendas} prendas",
                        style = MaterialTheme.typography.labelSmall,
                        color = AzulMarinoOscuro
                    )
                }
            }
            Text(
                textoEstado(probador.estado),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colorVivo,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Botón circular animado ("pánico") para asignar el siguiente cliente,
 * con anillo exterior pulsante y selector de probador si hay más de uno libre.
 */
@Composable
private fun BotonPanico(
    libres: List<Probador>,
    elegido: Int,
    cola: Int,
    onElegir: (Int) -> Unit,
    onAsignar: () -> Unit
) {
    val transicion = rememberInfiniteTransition(label = "panico")
    val escalaAnillo = transicion.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(animation = tween(1400), repeatMode = RepeatMode.Restart),
        label = "escala"
    )
    val probadorActivo = libres.firstOrNull { it.id == elegido } ?: libres.first()
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
            Box(
                Modifier
                    .size(140.dp)
                    .scale(escalaAnillo.value)
                    .background(NaranjoAcento.copy(alpha = 0.20f), CircleShape)
            )
            Box(
                Modifier
                    .size(96.dp)
                    .background(NaranjoAcento, CircleShape)
                    .border(2.dp, AzulMarinoOscuro.copy(alpha = 0.20f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onAsignar, modifier = Modifier.size(96.dp)) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Asignar al siguiente cliente",
                        tint = TextoSobreNaranjo,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }
        if (libres.size > 1) {
            Text("Elegir probador a asignar", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp))
            Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                libres.forEach { probador ->
                    FilterChip(
                        selected = probador.id == probadorActivo.id,
                        onClick = { onElegir(probador.id) },
                        label = { Text("Probador ${probador.numero}") }
                    )
                }
            }
        } else {
            Text("Probador ${probadorActivo.numero}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        }
        Text(
            "Toca el botón para asignarlo al siguiente cliente. $cola en espera.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/** Dashboard técnico del administrador para una sucursal puntual: KPIs pequeños + estados + lista compacta con divisores. */
@Composable
private fun PanelAdminDashboard(
    visiblesSucursal: List<Probador>,
    conteos: Map<EstadoProbador, Int>,
    sucursal: String,
    sucursalesDisponibles: List<String>,
    cola: Int,
    ahora: Long,
    seleccionarSucursal: (String) -> Unit,
    abrirProbador: (Int) -> Unit,
    incidencias: List<Incidencia> = emptyList()
) {
    val idsSucursal = visiblesSucursal.map { it.id }.toSet()
    val pendientesSucursal = incidencias.count { it.probadorId in idsSucursal && !it.resuelta }
    val ocupadosConTiempo = visiblesSucursal.filter { it.horaInicio != null }
    val promedioMs = if (ocupadosConTiempo.isNotEmpty()) {
        ocupadosConTiempo.map { ahora - (it.horaInicio ?: ahora) }.average().toLong()
    } else 0L

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SelectorSucursal(
                seleccionada = sucursal,
                opciones = listOf("Todas") + sucursalesDisponibles.filterNot { it == "Todas" }.ifEmpty { SUCURSALES },
                alSeleccionar = seleccionarSucursal,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperficieAdminCard),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Tiempo promedio", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                        Text(
                            if (promedioMs > 0L) formatearDuracion(promedioMs) else "—",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Blanco
                        )
                    }
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SuperficieAdminCard),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Incidencias pend.", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                        Text(
                            "$pendientesSucursal activas",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EstadoRevisar
                        )
                    }
                }
            }
        }
        item {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SuperficieAdminCard)
            ) {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    PuntoKpi("Libres", conteos[EstadoProbador.LIBRE] ?: 0, EstadoLibre)
                    PuntoKpi("Ocup.", conteos[EstadoProbador.OCUPADO] ?: 0, EstadoOcupado)
                    PuntoKpi("Exced.", conteos[EstadoProbador.EXCEDIDO] ?: 0, EstadoExcedido)
                    PuntoKpi("Revisar", conteos[EstadoProbador.REVISAR] ?: 0, EstadoRevisar)
                    PuntoKpi("Claus.", conteos[EstadoProbador.CLAUSURADO] ?: 0, EstadoClausurado)
                }
            }
        }
        item {
            Text(
                "$sucursal · ${visiblesSucursal.size} probadores · $cola en espera",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SuperficieAdminCard)
            ) {
                Column {
                    visiblesSucursal.forEachIndexed { indice, probador ->
                        val incidenciaPendiente = incidencias.any { it.probadorId == probador.id && !it.resuelta }
                        val colorEstadoFila = if (incidenciaPendiente) EstadoRevisar else colorVivoEstado(probador.estado)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { abrirProbador(probador.id) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .background(colorEstadoFila, CircleShape)
                            )
                            Text(
                                "Probador ${probador.numero}",
                                modifier = Modifier.weight(1f).padding(start = 10.dp),
                                fontWeight = FontWeight.SemiBold,
                                color = Blanco
                            )
                            val detalle: String = when {
                                incidenciaPendiente -> "Incidencia"
                                probador.horaInicio != null -> formatearDuracion(ahora - probador.horaInicio)
                                probador.motivoClausura != null -> probador.motivoClausura
                                else -> textoEstado(probador.estado)
                            }
                            Icon(
                                imageVector = if (incidenciaPendiente) iconoEstado(EstadoProbador.REVISAR) else iconoEstado(probador.estado),
                                contentDescription = null,
                                tint = colorEstadoFila,
                                modifier = Modifier.size(16.dp).padding(end = 4.dp)
                            )
                            Text(
                                detalle,
                                color = colorEstadoFila,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                        if (indice < visiblesSucursal.lastIndex) {
                            HorizontalDivider(color = DivisorAdmin)
                        }
                    }
                }
            }
        }
        item {
            Text(
                "Toca un probador para ver su detalle o su incidencia.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun PuntoKpi(etiqueta: String, cantidad: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(cantidad.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
    }
}
