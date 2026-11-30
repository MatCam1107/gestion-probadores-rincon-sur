package cl.duoc.gestionprobadores.grupo9.view.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream

/*
 * Acceso a la cámara (recurso nativo), reunido en un solo lugar.
 *   1. rememberCameraCapture(): pide el permiso CAMERA y abre la cámara del sistema.
 *   2. guardarFotoTemporal():   guarda la foto como JPG y devuelve su URI.
 *
 * La URI devuelta es la que la vista entrega al ViewModel y termina guardada
 * en el campo Incidencia.fotoUri de la base de datos.
 */

/**
 * Prepara la captura de una foto y devuelve la acción que la inicia.
 *
 * Si el permiso de cámara ya fue concedido abre la cámara de inmediato; si no,
 * lo solicita y la abre solo cuando el usuario acepta.
 *
 * Uso:
 *   val abrirCamara = rememberCameraCapture { uri -> fotoUri = uri }
 *   PhotoBox(fotoUri = fotoUri, onTomarFoto = abrirCamara, ...)
 *
 * @param onImageCaptured recibe la URI de la foto ya guardada.
 */
@Composable
fun rememberCameraCapture(onImageCaptured: (String) -> Unit): () -> Unit {
    val context = LocalContext.current

    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        // Línea donde se provoca el guardado: la foto tomada pasa a ser un archivo con URI.
        if (bitmap != null) onImageCaptured(guardarFotoTemporal(context, bitmap))
    }
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) camara.launch(null)
    }

    return {
        val permisoConcedido = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (permisoConcedido) camara.launch(null) else permiso.launch(Manifest.permission.CAMERA)
    }
}

/**
 * Comprime la foto a JPG (calidad 90) y la guarda en la carpeta de caché de la app,
 * con un nombre único basado en la hora. Devuelve la URI del archivo como texto.
 */
fun guardarFotoTemporal(context: Context, bitmap: Bitmap): String {
    val archivo = File(context.cacheDir, "incidencia_${System.currentTimeMillis()}.jpg")
    FileOutputStream(archivo).use { salida ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, salida)
    }
    return archivo.toURI().toString()
}
