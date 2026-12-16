package cl.duoc.gestionprobadores.grupo9

import cl.duoc.gestionprobadores.grupo9.repository.remote.ExternalApiService
import cl.duoc.gestionprobadores.grupo9.repository.remote.ExternalRetrofitInstance
import cl.duoc.gestionprobadores.grupo9.repository.remote.PublicacionExterna
import cl.duoc.gestionprobadores.grupo9.viewmodels.ExternalApiUiState
import cl.duoc.gestionprobadores.grupo9.viewmodels.ExternalApiViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ExternalApiViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var api: ExternalApiService

    @Before
    fun preparar() {
        Dispatchers.setMain(testDispatcher)
        api = mockk()

        mockkObject(ExternalRetrofitInstance)
        every { ExternalRetrofitInstance.api } returns api
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun estadoInicial_noTienePublicacionesNiError() {
        val viewModel = ExternalApiViewModel()

        assertEquals(ExternalApiUiState(), viewModel.uiState.value)
    }

    @Test
    fun cargarPublicaciones_guardaLaRespuestaEnElEstado() = runBlocking {
        val publicaciones = listOf(
            PublicacionExterna(
                userId = 1,
                id = 10,
                title = "Publicación de prueba",
                body = "Contenido de prueba"
            )
        )
        coEvery { api.obtenerPublicaciones() } returns publicaciones
        val viewModel = ExternalApiViewModel()

        viewModel.cargarPublicaciones()

        val estado = withTimeout(10_000) {
            viewModel.uiState.first { it.publicaciones.isNotEmpty() }
        }
        assertEquals(publicaciones, estado.publicaciones)
        assertFalse(estado.cargando)
        assertNull(estado.error)
        coVerify(exactly = 1) { api.obtenerPublicaciones() }
    }

    @Test
    fun cargarPublicaciones_siFallaLaApi_muestraError() = runBlocking {
        coEvery { api.obtenerPublicaciones() } throws IOException("Fallo simulado")
        val viewModel = ExternalApiViewModel()

        viewModel.cargarPublicaciones()

        val estado = withTimeout(10_000) {
            viewModel.uiState.first { it.error != null }
        }
        assertEquals("No se pudieron cargar las publicaciones", estado.error)
        assertFalse(estado.cargando)
        assertEquals(emptyList<PublicacionExterna>(), estado.publicaciones)
        coVerify(exactly = 1) { api.obtenerPublicaciones() }
    }
}