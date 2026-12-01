package cl.duoc.gestionprobadores.grupo9.repository

import cl.duoc.gestionprobadores.grupo9.repository.data.IncidenciaDao
import cl.duoc.gestionprobadores.grupo9.repository.data.ProbadorDao
import cl.duoc.gestionprobadores.grupo9.repository.data.UsoProbadorDao
import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import cl.duoc.gestionprobadores.grupo9.repository.models.Probador
import cl.duoc.gestionprobadores.grupo9.repository.models.UsoProbador
import cl.duoc.gestionprobadores.grupo9.repository.remote.ApiService
import cl.duoc.gestionprobadores.grupo9.repository.remote.RetrofitInstance
import kotlinx.coroutines.flow.Flow

class ProbadorRepository(
    private val probadorDao: ProbadorDao,
    private val usoDao: UsoProbadorDao,
    private val incidenciaDao: IncidenciaDao,
    private val api: ApiService = RetrofitInstance.api
) {
    val probadores: Flow<List<Probador>> = probadorDao.observarTodos()
    val usos: Flow<List<UsoProbador>> = usoDao.observarTodos()
    val incidencias: Flow<List<Incidencia>> = incidenciaDao.observarTodas()

    suspend fun sincronizarProbadores(): Boolean {
        return try {
            val remotos = api.obtenerProbadores()
            remotos.forEach { probadorDao.actualizar(it) }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun buscarProbador(id: Int): Probador? = probadorDao.buscarPorId(id)

    suspend fun actualizarProbador(probador: Probador): Boolean {
        probadorDao.actualizar(probador)
        return try {
            api.actualizarProbador(probador.id, probador)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun registrarUso(uso: UsoProbador): Boolean {
        usoDao.insertar(uso)
        return try {
            api.crearUso(uso)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun limpiarHistorial(idsProbadores: List<Int>): Boolean {
        usoDao.eliminarDeProbadores(idsProbadores)
        return try {
            api.eliminarUsosDeProbadores(idsProbadores)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun buscarIncidencia(id: Int): Incidencia? = incidenciaDao.buscarPorId(id)

    suspend fun crearIncidencia(incidencia: Incidencia): Boolean {
        incidenciaDao.insertar(incidencia)
        return try {
            api.crearIncidencia(incidencia)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun actualizarIncidencia(incidencia: Incidencia): Boolean {
        incidenciaDao.actualizar(incidencia)
        return try {
            api.actualizarIncidencia(incidencia.id, incidencia)
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun eliminarIncidencia(incidencia: Incidencia): Boolean {
        incidenciaDao.eliminar(incidencia)
        return try {
            api.eliminarIncidencia(incidencia.id)
            true
        } catch (_: Exception) {
            false
        }
    }
}