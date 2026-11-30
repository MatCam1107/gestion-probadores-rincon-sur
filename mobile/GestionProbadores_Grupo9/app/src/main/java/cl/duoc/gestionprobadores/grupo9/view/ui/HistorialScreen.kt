package cl.duoc.gestionprobadores.grupo9.view.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.repository.models.UsoProbador
import cl.duoc.gestionprobadores.grupo9.view.theme.AzulMarino
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoRevisar
import cl.duoc.gestionprobadores.grupo9.view.theme.NaranjoAcento
import cl.duoc.gestionprobadores.grupo9.view.utils.formatearFecha
import java.util.Calendar

private sealed class ItemHistorial(val fecha: Long) {
    class DeUso(val uso: UsoProbador) : ItemHistorial(uso.horaSalida)
    class DeIncidencia(val incidencia: Incidencia) : ItemHistorial(incidencia.fecha)
}

private fun inicioDia(offsetDias: Int, ahora: Long): Long {
    val cal = Calendar.getInstance()
    cal.timeInMillis = ahora
    cal.add(Calendar.DAY_OF_YEAR, -offsetDias)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

@Composable
fun HistorialScreen(
    usos: List<UsoProbador>,
    probadores: List<Probador>,
    sucursal: String,
    ahora: Long,
    esAdministrador: Boolean,
    incidencias: List<Incidencia> = emptyList(),
    limpiarHistorial: (List<Int>) -> Unit = {},
    abrirProbador: (Int) -> Unit = {}
) {
    var filtro by remember { mutableStateOf("TODOS") }
    var dia by remember { mutableStateOf("HOY") }
    var confirmarLimpiar by remember { mutableStateOf(false) }

    val ids = probadores.filter { sucursal == "Todas" || it.sucursal == sucursal }.map { it.id }.toSet()

    val inicioHoy = inicioDia(0, ahora)
    val inicioAyer = inicioDia(1, ahora)
    val (desde, hasta) = if (dia == "HOY") inicioHoy to Long.MAX_VALUE else inicioAyer to inicioHoy

    val usosVisibles = usos.filter {
        it.probadorId in ids && it.horaSalida in desde until hasta &&
            (filtro == "TODOS" || (filtro == "NORMAL" && !it.excedioTiempo() && !it.tieneFaltante()) ||
                (filtro == "EXCEDIDO" && it.excedioTiempo()) || (filtro == "FALTANTE" && it.tieneFaltante()))
    }
    val incidenciasVisibles = incidencias.filter { it.probadorId in ids && it.fecha in desde until hasta }

    val combinados = (usosVisibles.map { ItemHistorial.DeUso(it) } + incidenciasVisibles.map { ItemHistorial.DeIncidencia(it) })
        .sortedByDescending { it.fecha }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = dia == "HOY", onClick = { dia = "HOY" }, label = { Text("Hoy") })
                FilterChip(selected = dia == "AYER", onClick = { dia = "AYER" }, label = { Text("Ayer") })
            }
        }
        item {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("TODOS" to "Todos", "NORMAL" to "Normal", "EXCEDIDO" to "Excedido", "FALTANTE" to "Con faltante").forEach { (valor, texto) ->
                    FilterChip(selected = filtro == valor, onClick = { filtro = valor }, label = { Text(texto) })
                }
            }
        }
        // Leyenda con 3 puntos de color explicando qué representa cada uno
        item {
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeyendaColor(AzulMarino, "Uso probador")
                    LeyendaColor(NaranjoAcento, "Inc. resuelta")
                    LeyendaColor(EstadoRevisar, "Inc. pendiente")
                }
            }
        }
        if (!esAdministrador && combinados.isNotEmpty()) {
            item {
                OutlinedButton(
                    onClick = { confirmarLimpiar = true },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null)
                    Text(" Limpiar mi historial", modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
        if (combinados.isEmpty()) item { Text("Todavía no hay registros con este filtro.") }
        items(combinados, key = { if (it is ItemHistorial.DeUso) "u${it.uso.id}" else "i${(it as ItemHistorial.DeIncidencia).incidencia.id}" }) { item ->
            when (item) {
                is ItemHistorial.DeUso -> {
                    val uso = item.uso
                    val probador = probadores.firstOrNull { it.id == uso.probadorId }
                    FilaHistorial(AzulMarino, onClick = { abrirProbador(uso.probadorId) }) {
                        Text("${probador?.sucursal.orEmpty()} · Probador ${probador?.numero ?: "—"}", fontWeight = FontWeight.Bold)
                        Text(formatearFecha(uso.horaSalida))
                        Text("${uso.duracionMinutos()} min · salieron ${uso.prendasSalida} de ${uso.prendasEntrada} prendas")
                        if (uso.rutCliente.isNotBlank()) Text("RUT cliente: ${uso.rutCliente}")
                        Text(when { uso.tieneFaltante() -> "Con faltante"; uso.excedioTiempo() -> "Excedido"; else -> "Normal" }, fontWeight = FontWeight.Bold)
                    }
                }
                is ItemHistorial.DeIncidencia -> {
                    val incidencia = item.incidencia
                    val probador = probadores.firstOrNull { it.id == incidencia.probadorId }
                    val colorTipo = if (incidencia.resuelta) NaranjoAcento else EstadoRevisar
                    FilaHistorial(colorTipo, onClick = { abrirProbador(incidencia.probadorId) }) {
                        Text(tituloTipoIncidencia(incidencia.tipo), fontWeight = FontWeight.Bold)
                        Text("${probador?.sucursal.orEmpty()} · Probador ${probador?.numero ?: "—"}")
                        Text(formatearFecha(incidencia.fecha))
                        Text(
                            if (incidencia.resuelta) "Incidencia resuelta" else "Incidencia pendiente",
                            fontWeight = FontWeight.Bold,
                            color = colorTipo
                        )
                    }
                }
            }
        }
    }

    if (confirmarLimpiar) {
        AlertDialog(
            onDismissRequest = { confirmarLimpiar = false },
            shape = RoundedCornerShape(16.dp),
            title = { Text("Limpiar historial") },
            text = { Text("Se eliminarán de forma permanente los registros de tus probadores. Esta acción no se puede deshacer.") },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        limpiarHistorial(ids.toList())
                        confirmarLimpiar = false
                    },
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { confirmarLimpiar = false },
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun LeyendaColor(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(9.dp).background(color, CircleShape))
        Text(texto, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun FilaHistorial(colorAcento: Color, onClick: () -> Unit = {}, contenido: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(colorAcento))
            Column(Modifier.padding(14.dp), content = contenido)
        }
    }
}
