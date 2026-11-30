package cl.duoc.gestionprobadores.grupo9.view.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val esquemaColaborador = lightColorScheme(
    primary = AzulMarino,
    onPrimary = Blanco,
    primaryContainer = AzulMarino,
    onPrimaryContainer = Blanco,
    secondary = NaranjoAcento,
    onSecondary = TextoSobreNaranjo,
    tertiary = NaranjoAcento,
    onTertiary = TextoSobreNaranjo,
    background = GrisAzuladoClaro,
    onBackground = AzulMarinoOscuro,
    surface = Blanco,
    onSurface = AzulMarinoOscuro,
    surfaceVariant = Color(0xFFE6EEF4),
    onSurfaceVariant = AzulMarino,
    error = EstadoExcedido,
    onError = Blanco,
    errorContainer = FondoRevisar,
    onErrorContainer = AzulMarinoOscuro
)

private val esquemaAdministrador = darkColorScheme(
    primary = NaranjoAcento,
    onPrimary = TextoSobreNaranjo,
    primaryContainer = AzulMarinoOscuro,
    onPrimaryContainer = Blanco,
    secondary = AzulMarino,
    onSecondary = Blanco,
    tertiary = NaranjoAcento,
    onTertiary = TextoSobreNaranjo,
    background = AzulMarinoOscuro,
    onBackground = Blanco,
    surface = SuperficieAdminCard,
    onSurface = Blanco,
    surfaceVariant = DivisorAdmin,
    onSurfaceVariant = Color(0xFFCBD5E1),
    error = EstadoExcedido,
    onError = Blanco,
    errorContainer = Color(0xFF3B1F54),
    onErrorContainer = Color(0xFFF3E8FF)
)

@Composable
fun GestionProbadoresTheme(
    modoAdministrador: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (modoAdministrador) esquemaAdministrador else esquemaColaborador,
        content = content
    )
}
