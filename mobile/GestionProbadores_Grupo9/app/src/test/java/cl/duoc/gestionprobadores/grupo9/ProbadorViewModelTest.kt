package cl.duoc.gestionprobadores.grupo9

import android.app.Application
import androidx.lifecycle.ViewModelStore
import cl.duoc.gestionprobadores.grupo9.repository.data.AppDatabase
import cl.duoc.gestionprobadores.grupo9.repository.data.IncidenciaDao
import cl.duoc.gestionprobadores.grupo9.repository.data.ProbadorDao
import cl.duoc.gestionprobadores.grupo9.repository.data.UsoProbadorDao
import cl.duoc.gestionprobadores.grupo9.repository.models.EstadoProbador
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import cl.duoc.gestionprobadores.grupo9.repository.remote.RetrofitInstance
import cl.duoc.gestionprobadores.grupo9.viewmodels.ProbadorViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProbadorViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var application: Application
    private lateinit var database: AppDatabase
    private lateinit var probadorDao: ProbadorDao
    private lateinit var usoDao: UsoProbadorDao
    private lateinit var incidenciaDao: IncidenciaDao
    private lateinit var api: ApiService
    private lateinit var viewModelStore: ViewModelStore

    @Before
    fun preparar() {
        Dispatchers.setMain(testDispatcher)

        application = mockk(relaxed = true)
        database = mockk(relaxed = true)
        probadorDao = mockk(relaxed = true)
        usoDao = mockk(relaxed = true)
        incidenciaDao = mockk(relaxed = true)
        api = mockk(relaxed = true)
        viewModelStore = ViewModelStore()

        mockkObject(AppDatabase.Companion, RetrofitInstance)
        every { AppDatabase.obtener(application) } returns database
        every { database.probadorDao() } returns probadorDao
        every { database.usoProbadorDao() } returns usoDao
        every { database.incidenciaDao() } returns incidenciaDao
        every { RetrofitInstance.api } returns api

        every { probadorDao.observarTodos() } returns flowOf(emptyList())
        every { usoDao.observarTodos() } returns flowOf(emptyList())
        every { incidenciaDao.observarTodas() } returns flowOf(emptyList())
    }

    @After
    fun limpiar() {
        viewModelStore.clear()
        Dispatchers.resetMain()
        unmockkAll()
    }

    private fun crearViewModel(): ProbadorViewModel =
        ProbadorViewModel(application).also {
            viewModelStore.put("probador", it)
        }

    @Test
    fun cantidadCola_muestraValoresIniciales() {
        val viewModel = crearViewModel()

        assertEquals(3, viewModel.cantidadCola("Plaza Norte"))
        assertEquals(2, viewModel.cantidadCola("Mall Vespucio"))
        assertEquals(0, viewModel.cantidadCola("Sucursal inexistente"))
    }

    @Test
    fun cambiarCola_mantieneCantidadEntreCeroYCincuenta() {
        val viewModel = crearViewModel()

        viewModel.cambiarCola("Plaza Norte", -10)
        assertEquals(0, viewModel.cantidadCola("Plaza Norte"))

        viewModel.cambiarCola("Plaza Norte", 100)
        assertEquals(50, viewModel.cantidadCola("Plaza Norte"))

        assertEquals(2, viewModel.cantidadCola("Mall Vespucio"))
    }

    @Test
    fun registrarIngreso_limitaPrendasYDescuentaLaFila() = runBlocking {
        val probador = Probador(
            id = 7,
            sucursal = "Plaza Norte",
            numero = 1,
            estado = EstadoProbador.LIBRE
        )
        coEvery { probadorDao.buscarPorId(7) } returns probador
        val viewModel = crearViewModel()
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.mensajes.first()
        }

        viewModel.registrarIngreso(
            probadorId = 7,
            prendas = 25,
            rutCliente = "12.345.678-5",
            sucursal = "Plaza Norte"
        )

        assertEquals(
            "Ingreso registrado con 25 prendas",
            withTimeout(10_000) { mensaje.await() }
        )
        coVerify(exactly = 1) {
            probadorDao.actualizar(
                match {
                    it.id == 7 &&
                            it.estado == EstadoProbador.OCUPADO &&
                            it.cantidadPrendas == 10 &&
                            it.rutCliente == "12345678-5" &&
                            it.horaInicio != null
                }
            )
        }
        assertEquals(2, viewModel.cantidadCola("Plaza Norte"))
    }

    @Test
    fun registrarSalida_conPrendasFaltantes_creaIncidenciaYDejaEnRevisar() = runBlocking {
        val probador = Probador(
            id = 8,
            sucursal = "Plaza Norte",
            numero = 2,
            estado = EstadoProbador.OCUPADO,
            horaInicio = System.currentTimeMillis() - 60_000,
            cantidadPrendas = 5,
            rutCliente = "12345678-5"
        )
        coEvery { probadorDao.buscarPorId(8) } returns probador
        val viewModel = crearViewModel()
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.mensajes.first()
        }

        viewModel.registrarSalida(
            probadorId = 8,
            prendasSalida = 3,
            colaborador = "Ana Rojas"
        )

        assertEquals(
            "Faltan 2 prendas: probador en Revisar",
            withTimeout(10_000) { mensaje.await() }
        )
        coVerify(exactly = 1) {
            usoDao.insertar(
                match {
                    it.probadorId == 8 &&
                            it.prendasEntrada == 5 &&
                            it.prendasSalida == 3
                }
            )
        }
        coVerify(exactly = 1) {
            incidenciaDao.insertar(
                match {
                    it.probadorId == 8 &&
                            it.cantidadFaltante == 2
                }
            )
        }
        coVerify(exactly = 1) {
            probadorDao.actualizar(
                match {
                    it.id == 8 &&
                            it.estado == EstadoProbador.REVISAR &&
                            it.horaInicio == null &&
                            it.cantidadPrendas == 0
                }
            )
        }
    }
}