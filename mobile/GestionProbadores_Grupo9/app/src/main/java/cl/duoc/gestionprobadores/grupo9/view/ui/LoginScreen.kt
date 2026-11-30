package cl.duoc.gestionprobadores.grupo9.view.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.gestionprobadores.grupo9.view.theme.AzulMarino
import cl.duoc.gestionprobadores.grupo9.view.theme.AzulMarinoOscuro
import cl.duoc.gestionprobadores.grupo9.view.theme.NaranjoAcento
import cl.duoc.gestionprobadores.grupo9.view.theme.TextoSobreNaranjo
import cl.duoc.gestionprobadores.grupo9.view.utils.pulsoYRotacion
import cl.duoc.gestionprobadores.grupo9.viewmodels.LoginUiState

@Composable
fun LoginScreen(
    estado: LoginUiState,
    cambiarEmail: (String) -> Unit,
    cambiarContrasena: (String) -> Unit,
    seleccionarSucursal: (String) -> Unit,
    usarCuenta: (String) -> Unit,
    iniciarSesion: () -> Unit
) {
    var mostrar by remember { mutableStateOf(false) }
    var recordar by remember { mutableStateOf(true) }
    Surface(Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
                    .background(Brush.linearGradient(listOf(AzulMarinoOscuro, AzulMarino))),
                contentAlignment = Alignment.Center
            ) {
                // Logo Rincón Sur estilo viñeta con animación suave
                LogoRinconSurHeader(modifier = Modifier.pulsoYRotacion())
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Rincón Sur",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    if (estado.email.equals("admin@rinconsur.cl", true)) "Acceso de administración" else "¡Bienvenido, colaborador!",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text("Uso interno para la gestión de probadores", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(
                    value = estado.email,
                    onValueChange = cambiarEmail,
                    label = { Text("Correo corporativo") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = estado.contrasena,
                    onValueChange = cambiarContrasena,
                    label = { Text("Contraseña") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    visualTransformation = if (mostrar) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = { TextButton(onClick = { mostrar = !mostrar }) { Text(if (mostrar) "Ocultar" else "Ver") } },
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                )
                if (estado.sucursalesDisponibles.isNotEmpty()) {
                    SelectorSucursal(
                        seleccionada = estado.sucursalSeleccionada,
                        opciones = estado.sucursalesDisponibles,
                        alSeleccionar = seleccionarSucursal,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = recordar, onCheckedChange = { recordar = it })
                    Text("Recordar mi correo")
                }
                estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) }
                Button(
                    onClick = iniciarSesion,
                    enabled = !estado.cargando,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjoAcento, contentColor = TextoSobreNaranjo),
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
                ) {
                    if (estado.cargando) CircularProgressIndicator(strokeWidth = 2.dp, color = TextoSobreNaranjo, modifier = Modifier.height(22.dp))
                    else Text("Iniciar sesión", fontWeight = FontWeight.Bold)
                }
                Text("Cuentas de demostración · clave 12345678", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { usarCuenta("ana.rojas@rinconsur.cl") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Ana\n1 sucursal", textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { usarCuenta("carlos.perez@rinconsur.cl") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Carlos\n3 sucursales", textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { usarCuenta("admin@rinconsur.cl") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Administrador", textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
