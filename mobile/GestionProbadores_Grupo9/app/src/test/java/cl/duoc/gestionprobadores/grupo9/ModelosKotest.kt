package cl.duoc.gestionprobadores.grupo9

import cl.duoc.gestionprobadores.grupo9.repository.models.UsoProbador
import cl.duoc.gestionprobadores.grupo9.repository.models.Usuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ModelosKotest : StringSpec({

    "Usuario debe separar correctamente sus sucursales" {
        val usuario = Usuario(
            nombre = "Ana Rojas",
            email = "ana.rojas@rinconsur.cl",
            contrasena = "12345678",
            sucursales = "Plaza Norte|Costanera Center"
        )

        usuario.listaSucursales() shouldBe listOf(
            "Plaza Norte",
            "Costanera Center"
        )
    }

    "Un usuario administrador debe ser identificado correctamente" {
        val usuario = Usuario(
            nombre = "Administrador",
            email = "admin@rinconsur.cl",
            contrasena = "12345678",
            rol = Usuario.ROL_ADMINISTRADOR,
            sucursales = "Todas"
        )

        usuario.esAdministrador() shouldBe true
    }

    "Un usuario colaborador no debe ser identificado como administrador" {
        val usuario = Usuario(
            nombre = "Ana Rojas",
            email = "ana.rojas@rinconsur.cl",
            contrasena = "12345678",
            rol = Usuario.ROL_COLABORADOR,
            sucursales = "Plaza Norte"
        )

        usuario.esAdministrador() shouldBe false
    }

    "UsoProbador debe calcular una duración de 15 minutos" {
        val uso = UsoProbador(
            probadorId = 1,
            horaIngreso = 0L,
            horaSalida = 15 * 60_000L,
            prendasEntrada = 2,
            prendasSalida = 2
        )

        uso.duracionMinutos() shouldBe 15
    }

    "UsoProbador debe detectar un faltante" {
        val uso = UsoProbador(
            probadorId = 1,
            horaIngreso = 0L,
            horaSalida = 10 * 60_000L,
            prendasEntrada = 3,
            prendasSalida = 2
        )

        uso.tieneFaltante() shouldBe true
    }

    "UsoProbador no debe detectar faltante cuando salen todas las prendas" {
        val uso = UsoProbador(
            probadorId = 1,
            horaIngreso = 0L,
            horaSalida = 10 * 60_000L,
            prendasEntrada = 3,
            prendasSalida = 3
        )

        uso.tieneFaltante() shouldBe false
    }

    "UsoProbador debe detectar cuando se exceden los 15 minutos" {
        val uso = UsoProbador(
            probadorId = 1,
            horaIngreso = 0L,
            horaSalida = 16 * 60_000L,
            prendasEntrada = 1,
            prendasSalida = 1
        )

        uso.excedioTiempo() shouldBe true
    }

    "UsoProbador no debe detectar exceso al cumplir exactamente 15 minutos" {
        val uso = UsoProbador(
            probadorId = 1,
            horaIngreso = 0L,
            horaSalida = 15 * 60_000L,
            prendasEntrada = 1,
            prendasSalida = 1
        )

        uso.excedioTiempo() shouldBe false
    }
})