package cl.duoc.gestionprobadores.grupo9

import cl.duoc.gestionprobadores.grupo9.repository.ProbadorRepository
import cl.duoc.gestionprobadores.grupo9.repository.data.IncidenciaDao
import cl.duoc.gestionprobadores.grupo9.repository.data.ProbadorDao
import cl.duoc.gestionprobadores.grupo9.repository.data.UsoProbadorDao
import cl.duoc.gestionprobadores.grupo9.repository.models.EstadoProbador
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProbadorRepositoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var probadorDao: ProbadorDao
    private lateinit var usoDao: UsoProbadorDao
    private lateinit var incidenciaDao: IncidenciaDao
    private lateinit var api: ApiService
    private lateinit var repository: ProbadorRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        probadorDao = mockk(relaxed = true)
        usoDao = mockk(relaxed = true)
        incidenciaDao = mockk(relaxed = true)
        api = mockk(relaxed = true)

        coEvery { probadorDao.observarTodos() } returns emptyFlow()
        coEvery { usoDao.observarTodos() } returns emptyFlow()
        coEvery { incidenciaDao.observarTodas() } returns emptyFlow()

        repository = ProbadorRepository(
            probadorDao = probadorDao,
            usoDao = usoDao,
            incidenciaDao = incidenciaDao,
            api = api
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun sincronizarProbadores_actualizaRoomCuandoApiResponde() = runTest {
        val remotos: List<Probador> = listOf(
            Probador(id = 1, sucursal = "Plaza Norte", numero = 1, estado = EstadoProbador.LIBRE)
        )
        coEvery { api.obtenerProbadores() } returns remotos

        val resultado: Boolean = repository.sincronizarProbadores()

        assertTrue(resultado)
        coVerify(exactly = 1) { probadorDao.guardar(remotos.first()) }
    }

    @Test
    fun actualizarProbador_guardaLocalYSincronizaConApi() = runTest {
        val probador = Probador(id = 2, sucursal = "Mall Vespucio", numero = 3, estado = EstadoProbador.OCUPADO)
        coEvery { api.actualizarProbador(probador.id, probador) } returns probador

        val resultado: Boolean = repository.actualizarProbador(probador)

        assertEquals(true, resultado)
        coVerify(exactly = 1) { probadorDao.actualizar(probador) }
        coVerify(exactly = 1) { api.actualizarProbador(probador.id, probador) }
    }
}
