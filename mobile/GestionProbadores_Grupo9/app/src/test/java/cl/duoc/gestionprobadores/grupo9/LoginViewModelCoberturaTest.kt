package cl.duoc.gestionprobadores.grupo9

import android.app.Application
import cl.duoc.gestionprobadores.grupo9.repository.data.AppDatabase
import cl.duoc.gestionprobadores.grupo9.repository.data.UsuarioDao
import cl.duoc.gestionprobadores.grupo9.repository.models.Usuario
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import cl.duoc.gestionprobadores.grupo9.repository.remote.RetrofitInstance
import cl.duoc.gestionprobadores.grupo9.viewmodels.LoginViewModel
import io.mockk.coEvery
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
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelCoberturaTest {

    private val dispatcher = Dispatchers.Unconfined
    private lateinit var application: Application
    private lateinit var database: AppDatabase
    private lateinit var dao: UsuarioDao
    private lateinit var api: ApiService

    private val usuario = Usuario(
        id = 7,
        nombre = "Ana Rojas",
        email = "ana.rojas@rinconsur.cl",
        contrasena = "12345678",
        sucursales = "Plaza Norte|Mall Vespucio"
    )

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
        application = mockk(relaxed = true)
        database = mockk(relaxed = true)
        dao = mockk(relaxed = true)
        api = mockk()
        mockkObject(AppDatabase.Companion, RetrofitInstance)
        every { AppDatabase.obtener(application) } returns database
        every { database.usuarioDao() } returns dao
        every { RetrofitInstance.api } returns api
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun iniciarSesion_conCredencialesIncorrectasMuestraError() = runBlocking {
        coEvery { api.login(any()) } throws IOException("No disponible")
        coEvery { dao.iniciarSesion(any(), any()) } returns null
        val viewModel = LoginViewModel(application)

        viewModel.iniciarSesion()

        val estado = withTimeout(10_000) {
            viewModel.uiState.first { it.error == "Correo o contraseña incorrectos" }
        }
        assertFalse(estado.cargando)
        assertNull(estado.usuario)
    }

    @Test
    fun iniciarSesion_conCuentaDesactivadaRechazaAcceso() = runBlocking {
        coEvery { api.login(any()) } returns usuario.copy(activo = false)
        val viewModel = LoginViewModel(application)

        viewModel.iniciarSesion()

        val estado = withTimeout(10_000) {
            viewModel.uiState.first { it.error == "Esta cuenta está desactivada" }
        }
        assertFalse(estado.cargando)
        assertNull(estado.usuario)
    }

    @Test
    fun iniciarSesion_colaboradorRespetaSucursalElegidaYBorraClave() = runBlocking {
        coEvery { api.login(any()) } returns usuario
        val viewModel = LoginViewModel(application)
        viewModel.seleccionarSucursal("Mall Vespucio")

        viewModel.iniciarSesion()

        val estado = withTimeout(10_000) {
            viewModel.uiState.first { it.usuario != null }
        }
        assertEquals(usuario, estado.usuario)
        assertEquals("Mall Vespucio", estado.sucursalSeleccionada)
        assertEquals("", estado.contrasena)
        assertFalse(estado.cargando)
    }

    @Test
    fun iniciarSesion_administradorSeleccionaTodasLasSucursales() = runBlocking {
        val administrador = usuario.copy(rol = Usuario.ROL_ADMINISTRADOR)
        coEvery { api.login(any()) } returns administrador
        val viewModel = LoginViewModel(application)

        viewModel.iniciarSesion()

        val estado = withTimeout(10_000) {
            viewModel.uiState.first { it.usuario != null }
        }
        assertEquals("Todas", estado.sucursalSeleccionada)
    }

    @Test
    fun cambiarEmail_colaboradorCargaSusSucursales() = runBlocking {
        coEvery { api.obtenerUsuarios() } returns listOf(usuario)
        val viewModel = LoginViewModel(application)

        viewModel.cambiarEmail(" ANA.ROJAS@RINCONSUR.CL ")

        val estado = withTimeout(10_000) {
            viewModel.uiState.first { it.sucursalesDisponibles.size == 2 }
        }
        assertEquals(listOf("Plaza Norte", "Mall Vespucio"), estado.sucursalesDisponibles)
        assertEquals("Plaza Norte", estado.sucursalSeleccionada)
    }
}