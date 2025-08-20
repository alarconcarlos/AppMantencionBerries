package com.example.mantencionberries.repository // Crea un paquete 'repository'

import com.example.mantencionberries.dao.EquipoDAO
import com.example.mantencionberries.dao.FallaDAO
import com.example.mantencionberries.dao.ReparacionDAO
import com.example.mantencionberries.dao.UsuarioDAO
import com.example.mantencionberries.dao.EncPlanillaDAO // DAO para la base de datos bc_rpt
import com.example.mantencionberries.model.Equipo
import com.example.mantencionberries.model.Falla
import com.example.mantencionberries.model.Reparacion
import com.example.mantencionberries.model.Usuario
import com.example.mantencionberries.model.EncPlanilla
import java.sql.Date
import java.sql.Time

class AppRepository(
    private val usuarioDAO: UsuarioDAO,
    private val reparacionDAO: ReparacionDAO,
    private val equipoDAO: EquipoDAO,
    private val fallaDAO: FallaDAO,
    private val encPlanillaDAO: EncPlanillaDAO // Inyecta el DAO de EncPlanilla
) {

    // --- Funciones de Usuario ---
    suspend fun loginUsuario(user: String, pass: String): Usuario? {
        return usuarioDAO.getUsuario(user, pass)
    }

    // --- Funciones de Reparacion ---
    suspend fun crearSolicitudReparacion(reparacion: Reparacion): Long {
        return reparacionDAO.insertarSolicitudReparacion(reparacion)
    }

    suspend fun obtenerReparacionesPorEstado(estados: List<Int>): List<Reparacion> {
        return reparacionDAO.getReparacionesPorEstado(estados)
    }

    suspend fun iniciarReparacionTecnico(
        idReparacion: Int,
        comentarioInicial: String,
        codigoFalla: Int,
        nombreFalla: String,
        fechaInicio: Date,
        horaInicio: Time
    ): Boolean {
        return reparacionDAO.iniciarReparacionTecnico(
            idReparacion, comentarioInicial, codigoFalla, nombreFalla, fechaInicio, horaInicio
        )
    }

    suspend fun finalizarReparacionTecnico(
        idReparacion: Int,
        comentarioFinal: String,
        fechaFin: Date,
        horaFin: Time
    ): Boolean {
        return reparacionDAO.finalizarReparacionTecnico(
            idReparacion, comentarioFinal, fechaFin, horaFin
        )
    }

    suspend fun obtenerReparacionPorId(id: Int): Reparacion? {
        return reparacionDAO.getReparacionPorId(id)
    }


    // --- Funciones de Equipo ---
    suspend fun obtenerEquipoPorCodigo(codigoEquipo: Int): Equipo? {
        return equipoDAO.getEquipoPorCodigo(codigoEquipo)
    }

    suspend fun obtenerTodosLosEquipos(): List<Equipo> {
        return equipoDAO.getAllEquipos()
    }

    // --- Funciones de Falla ---
    suspend fun obtenerTodasLasFallas(): List<Falla> {
        return fallaDAO.getAllFallas()
    }

    // --- Funciones de EncPlanilla (de bc_rpt) ---
    suspend fun obtenerEncPlanillaPorId(idProceso: Int): EncPlanilla? {
        return encPlanillaDAO.getEncPlanillaPorId(idProceso)
    }
}
