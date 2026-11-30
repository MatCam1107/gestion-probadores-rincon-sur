package cl.duoc.gestionprobadores.grupo9.view.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.gestionprobadores.grupo9.repository.models.EstadoProbador
import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import cl.duoc.gestionprobadores.grupo9.view.theme.AzulMarino
import cl.duoc.gestionprobadores.grupo9.view.theme.AzulMarinoOscuro
import cl.duoc.gestionprobadores.grupo9.view.theme.Blanco
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoClausurado
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoExcedido
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoLibre
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoOcupado
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoRevisar
import cl.duoc.gestionprobadores.grupo9.view.theme.FondoClausurado
import cl.duoc.gestionprobadores.grupo9.view.theme.FondoExcedido
import cl.duoc.gestionprobadores.grupo9.view.theme.FondoLibre
import cl.duoc.gestionprobadores.grupo9.view.theme.FondoOcupado
import cl.duoc.gestionprobadores.grupo9.view.theme.FondoRevisar
import cl.duoc.gestionprobadores.grupo9.view.theme.NaranjoAcento
import cl.duoc.gestionprobadores.grupo9.view.theme.TextoSobreNaranjo
import cl.duoc.gestionprobadores.grupo9.viewmodels.Validaciones

val SUCURSALES = listOf("Plaza Norte", "Mall Vespucio", "Mall Tobalaba", "Costanera Center")

/** Pérdida (faltan prendas) vs hallazgo (prenda de la tienda u objeto del cliente). */
fun colorTipoIncidencia(tipo: String): Color =
    if (tipo == Incidencia.PRENDAS_FALTANTES) EstadoExcedido else AzulMarino

fun etiquetaTipoIncidencia(tipo: String): String = when (tipo) {
    Incidencia.PRENDA_TIENDA -> "Hallazgo · Objeto de la tienda"
    Incidencia.OBJETO_CLIENTE -> "Hallazgo · Objeto del cliente"
    else -> "Pérdida · Faltan prendas"
}

fun textoEstado(estado: EstadoProbador): String = when (estado) {
    EstadoProbador.LIBRE -> "Libre"
    EstadoProbador.OCUPADO -> "Ocupado"
    EstadoProbador.EXCEDIDO -> "Excedido"
    EstadoProbador.REVISAR -> "Revisar"
    EstadoProbador.CLAUSURADO -> "Clausurado"
}

/** Color de fondo suave para tarjetas de estado (sin usar naranjo). */
fun colorEstado(estado: EstadoProbador): Color = when (estado) {
    EstadoProbador.LIBRE -> FondoLibre
    EstadoProbador.OCUPADO -> FondoOcupado
    EstadoProbador.EXCEDIDO -> FondoExcedido
    EstadoProbador.REVISAR -> FondoRevisar
    EstadoProbador.CLAUSURADO -> FondoClausurado
}

/** Color vivo de estado para bordes, iconos y chips (sin usar naranjo). */
fun colorVivoEstado(estado: EstadoProbador): Color = when (estado) {
    EstadoProbador.LIBRE -> EstadoLibre
    EstadoProbador.OCUPADO -> EstadoOcupado
    EstadoProbador.EXCEDIDO -> EstadoExcedido
    EstadoProbador.REVISAR -> EstadoRevisar
    EstadoProbador.CLAUSURADO -> EstadoClausurado
}

/** Ícono distintivo por cada estado de probador (regla Color + Ícono + Texto). */
fun iconoEstado(estado: EstadoProbador): ImageVector = when (estado) {
    EstadoProbador.LIBRE -> Icons.Default.CheckCircle
    EstadoProbador.OCUPADO -> Icons.Default.Person
    EstadoProbador.EXCEDIDO -> Icons.Default.Warning
    EstadoProbador.REVISAR -> Icons.Default.Search
    EstadoProbador.CLAUSURADO -> Icons.Default.Block
}

@Composable
fun ResumenChip(
    estado: EstadoProbador,
    cantidad: Int,
    modifier: Modifier = Modifier
) {
    val color = colorVivoEstado(estado)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.14f),
        modifier = modifier.border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = iconoEstado(estado),
                contentDescription = textoEstado(estado),
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "${textoEstado(estado)}: $cantidad",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun HostSnackbarApp(hostState: SnackbarHostState) {
    SnackbarHost(hostState = hostState) { data ->
        Snackbar(
            snackbarData = data,
            shape = RoundedCornerShape(16.dp),
            containerColor = AzulMarinoOscuro,
            contentColor = Blanco,
            actionColor = NaranjoAcento
        )
    }
}

@Composable
fun SelectorSucursal(
    seleccionada: String,
    opciones: List<String>,
    alSeleccionar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var abierto by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box(modifier) {
        OutlinedButton(
            onClick = { abierto = true },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (seleccionada == "Todas") "Todas las sucursales" else seleccionada)
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { sucursal ->
                DropdownMenuItem(
                    text = { Text(if (sucursal == "Todas") "Todas las sucursales" else sucursal) },
                    onClick = {
                        abierto = false
                        alSeleccionar(sucursal)
                    }
                )
            }
        }
    }
}

@Composable
fun TarjetaResumen(titulo: String, cantidad: Int, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color,
            contentColor = AzulMarinoOscuro
        )
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(cantidad.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(titulo, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun DialogoContador(
    titulo: String,
    valorInicial: Int,
    minimo: Int,
    maximo: Int,
    confirmar: String,
    alCerrar: () -> Unit,
    alConfirmar: (Int) -> Unit
) {
    var valor by remember { mutableStateOf(valorInicial.coerceIn(minimo, maximo)) }
    AlertDialog(
        onDismissRequest = alCerrar,
        shape = RoundedCornerShape(16.dp),
        title = { Text(titulo) },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { valor = (valor - 1).coerceAtLeast(minimo) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Restar")
                }
                Text(valor.toString(), style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(horizontal = 18.dp))
                IconButton(onClick = { valor = (valor + 1).coerceAtMost(maximo) }) {
                    Icon(Icons.Default.Add, contentDescription = "Sumar")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { alConfirmar(valor) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NaranjoAcento, contentColor = TextoSobreNaranjo)
            ) { Text(confirmar, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            OutlinedButton(onClick = alCerrar, shape = RoundedCornerShape(16.dp)) { Text("Cancelar") }
        }
    )
}

@Composable
fun DialogoIngreso(
    titulo: String,
    valorInicial: Int,
    minimo: Int,
    maximo: Int,
    confirmar: String,
    alCerrar: () -> Unit,
    alConfirmar: (Int, String) -> Unit
) {
    var valor by remember { mutableStateOf(valorInicial.coerceIn(minimo, maximo)) }
    var rut by rememberSaveable { mutableStateOf("") }
    var errorRut by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = alCerrar,
        shape = RoundedCornerShape(16.dp),
        title = { Text(titulo) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { valor = (valor - 1).coerceAtLeast(minimo) }) {
                        Icon(Icons.Default.Remove, contentDescription = "Restar")
                    }
                    Text(valor.toString(), style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(horizontal = 18.dp))
                    IconButton(onClick = { valor = (valor + 1).coerceAtMost(maximo) }) {
                        Icon(Icons.Default.Add, contentDescription = "Sumar")
                    }
                }
                OutlinedTextField(
                    value = rut,
                    onValueChange = { rut = it; errorRut = null },
                    label = { Text("RUT del cliente") },
                    placeholder = { Text("12345678-9") },
                    isError = errorRut != null,
                    supportingText = { if (errorRut != null) Text(errorRut!!) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val error = Validaciones.errorRut(rut)
                    if (error != null) {
                        errorRut = error
                    } else {
                        alConfirmar(valor, Validaciones.normalizarRut(rut))
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NaranjoAcento, contentColor = TextoSobreNaranjo)
            ) { Text(confirmar, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            OutlinedButton(onClick = alCerrar, shape = RoundedCornerShape(16.dp)) { Text("Cancelar") }
        }
    )
}


/**
 * Logo Rincón Sur inspirado en el diseño de viñeta rectangular naranjo con punta lateral derecha
 * ("rincón sur" en azul + "Vestuario" en rojo/naranjo) acompañado del eslogan en degradado
 * ("JUNTOS, MÁS PARA TI"), 100% nativo en Jetpack Compose.
 */
@Composable
fun LogoRinconSurHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(Blanco, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Viñeta rectangular con borde naranjo y triángulo lateral derecho
        androidx.compose.foundation.layout.Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                . drawWithContent {
                    val strokeW = 3.5.dp.toPx()
                    val cornerR = 10.dp.toPx()
                    val tipW = 7.dp.toPx()
                    val tipH = 11.dp.toPx()
                    val boxW = size.width - tipW
                    val boxH = size.height

                    val path = androidx.compose.ui.graphics.Path().apply {
                        addRoundRect(
                            androidx.compose.ui.geometry.RoundRect(
                                left = strokeW / 2f,
                                top = strokeW / 2f,
                                right = boxW - strokeW / 2f,
                                bottom = boxH - strokeW / 2f,
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerR, cornerR)
                            )
                        )
                    }
                    drawPath(
                        path = path,
                        color = NaranjoAcento,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeW)
                    )
                    // Punta triangular lateral derecha (estilo viñeta)
                    val tipPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(boxW - strokeW * 0.4f, boxH * 0.50f - tipH / 2f)
                        lineTo(size.width, boxH * 0.56f)
                        lineTo(boxW - strokeW * 0.4f, boxH * 0.50f + tipH / 2f)
                        close()
                    }
                    drawPath(path = tipPath, color = NaranjoAcento)
                    drawContent()
                }
                .padding(start = 12.dp, end = 18.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = "rincón sur",
                    color = androidx.compose.ui.graphics.Color(0xFF0061A8),
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Vestuario",
                    color = androidx.compose.ui.graphics.Color(0xFFEC1B24),
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        // Eslogan derecho con degradado azul -> violeta -> magenta -> naranjo
        val gradienteTexto = androidx.compose.ui.graphics.Brush.horizontalGradient(
            colors = listOf(
                androidx.compose.ui.graphics.Color(0xFF2B4C9B),
                androidx.compose.ui.graphics.Color(0xFF9C1F6E),
                androidx.compose.ui.graphics.Color(0xFFE33642),
                NaranjoAcento
            )
        )
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = "JUNTOS,",
                style = MaterialTheme.typography.titleMedium.copy(
                    brush = gradienteTexto,
                    fontWeight = FontWeight.Black
                )
            )
            Text(
                text = "MÁS PARA TI",
                style = MaterialTheme.typography.titleMedium.copy(
                    brush = gradienteTexto,
                    fontWeight = FontWeight.Black
                )
            )
        }
    }
}
