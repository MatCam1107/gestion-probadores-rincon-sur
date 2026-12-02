package cl.duoc.gestionprobadores.grupo9

import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import android.app.Application
import cl.duoc.gestionprobadores.grupo9.repository.data.AppDatabase
import cl.duoc.gestionprobadores.grupo9.repository.data.IncidenciaDao
import cl.duoc.gestionprobadores.grupo9.repository.data.ProbadorDao
import cl.duoc.gestionprobadores.grupo9.repository.data.UsoProbadorDao
import cl.duoc.gestionprobadores.grupo9.viewmodels.IncidenciaViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IncidenciaViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var application: Application
    private lateinit var db: AppDatabase
    private lateinit var incidenciaDao: IncidenciaDao
    private lateinit var probadorDao: ProbadorDao
    private lateinit var usoDao: UsoProbadorDao

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        application = mockk(relaxed = true)
        db = mockk(relaxed = true)
        incidenciaDao = mockk(relaxed = true)
        probadorDao = mockk(relaxed = true)
        usoDao = mockk(relaxed = true)

        every { db.incidenciaDao() } returns incidenciaDao
        every { db.probadorDao() } returns probadorDao
        every { db.usoProbadorDao() } returns usoDao

        coEvery { incidenciaDao.observarTodas() } returns emptyFlow()
        coEvery { probadorDao.observarTodos() } returns emptyFlow()
        coEvery { usoDao.observarTodos() } returns emptyFlow()

        mockkObject(AppDatabase.Companion)
        every { AppDatabase.obtener(application) } returns db
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun guardarIncidenciaConProbadorInexistente_noActualizaProbador() = runTest(testDispatcher) {
        coEvery { probadorDao.buscarPorId(99) } returns null

        val viewModel = IncidenciaViewModel(application)
        viewModel.guardar(
            probadorId = 99,
            tipo = Incidencia.PRENDA_TIENDA,
            descripcion = "Polera olvidada",
            cantidadFaltante = 0,
            fotoUri = null,
            colaborador = "Ana Rojas",
            alTerminar = {}
        )

        coVerify(exactly = 0) { probadorDao.actualizar(any()) }
    }

    @Test
    fun guardarConDescripcionVacia_noInsertaIncidenciaNiActualizaProbador() = runTest(testDispatcher) {
        val viewModel = IncidenciaViewModel(application)
        var terminoLlamado = false

        viewModel.guardar(
            probadorId = 5,
            tipo = "PRENDA_TIENDA",
            descripcion = "   ",
            cantidadFaltante = 0,
            fotoUri = null,
            colaborador = "Ana Rojas",
            alTerminar = { terminoLlamado = true }
        )

        coVerify(exactly = 0) { incidenciaDao.insertar(any()) }
        coVerify(exactly = 0) { probadorDao.actualizar(any()) }
        assertFalse(terminoLlamado)
    }
}
