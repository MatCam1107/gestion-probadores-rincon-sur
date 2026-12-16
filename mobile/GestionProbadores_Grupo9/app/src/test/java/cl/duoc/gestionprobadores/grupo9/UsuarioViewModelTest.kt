package cl.duoc.gestionprobadores.grupo9

import android.app.Application
import cl.duoc.gestionprobadores.grupo9.repository.data.AppDatabase
import cl.duoc.gestionprobadores.grupo9.repository.data.UsuarioDao
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import cl.duoc.gestionprobadores.grupo9.repository.remote.RetrofitInstance
import cl.duoc.gestionprobadores.grupo9.viewmodels.UsuarioViewModel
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
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var application: Application
    private lateinit var database: AppDatabase
    private lateinit var usuarioDao: UsuarioDao
    private lateinit var api: ApiService

    @Before
    fun preparar() {
        Dispatchers.setMain(testDispatcher)

        application = mockk(relaxed = true)
        database = mockk(relaxed = true)
        usuarioDao = mockk(relaxed = true)
        api = mockk(relaxed = true)

        mockkObject(AppDatabase.Companion, RetrofitInstance)
        every { AppDatabase.obtener(application) } returns database
        every { database.usuarioDao() } returns usuarioDao
        every { RetrofitInstance.api } returns api
        every { usuarioDao.observarTodos() } returns flowOf(emptyList())
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun guardarSinNombre_noCreaCuenta() = runTest(testDispatcher) {
        val viewModel = UsuarioViewModel(application)
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.mensajes.first()
        }
        var termino = false

        viewModel.guardar(
            id = 0,
            nombre = " ",
            email = "ana.rojas@rinconsur.cl",
            contrasena = "12345678",
            sucursales = listOf("Plaza Norte"),
            activo = true,
            alTerminar = { termino = true }
        )

        assertEquals("Ingresa el nombre completo", mensaje.await())
        coVerify(exactly = 0) { api.crearUsuario(any()) }
        assertFalse(termino)
    }

    @Test
    fun guardarConCorreoNoCorporativo_noCreaCuenta() = runTest(testDispatcher) {
        val viewModel = UsuarioViewModel(application)
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.mensajes.first()
        }
        var termino = false

        viewModel.guardar(
            id = 0,
            nombre = "Ana Rojas",
            email = "ana@gmail.com",
            contrasena = "12345678",
            sucursales = listOf("Plaza Norte"),
            activo = true,
            alTerminar = { termino = true }
        )

        assertEquals("Usa un correo @rinconsur.cl", mensaje.await())
        coVerify(exactly = 0) { api.crearUsuario(any()) }
        assertFalse(termino)
    }

    @Test
    fun guardarSinSucursal_noCreaCuenta() = runTest(testDispatcher) {
        val viewModel = UsuarioViewModel(application)
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) {
            viewModel.mensajes.first()
        }
        var termino = false

        viewModel.guardar(
            id = 0,
            nombre = "Ana Rojas",
            email = "ana.rojas@rinconsur.cl",
            contrasena = "12345678",
            sucursales = emptyList(),
            activo = true,
            alTerminar = { termino = true }
        )

        assertEquals("Selecciona al menos una sucursal", mensaje.await())
        coVerify(exactly = 0) { api.crearUsuario(any()) }
        assertFalse(termino)
    }
}