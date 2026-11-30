package cl.duoc.gestionprobadores.grupo9.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoLibre
import cl.duoc.gestionprobadores.grupo9.view.theme.EstadoRevisar
import cl.duoc.gestionprobadores.grupo9.view.utils.formatearFecha

@Composable
fun IncidenciasScreen(
    incidencias: List<Incidencia>,
    probadores: List<Probador>,
    sucursal: String,
    resolver: (Int) -> Unit,
    abrirProbador: (Int) -> Unit,
    editar: (Int, String) -> Unit = { _, _ -> },
    eliminar: (Int) -> Unit = {}
) {
    var filtro by remember { mutableStateOf("PENDIENTES") }
    var incidenciaEditando by remember { mutableStateOf<Incidencia?>(null) }
    var textoEdicion by remember { mutableStateOf("") }
    var incidenciaAEliminar by remember { mutableStateOf<Incidencia?>(null) }
    val ids = probadores.filter { sucursal == "Todas" || it.sucursal == sucursal }.map { it.id }.toSet()
    val visibles = incidencias.filter { it.probadorId in ids }.filter {
        filtro == "TODAS" || (filtro == "PENDIENTES" && !it.resuelta) || (filtro == "RESUELTAS" && it.resuelta)
    }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("PENDIENTES" to "Pendientes", "RESUELTAS" to "Resueltas", "TODAS" to "Todas").forEach { (valor, texto) ->
                    FilterChip(selected = filtro == valor, onClick = { filtro = valor }, label = { Text(texto) })
                }
            }
        }
        item { Text("Mientras una incidencia esté pendiente, el probador permanece en Revisar.", style = MaterialTheme.typography.bodyMedium) }
        if (visibles.isEmpty()) item { Text("No hay incidencias en esta lista.") }
        items(visibles, key = { it.id }) { incidencia ->
            val probador = probadores.firstOrNull { it.id == incidencia.probadorId }
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(tituloTipoIncidencia(incidencia.tipo), fontWeight = FontWeight.Bold)
                            Text(
                                etiquetaTipoIncidencia(incidencia.tipo),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorTipoIncidencia(incidencia.tipo),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row {
                            IconButton(onClick = {
                                incidenciaEditando = incidencia
                                textoEdicion = incidencia.descripcion
                            }) { Icon(Icons.Default.Edit, contentDescription = "Editar incidencia") }
                            IconButton(onClick = { incidenciaAEliminar = incidencia }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar incidencia")
                            }
                        }
                    }
                    Text("${probador?.sucursal.orEmpty()} · Probador ${probador?.numero ?: "—"}")
                    Text(formatearFecha(incidencia.fecha), style = MaterialTheme.typography.labelMedium)
                    Text(incidencia.descripcion)
                    Text(
                        if (incidencia.resuelta) "Resuelta" else "Pendiente",
                        fontWeight = FontWeight.Bold,
                        color = if (incidencia.resuelta) EstadoLibre else EstadoRevisar
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { abrirProbador(incidencia.probadorId) },
                            shape = RoundedCornerShape(16.dp)
                        ) { Text("Ver probador") }
                        if (!incidencia.resuelta) {
                            OutlinedButton(
                                onClick = { resolver(incidencia.id) },
                                shape = RoundedCornerShape(16.dp)
                            ) { Text("Marcar resuelta") }
                        }
                    }
                }
            }
        }
    }

    incidenciaEditando?.let { incidencia ->
        AlertDialog(
            onDismissRequest = { incidenciaEditando = null },
            shape = RoundedCornerShape(16.dp),
            title = { Text("Editar incidencia") },
            text = {
                OutlinedTextField(
                    value = textoEdicion,
                    onValueChange = { textoEdicion = it },
                    label = { Text("Descripción") },
                    shape = RoundedCornerShape(16.dp),
                    minLines = 3
                )
            },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        editar(incidencia.id, textoEdicion)
                        incidenciaEditando = null
                    },
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Guardar cambios") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { incidenciaEditando = null },
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Cancelar") }
            }
        )
    }

    incidenciaAEliminar?.let { incidencia ->
        AlertDialog(
            onDismissRequest = { incidenciaAEliminar = null },
            shape = RoundedCornerShape(16.dp),
            title = { Text("Eliminar incidencia") },
            text = { Text("Esta acción no se puede deshacer. ¿Eliminar esta incidencia?") },
            confirmButton = {
                OutlinedButton(
                    onClick = {
                        eliminar(incidencia.id)
                        incidenciaAEliminar = null
                    },
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Eliminar") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { incidenciaAEliminar = null },
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Cancelar") }
            }
        )
    }
}
