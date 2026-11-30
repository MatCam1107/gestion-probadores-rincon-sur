package cl.duoc.gestionprobadores.grupo9.viewmodels

object Validaciones {
    private val correo = Regex("^[A-Za-z0-9._%+-]+@rinconsur\\.cl$")
    private val nombre = Regex("^[A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+(?: [A-Za-zÁÉÍÓÚáéíóúÜüÑñ]+)+$")
    private val formatoRut = Regex("^[0-9]{1,8}-[0-9kK]$")

    fun errorCorreo(valor: String): String? = when {
        valor.isBlank() -> "Ingresa el correo corporativo"
        !correo.matches(valor.trim()) -> "Usa un correo @rinconsur.cl"
        else -> null
    }

    fun errorContrasena(valor: String, obligatoria: Boolean = true): String? = when {
        obligatoria && valor.isBlank() -> "Ingresa la contraseña"
        valor.isNotBlank() && valor.length < 8 -> "Debe tener al menos 8 caracteres"
        else -> null
    }

    fun errorNombre(valor: String): String? = when {
        valor.isBlank() -> "Ingresa el nombre completo"
        !nombre.matches(valor.trim()) -> "Escribe nombre y apellido usando solo letras"
        else -> null
    }

    fun errorDescripcion(valor: String): String? = when {
        valor.isBlank() -> "Describe la incidencia"
        valor.trim().length < 5 -> "Escribe al menos 5 caracteres"
        else -> null
    }

    /**
     * Valida el RUT del cliente al que se le asigna el probador: formato (cuerpo-dv,
     * sin puntos) y dígito verificador real (módulo 11), para quedar con un dato
     * confiable si después hay que ubicar a la persona por una prenda u objeto perdido.
     */
    fun errorRut(valor: String): String? {
        val limpio = valor.trim().replace(".", "").uppercase()
        return when {
            limpio.isBlank() -> "Ingresa el RUT del cliente"
            !formatoRut.matches(limpio) -> "Usa el formato 12345678-9 (sin puntos)"
            dvEsperado(limpio.substringBefore("-")) != limpio.substringAfter("-") -> "El RUT no es válido (dígito verificador no coincide)"
            else -> null
        }
    }

    /** Normaliza un RUT ya validado por [errorRut] a "cuerpo-dv", sin puntos ni espacios. */
    fun normalizarRut(valor: String): String = valor.trim().replace(".", "").uppercase()

    private fun dvEsperado(cuerpo: String): String {
        var suma = 0
        var multiplicador = 2
        for (c in cuerpo.reversed()) {
            suma += (c - '0') * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }
        val resto = 11 - (suma % 11)
        return when (resto) {
            11 -> "0"
            10 -> "K"
            else -> resto.toString()
        }
    }
}
