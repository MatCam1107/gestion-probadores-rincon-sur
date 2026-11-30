package cl.duoc.gestionprobadores.grupo9.view.utils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Caja de foto reutilizable: muestra la foto tomada (si existe) y los botones
 * para tomarla, cambiarla o quitarla.
 *
 * No guarda estado propio: recibe la URI y avisa hacia arriba con callbacks,
 * así la pantalla que la usa sigue siendo la dueña del dato.
 *
 * @param fotoUri URI de la foto guardada, o null si todavía no hay foto.
 * @param onTomarFoto se invoca al tocar "Tomar foto" / "Cambiar foto".
 * @param onQuitarFoto se invoca al tocar "Quitar foto".
 */
@Composable
fun PhotoBox(
    fotoUri: String?,
    onTomarFoto: () -> Unit,
    onQuitarFoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Coil carga la imagen desde la URI guardada por CameraCapture.kt
        fotoUri?.let {
            AsyncImage(
                model = it,
                contentDescription = "Foto de la incidencia",
                modifier = Modifier.fillMaxWidth().height(180.dp)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onTomarFoto, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null)
                Text(if (fotoUri == null) "Tomar foto" else "Cambiar foto", modifier = Modifier.padding(start = 8.dp))
            }
            if (fotoUri != null) {
                OutlinedButton(onClick = onQuitarFoto) { Text("Quitar foto") }
            }
        }
    }
}
