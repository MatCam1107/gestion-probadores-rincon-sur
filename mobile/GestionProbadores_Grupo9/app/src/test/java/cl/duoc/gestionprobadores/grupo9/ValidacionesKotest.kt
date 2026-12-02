package cl.duoc.gestionprobadores.grupo9

import cl.duoc.gestionprobadores.grupo9.viewmodels.Validaciones
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ValidacionesKotest : StringSpec({

    "Una contraseña de 7 caracteres debe entregar un error" {
        val resultado = Validaciones.errorContrasena("1234567")
        resultado shouldBe "Debe tener al menos 8 caracteres"
    }

    "Una contraseña de 8 caracteres no debe entregar un error" {
        val resultado = Validaciones.errorContrasena("12345678")
        resultado shouldBe null
    }

    "Una contraseña vacía obligatoria debe entregar un error" {
        val resultado = Validaciones.errorContrasena("")
        resultado shouldBe "Ingresa la contraseña"
    }

    "Una contraseña vacía no obligatoria no debe entregar un error" {
        val resultado = Validaciones.errorContrasena("", obligatoria = false)
        resultado shouldBe null
    }

    "Un correo vacío debe entregar un error" {
        val resultado = Validaciones.errorCorreo("")
        resultado shouldBe "Ingresa el correo corporativo"
    }

    "Un nombre vacío debe entregar un error" {
        val resultado = Validaciones.errorNombre("")
        resultado shouldBe "Ingresa el nombre completo"
    }

    "Un nombre sin apellido debe entregar un error" {
        val resultado = Validaciones.errorNombre("Ana")
        resultado shouldBe "Escribe nombre y apellido usando solo letras"
    }

    "Un nombre y apellido válidos no deben entregar un error" {
        val resultado = Validaciones.errorNombre("Ana Rojas")
        resultado shouldBe null
    }

    "Un nombre con números debe entregar un error" {
        val resultado = Validaciones.errorNombre("Ana123 Rojas")
        resultado shouldBe "Escribe nombre y apellido usando solo letras"
    }

    "Una descripción vacía debe entregar un error" {
        val resultado = Validaciones.errorDescripcion("")
        resultado shouldBe "Describe la incidencia"
    }

    "Una descripción con menos de 5 caracteres debe entregar un error" {
        val resultado = Validaciones.errorDescripcion("Fuga")
        resultado shouldBe "Escribe al menos 5 caracteres"
    }

    "Una descripción válida no debe entregar un error" {
        val resultado = Validaciones.errorDescripcion("Falta una prenda")
        resultado shouldBe null
    }

    "Un RUT vacío debe entregar un error" {
        val resultado = Validaciones.errorRut("")
        resultado shouldBe "Ingresa el RUT del cliente"
    }

    "Un RUT con formato incorrecto debe entregar un error" {
        val resultado = Validaciones.errorRut("123456789")
        resultado shouldBe "Usa el formato 12345678-9 (sin puntos)"
    }

    "Un RUT con dígito verificador incorrecto debe entregar un error" {
        val resultado = Validaciones.errorRut("12345678-9")
        resultado shouldBe "El RUT no es válido (dígito verificador no coincide)"
    }

    "Un RUT válido no debe entregar un error" {
        val resultado = Validaciones.errorRut("12345678-5")
        resultado shouldBe null
    }

    "El RUT debe normalizarse sin puntos y con mayúsculas" {
        val resultado = Validaciones.normalizarRut("12.345.678-5")
        resultado shouldBe "12345678-5"
    }
})