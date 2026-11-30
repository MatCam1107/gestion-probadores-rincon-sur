package cl.duoc.gestionprobadores.grupo9.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.gestionprobadores.grupo9.repository.models.Usuario
import cl.duoc.gestionprobadores.grupo9.view.theme.NaranjoAcento
import cl.duoc.gestionprobadores.grupo9.view.theme.TextoSobreNaranjo
import cl.duoc.gestionprobadores.grupo9.view.utils.AnimacionEntradaFormulario

@Composable
fun CuentaFormScreen(
    usuario: Usuario?,
    esNueva: Boolean,
    guardar: (String, String, String, List<String>, Boolean) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var activo by rememberSaveable { mutableStateOf(true) }
    var cargado by rememberSaveable { mutableStateOf(false) }
    var visible by rememberSaveable { mutableStateOf(false) }
    val sucursales = rememberSaveable(
        saver = listSaver<SnapshotStateList<String>, String>(
            save = { it.toList() },
            restore = { it.toMutableStateList() }
        )
    ) { mutableStateListOf<String>() }

    LaunchedEffect(usuario?.id) {
        if (usuario != null && !cargado) {
            nombre = usuario.nombre
            email = usuario.email
            activo = usuario.activo
            sucursales.clear()
            sucursales.addAll(usuario.listaSucursales())
            cargado = true
        }
        visible = true
    }

    AnimacionEntradaFormulario(visible = visible) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre completo") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(email, { email = it }, label = { Text("Correo corporativo") }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                contrasena,
                { contrasena = it },
                label = { Text(if (esNueva) "Contraseña que usará" else "Nueva contraseña (opcional)") },
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text("Sucursales donde trabaja", fontWeight = FontWeight.Bold)
            SUCURSALES.forEach { sucursal ->
                FilterChip(
                    selected = sucursal in sucursales,
                    onClick = { if (sucursal in sucursales) sucursales.remove(sucursal) else sucursales.add(sucursal) },
                    label = { Text(sucursal) }
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Cuenta activa", modifier = Modifier.weight(1f))
                Switch(checked = activo, onCheckedChange = { activo = it })
            }
            Button(
                onClick = { guardar(nombre, email, contrasena, sucursales.toList(), activo) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NaranjoAcento, contentColor = TextoSobreNaranjo),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (esNueva) "Crear cuenta" else "Guardar cambios", fontWeight = FontWeight.Bold)
            }
        }
    }
}
