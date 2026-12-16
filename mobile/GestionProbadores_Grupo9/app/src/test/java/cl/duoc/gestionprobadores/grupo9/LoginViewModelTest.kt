package cl.duoc.gestionprobadores.grupo9

import android.app.Application
import cl.duoc.gestionprobadores.grupo9.repository.data.AppDatabase
import cl.duoc.gestionprobadores.grupo9.repository.data.UsuarioDao
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import cl.duoc.gestionprobadores.grupo9.repository.remote.RetrofitInstance
import cl.duoc.gestionprobadores.grupo9.viewmodels.LoginUiState
import cl.duoc.gestionprobadores.grupo9.viewmodels.LoginViewModel
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class LoginViewModelTest {

    private lateinit var application: Application
    private lateinit var database: AppDatabase
    private lateinit var usuarioDao: UsuarioDao
    private lateinit var api: ApiService

    @Before
    fun preparar() {
        application = mockk(relaxed = true)
        database = mockk(relaxed = true)
        usuarioDao = mockk(relaxed = true)
        api = mockk(relaxed = true)

        mockkObject(AppDatabase.Companion, RetrofitInstance)
        every { AppDatabase.obtener(application) } returns database
        every { database.usuarioDao() } returns usuarioDao
        every { RetrofitInstance.api } returns api
    }

    @After
    fun limpiar() {
        unmockkAll()
    }

    @Test
    fun iniciarSesionConContrasenaCorta_muestraErrorSinConsultarApi() {
        val viewModel = LoginViewModel(application)

        viewModel.cambiarContrasena("123")
        viewModel.iniciarSesion()

        assertEquals("Debe tener al menos 8 caracteres", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.cargando)
        assertNull(viewModel.uiState.value.usuario)
        coVerify(exactly = 0) { api.login(any()) }
    }

    @Test
    fun cambiarContrasena_despuesDeUnErrorLimpiaElMensaje() {
        val viewModel = LoginViewModel(application)
        viewModel.cambiarContrasena("123")
        viewModel.iniciarSesion()

        viewModel.cambiarContrasena("12345678")

        assertEquals("12345678", viewModel.uiState.value.contrasena)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun cerrarSesion_restauraElEstadoInicial() {
        val viewModel = LoginViewModel(application)
        viewModel.seleccionarSucursal("Mall Vespucio")
        viewModel.cambiarContrasena("otraClave123")

        viewModel.cerrarSesion()

        assertEquals(LoginUiState(), viewModel.uiState.value)
    }
}