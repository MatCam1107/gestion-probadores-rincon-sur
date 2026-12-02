package cl.duoc.gestionprobadores.grupo9.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.gestionprobadores.grupo9.repository.remote.ExternalRetrofitInstance
import cl.duoc.gestionprobadores.grupo9.repository.remote.PublicacionExterna
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExternalApiUiState(
    val publicaciones: List<PublicacionExterna> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

class ExternalApiViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ExternalApiUiState())
    val uiState: StateFlow<ExternalApiUiState> = _uiState.asStateFlow()

    fun cargarPublicaciones() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = ExternalApiUiState(cargando = true)

            try {
                val publicaciones =
                    ExternalRetrofitInstance.api.obtenerPublicaciones()

                _uiState.value = ExternalApiUiState(
                    publicaciones = publicaciones
                )
            } catch (exception: Exception) {
                _uiState.value = ExternalApiUiState(
                    error = "No se pudieron cargar las publicaciones"
                )
            }
        }
    }
}