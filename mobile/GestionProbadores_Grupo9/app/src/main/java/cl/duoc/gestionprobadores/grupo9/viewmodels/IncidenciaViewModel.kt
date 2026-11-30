package cl.duoc.gestionprobadores.grupo9.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
    private val dao = bd.incidenciaDao()
    private val probadorDao = bd.probadorDao()

    val incidencias: StateFlow<List<Incidencia>> = dao.observarTodas()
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
            // El acceso a la base de datos va al hilo de entrada/salida; el mensaje y
            // alTerminar (que navega) siguen en el hilo principal.
            withContext(Dispatchers.IO) {
                dao.insertar(
                    Incidencia(
                        probadorId = probadorId,
                        tipo = tipo,
                        descripcion = descripcion.trim(),
                        cantidadFaltante = if (tipo == Incidencia.PRENDAS_FALTANTES) cantidadFaltante else 0,
                        fotoUri = fotoUri, // URI de la foto tomada con la cámara
                        reportadaPor = colaborador
                    )
                )
                // Regla de negocio: si el probador no tiene un cliente adentro, queda en Revisar.
                val probador = probadorDao.buscarPorId(probadorId)
                if (probador != null && probador.horaInicio == null) {
                    probadorDao.actualizar(probador.copy(estado = EstadoProbador.REVISAR))
                }
            }
            _mensajes.emit("✅ Incidencia guardada. Puedes verla en la pestaña Incidencias.")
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
                val incidencia = dao.buscarPorId(id) ?: return@withContext false
                dao.actualizar(incidencia.copy(descripcion = nuevaDescripcion.trim()))
                true
            }
            if (!actualizada) return@launch
            _mensajes.emit("Incidencia actualizada")
            alTerminar()
        }
    }

    fun eliminar(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val incidencia = dao.buscarPorId(id) ?: return@launch
            dao.eliminar(incidencia)
            if (!incidencia.resuelta) {
                val quedan = incidencias.value.any { it.probadorId == incidencia.probadorId && !it.resuelta && it.id != id }
                val probador = probadorDao.buscarPorId(incidencia.probadorId)
                if (!quedan && probador != null && probador.horaInicio == null && probador.estado == EstadoProbador.REVISAR) {
                    probadorDao.actualizar(probador.copy(estado = EstadoProbador.LIBRE))
                }
            }
            _mensajes.emit("Incidencia eliminada")
        }
    }

    fun resolver(id: Int, colaborador: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val incidencia = dao.buscarPorId(id) ?: return@launch
            dao.actualizar(
                incidencia.copy(
                    resuelta = true,
                    resueltaPor = colaborador,
                    fechaResolucion = System.currentTimeMillis()
                )
            )
            val quedan = incidencias.value.any { it.probadorId == incidencia.probadorId && !it.resuelta && it.id != id }
            val probador = probadorDao.buscarPorId(incidencia.probadorId)
            if (!quedan && probador != null && probador.horaInicio == null && probador.estado == EstadoProbador.REVISAR) {
                probadorDao.actualizar(probador.copy(estado = EstadoProbador.LIBRE))
            }
            _mensajes.emit("Incidencia resuelta")
        }
    }
}
