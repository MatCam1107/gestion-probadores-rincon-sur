package cl.duoc.gestionprobadores.grupo9.view.theme

import androidx.compose.ui.graphics.Color

// Primarios de marca
val AzulMarino = Color(0xFF1E415B)        // primario, headers, botones secundarios
val AzulMarinoOscuro = Color(0xFF0E2536)  // fondos oscuros / tema Admin
val NaranjoAcento = Color(0xFFFD5B00)     // SOLO botones de acción principal y highlights
val Blanco = Color(0xFFFFFFFF)
val GrisAzuladoClaro = Color(0xFFF4F7FA)  // superficies claras

// Estados de probador (no usar naranjo acá)
val EstadoLibre = Color(0xFF22C55E)       // verde (emerald-500)
val EstadoOcupado = Color(0xFFF59E0B)     // ámbar (amber-500)
val EstadoExcedido = Color(0xFFEF4444)    // rojo (red-500)
val EstadoRevisar = Color(0xFFA855F7)     // morado (purple-500)
val EstadoClausurado = Color(0xFF94A3B8)  // gris (slate-400)

// Texto sobre fondos de color
val TextoSobreNaranjo = AzulMarinoOscuro  // #0E2536, nunca texto chico blanco sobre naranjo

// Superficies de apoyo modo claro (fondos suaves por estado)
val FondoLibre = Color(0xFFDCFCE7)
val FondoOcupado = Color(0xFFFEF3C7)
val FondoExcedido = Color(0xFFFEE2E2)
val FondoRevisar = Color(0xFFF3E8FF)
val FondoClausurado = Color(0xFFE2E8F0)

// Superficies de apoyo modo oscuro (Admin)
val SuperficieAdminCard = Color(0xFF16334A)
val DivisorAdmin = Color(0xFF254B68)

// Alias de compatibilidad interna del proyecto
val AzulMarca = AzulMarino
val NaranjaMarca = NaranjoAcento
val FondoClaro = GrisAzuladoClaro
val VerdeLibre = EstadoLibre
val RojoError = EstadoExcedido
val MoradoRevisar = EstadoRevisar
val PuntoLibre = EstadoLibre
val PuntoOcupado = EstadoOcupado
val PuntoExcedido = EstadoExcedido
val PuntoRevisar = EstadoRevisar
val PuntoClausurado = EstadoClausurado
