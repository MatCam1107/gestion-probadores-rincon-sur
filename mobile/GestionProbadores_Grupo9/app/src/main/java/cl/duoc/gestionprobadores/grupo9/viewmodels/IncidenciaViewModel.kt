package cl.duoc.gestionprobadores.grupo9.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gestionprobadores.grupo9.repository.ProbadorRepository
import cl.duoc.gestionprobadores.grupo9.repository.data.AppDatabase
import cl.duoc.gestionprobadores.grupo9.repository.models.EstadoProbador
import cl.duoc.gestionprobadores.grupo9.repository.models.Incidencia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class IncidenciaViewModel(application: Application) : AndroidViewModel(application) {
    private val bd = AppDatabase.obtener(application)
    private val repository = ProbadorRepository(
        probadorDao = bd.probadorDao(),
        usoDao = bd.usoProbadorDao(),
        incidenciaDao = bd.incidenciaDao()
    )

    val incidencias: StateFlow<List<Incidencia>> = repository.incidencias
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _mensajes = MutableSharedFlow<String>()
    val mensajes = _mensajes.asSharedFlow()

    fun guardar(
        probadorId: Int,
        tipo: String,
        descripcion: String,
        cantidadFaltante: Int,
        fotoUri: String?,
        colaborador: String,
        alTerminar: () -> Unit
    ) {
        val error = Validaciones.errorDescripcion(descripcion)
        if (error != null) {
            viewModelScope.launch { _mensajes.emit(error) }
            return
        }
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.crearIncidencia(
                    Incidencia(
                        probadorId = probadorId,
                        tipo = tipo,
                        descripcion = descripcion.trim(),
                        cantidadFaltante = if (tipo == Incidencia.PRENDAS_FALTANTES) cantidadFaltante else 0,
                        fotoUri = fotoUri,
                        reportadaPor = colaborador
                    )
                )
                val probador = repository.buscarProbador(probadorId)
                if (probador != null && probador.horaInicio == null) {
                    repository.actualizarProbador(probador.copy(estado = EstadoProbador.REVISAR))
                }
            }
            _mensajes.emit("Incidencia guardada. Puedes verla en la pestaña Incidencias.")
            alTerminar()
        }
    }

    fun editar(id: Int, nuevaDescripcion: String, alTerminar: () -> Unit = {}) {
        val error = Validaciones.errorDescripcion(nuevaDescripcion)
        if (error != null) {
            viewModelScope.launch { _mensajes.emit(error) }
            return
        }
        viewModelScope.launch {
            val actualizada = withContext(Dispatchers.IO) {
                val incidencia = repository.buscarIncidencia(id) ?: return@withContext false
                repository.actualizarIncidencia(incidencia.copy(descripcion = nuevaDescripcion.trim()))
                true
            }
            if (!actualizada) return@launch
            _mensajes.emit("Incidencia actualizada")
            alTerminar()
        }
    }

    fun eliminar(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val incidencia = repository.buscarIncidencia(id) ?: return@launch
            repository.eliminarIncidencia(incidencia)
            if (!incidencia.resuelta) {
                val quedan = incidencias.value.any {
                    it.probadorId == incidencia.probadorId && !it.resuelta && it.id != id
                }
                val probador = repository.buscarProbador(incidencia.probadorId)
                if (!quedan && probador != null && probador.horaInicio == null && probador.estado == EstadoProbador.REVISAR) {
                    repository.actualizarProbador(probador.copy(estado = EstadoProbador.LIBRE))
                }
            }
            _mensajes.emit("Incidencia eliminada")
        }
    }

    fun resolver(id: Int, colaborador: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val incidencia = repository.buscarIncidencia(id) ?: return@launch
            repository.actualizarIncidencia(
                incidencia.copy(
                    resuelta = true,
                    resueltaPor = colaborador,
                    fechaResolucion = System.currentTimeMillis()
                )
            )
            val quedan = incidencias.value.any {
                it.probadorId == incidencia.probadorId && !it.resuelta && it.id != id
            }
            val probador = repository.buscarProbador(incidencia.probadorId)
            if (!quedan && probador != null && probador.horaInicio == null && probador.estado == EstadoProbador.REVISAR) {
                repository.actualizarProbador(probador.copy(estado = EstadoProbador.LIBRE))
            }
            _mensajes.emit("Incidencia resuelta")
        }
    }
}