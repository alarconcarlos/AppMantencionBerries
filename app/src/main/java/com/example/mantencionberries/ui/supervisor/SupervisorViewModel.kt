package com.example.mantencionberries.ui.supervisor

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mantencionberries.dao.EncPlanillaDAO
import com.example.mantencionberries.dao.EquipoDAO
import com.example.mantencionberries.dao.ReparacionDAO
import com.example.mantencionberries.model.EncPlanilla
import com.example.mantencionberries.model.Equipo
import com.example.mantencionberries.model.Reparacion
import com.example.mantencionberries.model.Usuario
import kotlinx.coroutines.launch


sealed class CreacionSolicitudResult {
    data class Success(val message: String, val idReparacion: Long) : CreacionSolicitudResult()
    data class Error(val message: String) : CreacionSolicitudResult()
}

class SupervisorViewModel(private val supervisor: Usuario) : ViewModel() {

    private val reparacionDAO = ReparacionDAO()

    private val _solicitudesEnProceso = MutableLiveData<List<Reparacion>>()
    val solicitudesEnProceso: LiveData<List<Reparacion>> = _solicitudesEnProceso

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _creacionSolicitudResult = MutableLiveData<CreacionSolicitudResult?>()
    val creacionSolicitudResult: LiveData<CreacionSolicitudResult?> = _creacionSolicitudResult

    private val encPlanillaDAO = EncPlanillaDAO() 
    private val equipoDAO = EquipoDAO()           

    
    private val _infoPlanilla = MutableLiveData<EncPlanilla?>() 
    val infoPlanilla: LiveData<EncPlanilla?> = _infoPlanilla

    
    private val _codigosEquipos = MutableLiveData<List<String>>() 
    val codigosEquipos: LiveData<List<String>> = _codigosEquipos

    
    private val _equipoSeleccionado = MutableLiveData<Equipo?>() 
    val equipoSeleccionado: LiveData<Equipo?> = _equipoSeleccionado


    init {
        cargarSolicitudesEnProceso()
    }

    fun cargarSolicitudesEnProceso() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                
                val solicitudes = reparacionDAO.getSolicitudesFiltradas(
                    estadosExcluir = listOf(3), 
                    idSupervisor = supervisor.id 
                )
                _solicitudesEnProceso.value = solicitudes
            } catch (e: Exception) {
                _error.value = "Error al cargar solicitudes: ${e.message}"
                _solicitudesEnProceso.value = emptyList() 
            } finally {
                _isLoading.value = false
            }
        }
    }

    
    fun crearNuevaSolicitud(nuevaReparacion: Reparacion) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val idGenerado = reparacionDAO.insertarSolicitudReparacion(nuevaReparacion)
                if (idGenerado != -1L) {
                    _creacionSolicitudResult.value = CreacionSolicitudResult.Success("Solicitud creada con ID: $idGenerado", idGenerado)
                    cargarSolicitudesEnProceso() 
                } else {
                    _creacionSolicitudResult.value = CreacionSolicitudResult.Error("No se pudo crear la solicitud.")
                }
            } catch (e: Exception) {
                _creacionSolicitudResult.value = CreacionSolicitudResult.Error("Error al crear solicitud: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun buscarInfoPlanilla(idProceso: Int) {
        viewModelScope.launch {
            
            try {
                val planilla = encPlanillaDAO.getEncPlanillaPorId(idProceso) 
                _infoPlanilla.value = planilla
            } catch (e: Exception) {
                _error.value = "Error al buscar información del proceso: ${e.message}"
                _infoPlanilla.value = null 
            } finally {
                
            }
        }
    }

    fun cargarCodigosDeEquipos() {
        viewModelScope.launch {
            try {
                val equipos = equipoDAO.getAllEquipos() 
                
                _codigosEquipos.value = equipos.mapNotNull { it.codigoequipo?.toString() } 
                
            } catch (e: Exception) {
                _error.value = "Error al cargar códigos de equipos: ${e.message}"
            }
        }
    }

    
    fun seleccionarEquipoPorCodigo(codigo: String) {
        viewModelScope.launch {
            val codigoInt = codigo.toIntOrNull() 
            if (codigoInt == null) {
                _error.value = "Código de equipo inválido: $codigo"
                _equipoSeleccionado.value = null
                return@launch
            }
            try {
                
                val equipo = equipoDAO.getEquipoPorCodigo(codigoInt)
                _equipoSeleccionado.value = equipo
                if (equipo == null) {
                    _error.value = "Equipo no encontrado para el código: $codigoInt"
                }
            } catch (e: Exception) {
                _error.value = "Error al seleccionar equipo: ${e.message}"
                _equipoSeleccionado.value = null
            }
        }
    }


    fun getSupervisor(): Usuario {
        return supervisor
    }
    fun errorMostrado() {
        _error.value = null
    }

    fun creacionResultadoMostrado() {
        _creacionSolicitudResult.value = null
    }
}
