package cl.duoc.gestionprobadores.grupo9

import cl.duoc.gestionprobadores.grupo9.repository.UsuarioRepository
import cl.duoc.gestionprobadores.grupo9.repository.data.UsuarioDao
import cl.duoc.gestionprobadores.grupo9.repository.models.Usuario
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class UsuarioRepositoryTest {

    private lateinit var dao: UsuarioDao
    private lateinit var api: ApiService
    private lateinit var repository: UsuarioRepository

    private val usuario = Usuario(
        id = 7,
        nombre = "Ana Rojas",
        email = "ana@rinconsur.cl",
        contrasena = "clave1234",
        sucursales = "Plaza Norte"
    )

    @Before
    fun preparar() {
        dao = mockk(relaxed = true)
        api = mockk()
        every { dao.observarTodos() } returns flowOf(emptyList())
        repository = UsuarioRepository(dao, api)
    }

    @Test
    fun observarTodos_entregaElFlujoLocal() = runTest {
        every { dao.observarTodos() } returns flowOf(listOf(usuario))

        assertEquals(listOf(usuario), repository.observarTodos().first())
    }

    @Test
    fun iniciarSesion_remotaRecortaEmailYGuardaUsuarioNuevo() = runTest {
        coEvery { api.login(any()) } returns usuario
        coEvery { dao.buscarPorId(usuario.id) } returns null

        val resultado = repository.iniciarSesion("  ANA@rinconsur.cl  ", "clave1234")

        assertEquals(usuario, resultado)
        coVerify(exactly = 1) {
            api.login(match {
                it.email == "ANA@rinconsur.cl" && it.contrasena == "clave1234"
            })
        }
        coVerify(exactly = 1) { dao.insertar(usuario) }
    }

    @Test
    fun iniciarSesion_sinRedConsultaRoom() = runTest {
        coEvery { api.login(any()) } throws IOException("Sin conexión")
        coEvery { dao.iniciarSesion("ana@rinconsur.cl", "clave1234") } returns usuario

        assertSame(usuario, repository.iniciarSesion(" ana@rinconsur.cl ", "clave1234"))
        coVerify(exactly = 1) { dao.iniciarSesion("ana@rinconsur.cl", "clave1234") }
    }

    @Test
    fun buscarPorEmail_ignoraMayusculasYActualizaUsuarioExistente() = runTest {
        coEvery { api.obtenerUsuarios() } returns listOf(usuario)
        coEvery { dao.buscarPorId(usuario.id) } returns usuario.copy(nombre = "Antiguo")

        assertSame(usuario, repository.buscarPorEmail(" ANA@RINCONSUR.CL "))
        coVerify(exactly = 1) { dao.actualizar(usuario) }
    }

    @Test
    fun buscarPorEmail_sinCoincidenciaNoGuarda() = runTest {
        coEvery { api.obtenerUsuarios() } returns listOf(usuario)

        assertNull(repository.buscarPorEmail("otro@rinconsur.cl"))
        coVerify(exactly = 0) { dao.insertar(any()) }
        coVerify(exactly = 0) { dao.actualizar(any()) }
    }

    @Test
    fun buscarPorEmail_sinRedConsultaRoomConEmailLimpio() = runTest {
        coEvery { api.obtenerUsuarios() } throws IOException("Sin conexión")
        coEvery { dao.buscarPorEmail("ana@rinconsur.cl") } returns usuario

        assertSame(usuario, repository.buscarPorEmail(" ana@rinconsur.cl "))
    }

    @Test
    fun obtenerUsuarios_remotosInsertaNuevosYActualizaExistentes() = runTest {
        val segundo = usuario.copy(id = 8, email = "otro@rinconsur.cl")
        coEvery { api.obtenerUsuarios() } returns listOf(usuario, segundo)
        coEvery { dao.buscarPorId(usuario.id) } returns null
        coEvery { dao.buscarPorId(segundo.id) } returns segundo.copy(nombre = "Anterior")

        assertEquals(listOf(usuario, segundo), repository.obtenerUsuarios())
        coVerify(exactly = 1) { dao.insertar(usuario) }
        coVerify(exactly = 1) { dao.actualizar(segundo) }
    }

    @Test
    fun obtenerUsuarios_sinRedDevuelveFlujoLocal() = runTest {
        coEvery { api.obtenerUsuarios() } throws IOException("Sin conexión")
        every { dao.observarTodos() } returns flowOf(listOf(usuario))

        assertEquals(listOf(usuario), repository.obtenerUsuarios())
    }

    @Test
    fun crearUsuario_remotoGuardaRespuestaEnRoom() = runTest {
        val nuevo = usuario.copy(id = 0)
        coEvery { api.crearUsuario(nuevo) } returns usuario
        coEvery { dao.buscarPorId(usuario.id) } returns null

        assertSame(usuario, repository.crearUsuario(nuevo))
        coVerify(exactly = 1) { dao.insertar(usuario) }
    }

    @Test
    fun crearUsuario_sinRedDevuelveIdLocal() = runTest {
        val nuevo = usuario.copy(id = 0)
        coEvery { api.crearUsuario(nuevo) } throws IOException("Sin conexión")
        coEvery { dao.insertar(nuevo) } returns 42L

        assertEquals(42, repository.crearUsuario(nuevo).id)
        coVerify(exactly = 1) { dao.insertar(nuevo) }
    }

    @Test
    fun actualizarUsuario_remotoActualizaRoom() = runTest {
        coEvery { api.actualizarUsuario(usuario.id, usuario) } returns usuario
        coEvery { dao.buscarPorId(usuario.id) } returns usuario.copy(nombre = "Anterior")

        assertSame(usuario, repository.actualizarUsuario(usuario))
        coVerify(exactly = 1) { dao.actualizar(usuario) }
    }

    @Test
    fun actualizarUsuario_sinRedActualizaRoom() = runTest {
        coEvery { api.actualizarUsuario(usuario.id, usuario) } throws IOException("Sin conexión")

        assertSame(usuario, repository.actualizarUsuario(usuario))
        coVerify(exactly = 1) { dao.actualizar(usuario) }
    }

    @Test
    fun eliminarUsuario_remotoExitosoEliminaEnRoom() = runTest {
        coEvery { api.eliminarUsuario(usuario.id) } returns Response.success(Unit)

        repository.eliminarUsuario(usuario)

        coVerify(exactly = 1) { dao.eliminar(usuario) }
    }

    @Test
    fun eliminarUsuario_sinRedEliminaEnRoom() = runTest {
        coEvery { api.eliminarUsuario(usuario.id) } throws IOException("Sin conexión")

        repository.eliminarUsuario(usuario)

        coVerify(exactly = 1) { dao.eliminar(usuario) }
    }
}
