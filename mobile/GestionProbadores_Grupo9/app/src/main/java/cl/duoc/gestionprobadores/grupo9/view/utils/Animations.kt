package cl.duoc.gestionprobadores.grupo9.view.utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/*
 * Animaciones de la app, reunidas en un solo lugar.
 *   ANIMACIÓN 1: AnimacionEntradaFormulario  -> ReporteIncidenciaScreen, CuentaFormScreen
 *   ANIMACIÓN 2: Modifier.pulsoYRotacion()   -> logo de LoginScreen
 *   ANIMACIÓN 3: transiciones de navegación  -> NavHost en AppNavigation
 *
 * Las animaciones son solo capa de vista: no usan el modelo ni el repositorio.
 */

// ---------------------------------------------------------------------------
// ANIMACIÓN 1: el contenido aparece con fade + deslizamiento vertical
// ---------------------------------------------------------------------------
@Composable
fun AnimacionEntradaFormulario(
    visible: Boolean,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 500)) +
            slideInVertically(animationSpec = tween(durationMillis = 500)) { it / 2 },
        content = content
    )
}

// ---------------------------------------------------------------------------
// ANIMACIÓN 2: animación infinita (pulso de escala + rotación suave)
// Uso: Modifier.size(56.dp).pulsoYRotacion()
// ---------------------------------------------------------------------------
@Composable
fun Modifier.pulsoYRotacion(): Modifier {
    val transicion = rememberInfiniteTransition(label = "pulsoYRotacion")
    val escala by transicion.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "escala"
    )
    val rotacion by transicion.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rotacion"
    )
    return this.graphicsLayer {
        scaleX = escala
        scaleY = escala
        rotationZ = rotacion
    }
}

// ---------------------------------------------------------------------------
// ANIMACIÓN 3: transiciones de deslizamiento horizontal entre pantallas (NavHost)
// ---------------------------------------------------------------------------
val navEnterTransition: EnterTransition =
    slideInHorizontally(tween(250)) { it / 4 } + fadeIn(tween(250))

val navExitTransition: ExitTransition =
    slideOutHorizontally(tween(180)) { -it / 8 } + fadeOut(tween(180))

val navPopEnterTransition: EnterTransition =
    slideInHorizontally(tween(250)) { -it / 4 } + fadeIn(tween(250))

val navPopExitTransition: ExitTransition =
    slideOutHorizontally(tween(180)) { it / 8 } + fadeOut(tween(180))
