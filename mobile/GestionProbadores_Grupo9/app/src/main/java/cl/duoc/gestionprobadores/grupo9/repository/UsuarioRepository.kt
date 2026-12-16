package cl.duoc.gestionprobadores.grupo9.repository

import cl.duoc.gestionprobadores.grupo9.repository.data.UsuarioDao
import cl.duoc.gestionprobadores.grupo9.repository.models.Usuario
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import cl.duoc.gestionprobadores.grupo9.repository.remote.LoginRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.IOException

class UsuarioRepository(
    private val dao: UsuarioDao,
    private val api: ApiService
) {

    fun observarTodos(): Flow<List<Usuario>> =
        dao.observarTodos()

    suspend fun iniciarSesion(
        email: String,
        contrasena: String
    ): Usuario? {
        val usuarioRemoto = try {
            api.login(
                LoginRequest(
                    email = email.trim(),
                    contrasena = contrasena
                )
            )
        } catch (_: Exception) {
            return dao.iniciarSesion(email.trim(), contrasena)
        }

        val usuarioConClaveLocal = usuarioRemoto.copy(contrasena = contrasena)

        try {
            guardarLocal(usuarioConClaveLocal)
        } catch (_: Exception) {
            // Un fallo de la copia local no anula la autenticación remota exitosa.
        }

        return usuarioConClaveLocal
    }

    suspend fun buscarPorEmail(email: String): Usuario? {
        return try {
            val usuarioRemoto = api.obtenerUsuarios()
                .firstOrNull { it.email.equals(email.trim(), ignoreCase = true) }

            if (usuarioRemoto != null) {
                guardarLocal(usuarioRemoto)
            }

            usuarioRemoto
        } catch (_: Exception) {
            dao.buscarPorEmail(email.trim())
        }
    }

    suspend fun obtenerUsuarios(): List<Usuario> {
        return try {
            val usuariosRemotos = api.obtenerUsuarios()

            usuariosRemotos.forEach { usuario ->
                guardarLocal(usuario)
            }

            usuariosRemotos
        } catch (_: Exception) {
            dao.observarTodos().first()
        }
    }

    suspend fun crearUsuario(usuario: Usuario): Usuario {
        return try {
            val usuarioRemoto = api.crearUsuario(usuario)
            guardarLocal(usuarioRemoto)
            usuarioRemoto
        } catch (_: Exception) {
            val idGenerado = dao.insertar(usuario).toInt()
            usuario.copy(id = idGenerado)
        }
    }

    suspend fun actualizarUsuario(usuario: Usuario): Usuario {
        return try {
            val usuarioRemoto = api.actualizarUsuario(usuario.id, usuario)
            guardarLocal(usuarioRemoto)
            usuarioRemoto
        } catch (_: Exception) {
            dao.actualizar(usuario)
            usuario
        }
    }

    suspend fun eliminarUsuario(usuario: Usuario) {
        try {
            val respuesta = api.eliminarUsuario(usuario.id)

            if (!respuesta.isSuccessful) {
                throw IOException("No se pudo eliminar el usuario en el backend")
            }

            dao.eliminar(usuario)
        } catch (_: Exception) {
            dao.eliminar(usuario)
        }
    }

    private suspend fun guardarLocal(usuario: Usuario) {
        val usuarioExistente = dao.buscarPorId(usuario.id)

        if (usuarioExistente == null) {
            dao.insertar(usuario)
        } else {
            dao.actualizar(usuario)
        }
    }
}