package cl.duoc.gestionprobadores.grupo9.view.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.gestionprobadores.grupo9.repository.models.EstadoProbador
import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.repository.models.UsoProbador
import cl.duoc.gestionprobadores.grupo9.view.theme.AzulMarinoOscuro
import cl.duoc.gestionprobadores.grupo9.view.theme.NaranjoAcento
import cl.duoc.gestionprobadores.grupo9.view.theme.TextoSobreNaranjo
import cl.duoc.gestionprobadores.grupo9.view.utils.formatearDuracion
import cl.duoc.gestionprobadores.grupo9.view.utils.formatearHora

@Composable
fun DetalleProbadorScreen(
    probador: Probador?,
    usos: List<UsoProbador>,
    incidencias: List<Incidencia>,
    ahora: Long,
    cola: Int,
    esAdministrador: Boolean,
    registrarIngreso: (Int, String) -> Unit,
    registrarSalida: (Int) -> Unit,
    clausurar: (String) -> Unit,
    habilitar: () -> Unit,
    reportar: () -> Unit,
    resolverIncidencia: (Int) -> Unit
) {
    if (probador == null) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Probador no encontrado")
        }
        return
    }
    var dialogo by remember { mutableStateOf<String?>(null) }
    val colorVivo = colorVivoEstado(probador.estado)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(
                containerColor = colorEstado(probador.estado),
                contentColor = AzulMarinoOscuro
            ),
            modifier = Modifier.border(3.dp, colorVivo, CircleShape)
        ) {
            Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = iconoEstado(probador.estado),
                    contentDescription = textoEstado(probador.estado),
                    tint = colorVivo,
                    modifier = Modifier.size(28.dp).padding(bottom = 4.dp)
                )
                Text(textoEstado(probador.estado), fontWeight = FontWeight.Bold, color = colorVivo)
                if (probador.horaInicio != null) {
                    Text(formatearDuracion(ahora - probador.horaInicio), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text("de 15:00 permitidos", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Text("Probador ${probador.numero} · ${probador.sucursal}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (probador.estado == EstadoProbador.EXCEDIDO && probador.horaInicio != null) {
            Text(
                "+${formatearDuracion(ahora - probador.horaInicio - 15 * 60_000L)} sobre el límite",
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DatoDetalle("Desde", probador.horaInicio?.let(::formatearHora) ?: "—", Modifier.weight(1f))
            DatoDetalle("Prendas", if (probador.cantidadPrendas > 0) probador.cantidadPrendas.toString() else "—", Modifier.weight(1f))
            DatoDetalle("En espera", cola.toString(), Modifier.weight(1f))
        }
        if (!probador.rutCliente.isNullOrBlank()) {
            DatoDetalle("RUT cliente dentro", probador.rutCliente, Modifier.fillMaxWidth())
        }

        if (esAdministrador) {
            Text("Como administrador supervisas; no ingresas ni liberas clientes.", textAlign = TextAlign.Center)
        } else when (probador.estado) {
            EstadoProbador.LIBRE -> {
                Button(
                    onClick = { dialogo = "ingreso" },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjoAcento, contentColor = TextoSobreNaranjo),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (cola > 0) "Entra el siguiente cliente" else "Registrar ingreso", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { dialogo = "clausura" },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Clausurar probador") }
            }
            EstadoProbador.OCUPADO, EstadoProbador.EXCEDIDO ->
                Button(
                    onClick = { dialogo = "salida" },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjoAcento, contentColor = TextoSobreNaranjo),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Marcar como libre", fontWeight = FontWeight.Bold) }
            EstadoProbador.CLAUSURADO ->
                Button(
                    onClick = habilitar,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjoAcento, contentColor = TextoSobreNaranjo),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Habilitar probador", fontWeight = FontWeight.Bold) }
            EstadoProbador.REVISAR -> {
                Text(
                    "Hay una incidencia pendiente. Si nadie puede revisarla todavía, puedes dejarlo funcionando igual — la alerta sigue activa hasta que se resuelva.",
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = habilitar,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Habilitar de todas formas") }
            }
        }
        OutlinedButton(
            onClick = reportar,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Reportar incidencia") }

        val incidenciasPendientes = incidencias.filter { !it.resuelta }
        if (incidenciasPendientes.isNotEmpty()) {
            Text("Incidencias pendientes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            incidenciasPendientes.take(3).forEach { incidencia ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tituloTipoIncidencia(incidencia.tipo), fontWeight = FontWeight.Bold)
                        Text(
                            etiquetaTipoIncidencia(incidencia.tipo),
                            style = MaterialTheme.typography.labelSmall,
                            color = colorTipoIncidencia(incidencia.tipo),
                            fontWeight = FontWeight.Bold
                        )
                        Text(incidencia.descripcion)
                        OutlinedButton(
                            onClick = { resolverIncidencia(incidencia.id) },
                            shape = RoundedCornerShape(16.dp)
                        ) { Text("Marcar como resuelta") }
                    }
                }
            }
        }
        Text("Usos recientes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
        usos.take(3).forEach { uso ->
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${formatearHora(uso.horaIngreso)} a ${formatearHora(uso.horaSalida)}")
                        Text("${uso.duracionMinutos()} min", fontWeight = FontWeight.Bold)
                    }
                    if (uso.rutCliente.isNotBlank()) Text("RUT cliente: ${uso.rutCliente}", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }

    if (dialogo == "ingreso") {
        DialogoIngreso("¿Con cuántas prendas ingresa?", 3, 1, 10, "Registrar", { dialogo = null }) { prendas, rut ->
            dialogo = null
            registrarIngreso(prendas, rut)
        }
    }
    if (dialogo == "salida") {
        DialogoContador(
            titulo = "¿Con cuántas prendas sale?",
            valorInicial = probador.cantidadPrendas,
            minimo = 0,
            maximo = probador.cantidadPrendas,
            confirmar = "Liberar",
            alCerrar = { dialogo = null },
            alConfirmar = {
                dialogo = null
                registrarSalida(it)
            }
        )
    }
    if (dialogo == "clausura") {
        AlertDialog(
            onDismissRequest = { dialogo = null },
            shape = RoundedCornerShape(16.dp),
            title = { Text("Clausurar probador") },
            text = { Text("Selecciona el motivo") },
            confirmButton = {
                Button(
                    onClick = { dialogo = null; clausurar("En limpieza") },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjoAcento, contentColor = TextoSobreNaranjo)
                ) { Text("En limpieza", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { dialogo = null; clausurar("Sucio") },
                    shape = RoundedCornerShape(16.dp)
                ) { Text("Sucio") }
            }
        )
    }
}

@Composable
private fun DatoDetalle(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelMedium)
            Text(valor, fontWeight = FontWeight.Bold)
        }
    }
}

fun tituloTipoIncidencia(tipo: String): String = when (tipo) {
    Incidencia.PRENDA_TIENDA -> "Objeto perdido de la tienda"
    Incidencia.OBJETO_CLIENTE -> "Objeto del cliente encontrado"
    else -> "Faltan prendas (pérdida)"
}
