package cl.duoc.gestionprobadores.grupo9.view.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.view.theme.NaranjoAcento
import cl.duoc.gestionprobadores.grupo9.view.theme.TextoSobreNaranjo
import cl.duoc.gestionprobadores.grupo9.view.utils.AnimacionEntradaFormulario
import cl.duoc.gestionprobadores.grupo9.view.utils.PhotoBox
import cl.duoc.gestionprobadores.grupo9.view.utils.rememberCameraCapture

@Composable
fun ReporteIncidenciaScreen(
    probadores: List<Probador>,
    sucursal: String,
    probadorInicial: Int,
    guardar: (Int, String, String, Int, String?, () -> Unit) -> Unit,
    incidencias: List<Incidencia> = emptyList(),
    mostrarPestañas: Boolean = false,
    resolverIncidencia: (Int) -> Unit = {},
    editarIncidencia: (Int, String) -> Unit = { _, _ -> },
    eliminarIncidencia: (Int) -> Unit = {},
    abrirProbador: (Int) -> Unit = {}
) {
    var pestaña by rememberSaveable { mutableStateOf("nueva") }
    var formularioVersion by rememberSaveable { mutableIntStateOf(0) }

    fun alGuardarExito() {
        formularioVersion++
        if (mostrarPestañas) pestaña = "incidencias"
    }

    if (mostrarPestañas) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(16.dp, 16.dp, 16.dp, 0.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = pestaña == "nueva", onClick = { pestaña = "nueva" }, label = { Text("Nueva incidencia") })
                FilterChip(
                    selected = pestaña == "incidencias",
                    onClick = { pestaña = "incidencias" },
                    label = { Text("Incidencias (${incidencias.count { !it.resuelta }})") }
                )
            }
            if (pestaña == "incidencias") {
                IncidenciasScreen(
                    incidencias = incidencias,
                    probadores = probadores,
                    sucursal = sucursal,
                    resolver = resolverIncidencia,
                    abrirProbador = abrirProbador,
                    editar = editarIncidencia,
                    eliminar = eliminarIncidencia
                )
            } else {
                key(formularioVersion) {
                    IncidenciaFormScreen(probadores, sucursal, probadorInicial, guardar, ::alGuardarExito)
                }
            }
        }
    } else {
        key(formularioVersion) {
            IncidenciaFormScreen(probadores, sucursal, probadorInicial, guardar, ::alGuardarExito)
        }
    }
}

@Composable
private fun IncidenciaFormScreen(
    probadores: List<Probador>,
    sucursal: String,
    probadorInicial: Int,
    guardar: (Int, String, String, Int, String?, () -> Unit) -> Unit,
    alGuardarExito: () -> Unit
) {
    var probadorId by rememberSaveable(probadorInicial) { mutableIntStateOf(probadorInicial) }
    var tipo by rememberSaveable { mutableStateOf(Incidencia.PRENDA_TIENDA) }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var faltantes by rememberSaveable { mutableIntStateOf(1) }
    var fotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var marca by rememberSaveable { mutableStateOf("") }
    var modelo by rememberSaveable { mutableStateOf("") }
    var talla by rememberSaveable { mutableStateOf("") }
    var tieneEtiqueta by rememberSaveable { mutableStateOf(true) }
    var sku by rememberSaveable { mutableStateOf("") }
    var objeto by rememberSaveable { mutableStateOf("") }
    var visible by rememberSaveable { mutableStateOf(false) }
    val visibles = probadores.filter { sucursal == "Todas" || it.sucursal == sucursal }

    LaunchedEffect(Unit) { visible = true }

    val abrirCamara = rememberCameraCapture(onImageCaptured = { uri -> fotoUri = uri })

    AnimacionEntradaFormulario(visible = visible) {
        Column(
            modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Tipo de incidencia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    Incidencia.PRENDA_TIENDA to "Objeto perdido de la tienda (encontrado en probador)",
                    Incidencia.OBJETO_CLIENTE to "Objeto del cliente encontrado (olvidado)",
                    Incidencia.PRENDAS_FALTANTES to "Faltan prendas de la tienda (pérdida / extravío)"
                ).forEach { (valor, texto) ->
                    FilterChip(
                        selected = tipo == valor,
                        onClick = { if (tipo != valor) { tipo = valor; fotoUri = null } },
                        label = { Text(texto) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Text("Probador donde ocurrió", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                visibles.forEach { probador ->
                    FilterChip(
                        selected = probadorId == probador.id,
                        onClick = { probadorId = probador.id },
                        label = { Text("Probador ${probador.numero}") }
                    )
                }
            }
            if (tipo == Incidencia.PRENDAS_FALTANTES) {
                Text("¿Cuántas prendas faltan?")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { faltantes = (faltantes - 1).coerceAtLeast(1) }, shape = RoundedCornerShape(16.dp)) { Text("−") }
                    Text(faltantes.toString(), style = MaterialTheme.typography.headlineSmall)
                    OutlinedButton(onClick = { faltantes = (faltantes + 1).coerceAtMost(10) }, shape = RoundedCornerShape(16.dp)) { Text("+") }
                }
            } else if (tipo == Incidencia.PRENDA_TIENDA) {
                Text("Datos del objeto / prenda de la tienda", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(marca, { marca = it }, label = { Text("Marca") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(modelo, { modelo = it }, label = { Text("Modelo (opcional)") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f))
                    OutlinedTextField(talla, { talla = it.take(4) }, label = { Text("Talla") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f))
                }
                Text("¿Tiene etiqueta?")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = tieneEtiqueta, onClick = { tieneEtiqueta = true }, label = { Text("Con etiqueta") })
                    FilterChip(selected = !tieneEtiqueta, onClick = { tieneEtiqueta = false; sku = "" }, label = { Text("Sin etiqueta") })
                }
                if (tieneEtiqueta) {
                    OutlinedTextField(
                        sku,
                        { sku = it.filter(Char::isDigit).take(4) },
                        label = { Text("Últimos 4 dígitos del SKU") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Text("¿Qué objeto del cliente se encontró?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Billetera", "Cartera o bolso", "Celular", "Llaves", "Prenda del cliente", "Otro").forEach { opcion ->
                        FilterChip(selected = objeto == opcion, onClick = { objeto = opcion }, label = { Text(opcion) })
                    }
                }
            }
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text(if (tipo == Incidencia.PRENDAS_FALTANTES) "¿Qué prendas faltan?" else "Descripción") },
                shape = RoundedCornerShape(16.dp),
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            if (tipo != Incidencia.PRENDAS_FALTANTES) {
                PhotoBox(fotoUri = fotoUri, onTomarFoto = abrirCamara, onQuitarFoto = { fotoUri = null })
            }
            var enviando by remember { mutableStateOf(false) }
            val formularioValido = when (tipo) {
                Incidencia.PRENDAS_FALTANTES -> descripcion.trim().length >= 5
                Incidencia.OBJETO_CLIENTE -> objeto.isNotBlank() && descripcion.trim().length >= 5 && fotoUri != null
                else -> marca.isNotBlank() && talla.isNotBlank() && descripcion.trim().length >= 5 &&
                    fotoUri != null && (!tieneEtiqueta || sku.length == 4)
            }
            Button(
                onClick = {
                    if (enviando) return@Button
                    enviando = true
                    val detalle = when (tipo) {
                        Incidencia.PRENDA_TIENDA -> buildString {
                            append("Marca: ${marca.trim()}")
                            if (modelo.isNotBlank()) append(", modelo: ${modelo.trim()}")
                            append(", talla: ${talla.trim().uppercase()}")
                            append(if (tieneEtiqueta) ", SKU terminado en $sku. " else ", sin etiqueta. ")
                            append(descripcion.trim())
                        }
                        Incidencia.OBJETO_CLIENTE -> "$objeto. ${descripcion.trim()}"
                        else -> descripcion.trim()
                    }
                    guardar(probadorId, tipo, detalle, faltantes, fotoUri, alGuardarExito)
                },
                enabled = probadorId > 0 && formularioValido && !enviando,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NaranjoAcento, contentColor = TextoSobreNaranjo),
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (enviando) "Guardando…" else "Guardar incidencia", fontWeight = FontWeight.Bold) }
        }
    }
}
