package cl.duoc.gestionprobadores.grupo9

import android.app.Application
import cl.duoc.gestionprobadores.grupo9.repository.data.AppDatabase
import cl.duoc.gestionprobadores.grupo9.repository.data.UsuarioDao
import cl.duoc.gestionprobadores.grupo9.repository.models.Usuario
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import cl.duoc.gestionprobadores.grupo9.repository.remote.RetrofitInstance
import cl.duoc.gestionprobadores.grupo9.viewmodels.UsuarioViewModel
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelCoberturaTest {
    private lateinit var app: Application
    private lateinit var db: AppDatabase
    private lateinit var dao: UsuarioDao
    private lateinit var api: ApiService

    @Before
    fun preparar() {
        // El ViewModel trabaja también en Dispatchers.IO; no usamos un reloj virtual.
        Dispatchers.setMain(Dispatchers.Unconfined)
        app = mockk(relaxed = true)
        db = mockk(relaxed = true)
        dao = mockk(relaxed = true)
        api = mockk(relaxed = true)
        mockkObject(AppDatabase.Companion, RetrofitInstance)
        every { AppDatabase.obtener(app) } returns db
        every { db.usuarioDao() } returns dao
        every { RetrofitInstance.api } returns api
        every { dao.observarTodos() } returns flowOf(emptyList())
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun guardarCuentaNuevaNormalizaDatosYConfirma() = runBlocking {
        val esperado = Usuario(
            nombre = "Ana Rojas", email = "ana@rinconsur.cl",
            contrasena = "12345678", sucursales = "Centro|Norte"
        )
        coEvery { api.crearUsuario(esperado) } returns esperado
        val vm = UsuarioViewModel(app)
        val termino = CompletableDeferred<Unit>()
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) { vm.mensajes.first() }

        vm.guardar(
            0, " Ana Rojas ", " ANA@rinconsur.cl ", "12345678",
            listOf("Centro", "Norte"), true
        ) { termino.complete(Unit) }

        assertEquals("Cuenta creada", withTimeout(10_000) { mensaje.await() })
        coVerify(exactly = 1) { api.crearUsuario(esperado) }
        withTimeout(10_000) { termino.await() }
    }

    @Test
    fun guardarCuentaExistenteActualizaEnLugarDeCrear() = runBlocking {
        val esperado = Usuario(
            id = 7, nombre = "Ana Rojas", email = "ana@rinconsur.cl",
            contrasena = "12345678", sucursales = "Centro", activo = false
        )
        coEvery { api.actualizarUsuario(7, esperado) } returns esperado
        val vm = UsuarioViewModel(app)
        val termino = CompletableDeferred<Unit>()
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) { vm.mensajes.first() }

        vm.guardar(
            7, "Ana Rojas", "ana@rinconsur.cl", "12345678",
            listOf("Centro"), false
        ) { termino.complete(Unit) }

        assertEquals("Cambios guardados", withTimeout(10_000) { mensaje.await() })
        coVerify(exactly = 1) { api.actualizarUsuario(7, esperado) }
        coVerify(exactly = 0) { api.crearUsuario(any()) }
        withTimeout(10_000) { termino.await() }
    }

    @Test
    fun buscarUsuarioDevuelveElIdSolicitado() = runBlocking {
        val ana = Usuario(
            id = 7, nombre = "Ana Rojas", email = "ana@rinconsur.cl",
            contrasena = "12345678", sucursales = "Centro"
        )
        val nico = Usuario(
            id = 8, nombre = "Nicolás Rojas", email = "nico@rinconsur.cl",
            contrasena = "12345678", sucursales = "Norte"
        )
        coEvery { api.obtenerUsuarios() } returns listOf(ana, nico)
        val vm = UsuarioViewModel(app)

        assertEquals(nico, withTimeout(10_000) { vm.buscar(8) })
        coVerify(exactly = 1) { api.obtenerUsuarios() }
    }

    @Test
    fun cambiarEstadoDesactivaCuentaActiva() = runBlocking {
        val usuario = Usuario(
            id = 7, nombre = "Ana Rojas", email = "ana@rinconsur.cl",
            contrasena = "12345678", sucursales = "Centro"
        )
        val llamada = CompletableDeferred<Usuario>()
        coEvery { api.actualizarUsuario(7, any()) } coAnswers {
            val actualizado = secondArg<Usuario>()
            llamada.complete(actualizado)
            actualizado
        }
        val vm = UsuarioViewModel(app)

        vm.cambiarEstado(usuario)

        val enviado = withTimeout(10_000) { llamada.await() }
        assertEquals(usuario.id, enviado.id)
        assertFalse(enviado.activo)
    }

    @Test
    fun eliminarCuentaBorraEnRoomYConfirma() = runBlocking {
        val usuario = Usuario(
            id = 7, nombre = "Ana Rojas", email = "ana@rinconsur.cl",
            contrasena = "12345678", sucursales = "Centro"
        )
        coEvery { api.eliminarUsuario(7) } returns Response.success(Unit)
        val vm = UsuarioViewModel(app)
        val mensaje = async(start = CoroutineStart.UNDISPATCHED) { vm.mensajes.first() }

        vm.eliminar(usuario)

        assertEquals("Cuenta eliminada", withTimeout(10_000) { mensaje.await() })
        coVerify(exactly = 1) { dao.eliminar(usuario) }
    }
}