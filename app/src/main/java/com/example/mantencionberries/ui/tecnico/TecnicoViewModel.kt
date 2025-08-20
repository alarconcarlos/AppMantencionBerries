package com.example.mantencionberries.ui.tecnico

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mantencionberries.dao.ReparacionDAO
import com.example.mantencionberries.model.Reparacion
import com.example.mantencionberries.model.Usuario
import kotlinx.coroutines.launch
import java.sql.Timestamp
import java.util.Calendar

// Wrapper para resultados de operación
sealed class OperacionReparacionResult {
    data class Success(val message: String) : OperacionReparacionResult()
    data class Error(val message: String) : OperacionReparacionResult()
}

class TecnicoViewModel(private val tecnico: Usuario) : ViewModel() {

    private val reparacionDAO = ReparacionDAO()

    private val _solicitudesTecnico = MutableLiveData<List<Reparacion>>()
    val solicitudesTecnico: LiveData<List<Reparacion>> = _solicitudesTecnico

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _operacionReparacionResult = MutableLiveData<OperacionReparacionResult?>()
    val operacionReparacionResult: LiveData<OperacionReparacionResult?> = _operacionReparacionResult

    init {
        cargarSolicitudesParaTecnico()
    }

    fun cargarSolicitudesParaTecnico() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // El técnico ve las que están "Iniciada" (estado 1) para tomarlas,
                // o las que están "Reparando" (estado 2) y están asignadas a él.
                // O podría ver todas las no finalizadas y decidir.
                // Por ahora, traigamos las que no están finalizadas y que o no tienen técnico asignado o están asignadas a él.

                // Opción A: Traer todas las no finalizadas. El técnico decide en la UI
                // val solicitudes = reparacionDAO.getSolicitudesFiltradas(estadosExcluir = listOf(3))

                // Opción B: Traer las iniciadas (para tomar) Y las que está reparando (asignadas a él)
                // Esto requeriría una lógica de consulta más compleja o dos llamadas y combinar.
                // Por simplicidad para empezar, traigamos todas las que no están finalizadas
                // y el técnico puede filtrarlas visualmente o en la UI de detalle.
                // O, mejor aún, las que están en estado 1 (Iniciada) O (estado 2 (Reparando) Y asignadas a él)
                // Esto es difícil con la función genérica getSolicitudesFiltradas sin modificarla para aceptar OR.
                // Por ahora, usaremos una lógica más simple:
                // Todas las que NO estén finalizadas (estado != 3) y que:
                // 1. No tengan técnico asignado (idtecnico IS NULL) -> para que pueda tomarla.
                // 2. O estén asignadas a él (idtecnico = tecnico.id).

                // Esto aún es complejo para la función getSolicitudesFiltradas.
                // Simplifiquemos aún más por ahora: El técnico ve TODAS las "Iniciada" (1) y "Reparando" (2).
                // La asignación se manejará cuando "inicie" una reparación.
                val solicitudesIniciadas = reparacionDAO.getSolicitudesFiltradas(estadosExcluir = listOf(2,3)) // Solo estado 1
                val solicitudesReparandoPorMi = reparacionDAO.getSolicitudesFiltradas(estadosExcluir = listOf(1,3), idTecnico = tecnico.id) // Solo estado 2 asignadas a mí

                _solicitudesTecnico.value = (solicitudesIniciadas + solicitudesReparandoPorMi).distinctBy { it.id }.sortedBy { it.fechasolicitud }

            } catch (e: Exception) {
                _error.value = "Error al cargar solicitudes del técnico: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun iniciarReparacion(reparacion: Reparacion) {
        viewModelScope.launch {
            if (reparacion.id == null) {
                _operacionReparacionResult.value = OperacionReparacionResult.Error("ID de reparación inválido.")
                return@launch
            }
            _isLoading.value = true
            try {
                reparacion.estadoreparacion = 2 // Cambiar estado a "Reparando"
                reparacion.idtecnico = tecnico.id
                reparacion.nombretecnico = tecnico.nombre
                reparacion.fechainicioreparacion = Timestamp(Calendar.getInstance().timeInMillis)
                // reparacion.horainicioreparacion = Time(Calendar.getInstance().timeInMillis) // Si la usas por separado

                val exito = reparacionDAO.updateReparacion(reparacion)
                if (exito) {
                    _operacionReparacionResult.value = OperacionReparacionResult.Success("Reparación ID ${reparacion.id} iniciada.")
                    cargarSolicitudesParaTecnico() // Recargar lista
                } else {
                    _operacionReparacionResult.value = OperacionReparacionResult.Error("No se pudo iniciar la reparación.")
                }
            } catch (e: Exception) {
                _operacionReparacionResult.value = OperacionReparacionResult.Error("Error al iniciar reparación: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun finalizarReparacion(reparacion: Reparacion, diagnostico: String, trabajosRealizados: String, comentarioFinal: String?) {
        viewModelScope.launch {
            if (reparacion.id == null) {
                _operacionReparacionResult.value = OperacionReparacionResult.Error("ID de reparación inválido.")
                return@launch
            }
            if (reparacion.idtecnico != tecnico.id || reparacion.estadoreparacion != 2) {
                _operacionReparacionResult.value = OperacionReparacionResult.Error("No puedes finalizar esta reparación.")
                return@launch
            }

            _isLoading.value = true
            try {
                reparacion.estadoreparacion = 3 // Cambiar estado a "Finalizada"
                //reparacion.diagnostico = diagnostico
                //reparacion.trabajosrealizados = trabajosRealizados
                reparacion.comentariofinalreparacion = comentarioFinal
                reparacion.fechafinreparacion = Timestamp(Calendar.getInstance().timeInMillis)
                // reparacion.horafinreparacion = Time(Calendar.getInstance().timeInMillis) // Si la usas por separado

                val exito = reparacionDAO.updateReparacion(reparacion)
                if (exito) {
                    _operacionReparacionResult.value = OperacionReparacionResult.Success("Reparación ID ${reparacion.id} finalizada.")
                    cargarSolicitudesParaTecnico() // Recargar lista
                } else {
                    _operacionReparacionResult.value = OperacionReparacionResult.Error("No se pudo finalizar la reparación.")
                }
            } catch (e: Exception) {
                _operacionReparacionResult.value = OperacionReparacionResult.Error("Error al finalizar reparación: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun errorMostrado() {
        _error.value = null
    }

    fun operacionResultadoMostrado() {
        _operacionReparacionResult.value = null
    }
}
