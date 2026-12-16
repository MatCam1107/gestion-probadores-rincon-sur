package cl.duoc.gestionprobadores.grupo9

import android.app.Application
import cl.duoc.gestionprobadores.grupo9.repository.data.AppDatabase
import cl.duoc.gestionprobadores.grupo9.repository.data.IncidenciaDao
import cl.duoc.gestionprobadores.grupo9.repository.data.ProbadorDao
import cl.duoc.gestionprobadores.grupo9.repository.data.UsoProbadorDao
import cl.duoc.gestionprobadores.grupo9.repository.models.EstadoProbador
import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import cl.duoc.gestionprobadores.grupo9.repository.remote.RetrofitInstance
import cl.duoc.gestionprobadores.grupo9.viewmodels.IncidenciaViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IncidenciaViewModelCoberturaTest {
    private lateinit var app: Application
    private lateinit var db: AppDatabase
    private lateinit var incidencias: IncidenciaDao
    private lateinit var probadores: ProbadorDao
    private lateinit var usos: UsoProbadorDao
    private lateinit var api: ApiService

    @Before
    fun preparar() {
        // IO es real en el ViewModel; evitamos mezclar runBlocking con tiempo virtual.
        Dispatchers.setMain(Dispatchers.Unconfined)
        app = mockk(relaxed = true)
        db = mockk(relaxed = true)
        incidencias = mockk(relaxed = true)
        probadores = mockk(relaxed = true)
        usos = mockk(relaxed = true)
        api = mockk(relaxed = true)

        mockkObject(AppDatabase.Companion, RetrofitInstance)
        every { AppDatabase.obtener(app) } returns db
        every { RetrofitInstance.api } returns api
        every { db.incidenciaDao() } returns incidencias
        every { db.probadorDao() } returns probadores
        every { db.usoProbadorDao() } returns usos
        every { incidencias.observarTodas() } returns emptyFlow()
        every { probadores.observarTodos() } returns emptyFlow()
        every { usos.observarTodos() } returns emptyFlow()
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun guardarIncidenciaMarcaProbadorDisponibleParaRevision() = runBlocking {
        val probador = Probador(id = 4, sucursal = "Centro", numero = 2)
        coEvery { probadores.buscarPorId(4) } returns probador
        val vm = IncidenciaViewModel(app)
        val termino = CompletableDeferred<Unit>()
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) { vm.mensajes.first() }

        vm.guardar(4, Incidencia.PRENDAS_FALTANTES, " Falta una prenda ", 1, null, "Ana") {
            termino.complete(Unit)
        }

        assertEquals(
            "Incidencia guardada. Puedes verla en la pestaña Incidencias.",
            withTimeout(10_000) { mensaje.await() }
        )
        coVerify(exactly = 1) {
            incidencias.insertar(match {
                it.descripcion == "Falta una prenda" && it.cantidadFaltante == 1
            })
        }
        coVerify(exactly = 1) {
            probadores.actualizar(probador.copy(estado = EstadoProbador.REVISAR))
        }
        withTimeout(10_000) { termino.await() }
    }

    @Test
    fun editarIncidenciaRecortaDescripcionYConfirma() = runBlocking {
        val incidencia = Incidencia(
            id = 8, probadorId = 4, tipo = Incidencia.PRENDA_TIENDA,
            descripcion = "Antes", reportadaPor = "Ana"
        )
        coEvery { incidencias.buscarPorId(8) } returns incidencia
        val vm = IncidenciaViewModel(app)
        val termino = CompletableDeferred<Unit>()
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) { vm.mensajes.first() }

        vm.editar(8, " Descripción corregida ") { termino.complete(Unit) }

        assertEquals("Incidencia actualizada", withTimeout(10_000) { mensaje.await() })
        coVerify(exactly = 1) {
            incidencias.actualizar(incidencia.copy(descripcion = "Descripción corregida"))
        }
        withTimeout(10_000) { termino.await() }
    }

    @Test
    fun resolverUltimaIncidenciaLiberaProbadorSinCliente() = runBlocking {
        val incidencia = Incidencia(
            id = 8, probadorId = 4, tipo = Incidencia.PRENDA_TIENDA,
            descripcion = "Prenda olvidada", reportadaPor = "Ana"
        )
        val probador = Probador(
            id = 4, sucursal = "Centro", numero = 2, estado = EstadoProbador.REVISAR
        )
        coEvery { incidencias.buscarPorId(8) } returns incidencia
        coEvery { probadores.buscarPorId(4) } returns probador
        val vm = IncidenciaViewModel(app)
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) { vm.mensajes.first() }

        vm.resolver(8, "Nicolás")

        assertEquals("Incidencia resuelta", withTimeout(10_000) { mensaje.await() })
        coVerify(exactly = 1) {
            incidencias.actualizar(match {
                it.id == 8 && it.resuelta &&
                        it.resueltaPor == "Nicolás" && it.fechaResolucion != null
            })
        }
        coVerify(exactly = 1) {
            probadores.actualizar(probador.copy(estado = EstadoProbador.LIBRE))
        }
    }

    @Test
    fun eliminarUltimaIncidenciaPendienteLiberaProbador() = runBlocking {
        val incidencia = Incidencia(
            id = 9, probadorId = 4, tipo = Incidencia.OBJETO_CLIENTE,
            descripcion = "Objeto olvidado", reportadaPor = "Ana"
        )
        val probador = Probador(
            id = 4, sucursal = "Centro", numero = 2, estado = EstadoProbador.REVISAR
        )
        coEvery { incidencias.buscarPorId(9) } returns incidencia
        coEvery { probadores.buscarPorId(4) } returns probador
        val vm = IncidenciaViewModel(app)
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) { vm.mensajes.first() }

        vm.eliminar(9)

        assertEquals("Incidencia eliminada", withTimeout(10_000) { mensaje.await() })
        coVerify(exactly = 1) { incidencias.eliminar(incidencia) }
        coVerify(exactly = 1) {
            probadores.actualizar(probador.copy(estado = EstadoProbador.LIBRE))
        }
    }
}