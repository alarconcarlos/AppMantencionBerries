package com.example.mantencionberries.dao

import com.example.mantencionberries.MySqlConexion
import com.example.mantencionberries.model.Reparacion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.SQLException
import java.sql.Statement
import java.sql.Types

class ReparacionDAO {

    
    suspend fun insertarSolicitudReparacion(reparacion: Reparacion): Long = withContext(Dispatchers.IO) {
        var generatedId: Long = -1
        var connection: java.sql.Connection? = null
        var preparedStatement: java.sql.PreparedStatement? = null

        try {
            connection = MySqlConexion.getConexion()
            
            val sql = """
                INSERT INTO reparaciones (
                    idsupervisor, nombresupervisor, idproceso, tipoproceso, sala,
                    detencionproceso, descripcionfalla, fechasolicitud, horasolicitud,
                    estadoreparacion, codigoequipo, nombreequipo, comentarioinicialreparacion
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """.trimIndent()
            preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)

            preparedStatement.setInt(1, reparacion.idsupervisor ?: 0) 
            preparedStatement.setString(2, reparacion.nombresupervisor)
            preparedStatement.setInt(3, reparacion.idproceso ?: 0)
            preparedStatement.setString(4, reparacion.tipoproceso)
            preparedStatement.setString(5, reparacion.sala)
            reparacion.detencionproceso?.let { preparedStatement.setInt(6, it) } ?: preparedStatement.setNull(6, Types.INTEGER)
            preparedStatement.setString(7, reparacion.descripcionfalla)
            preparedStatement.setDate(8, reparacion.fechasolicitud)
            preparedStatement.setTime(9, reparacion.horasolicitud)
            preparedStatement.setInt(10, reparacion.estadoreparacion ?: 1) 
            reparacion.codigoequipo?.let { preparedStatement.setInt(11, it) } ?: preparedStatement.setNull(11, Types.INTEGER)
            preparedStatement.setString(12, reparacion.nombreequipo)
            preparedStatement.setString(13, reparacion.comentarioinicialreparacion) 

            val affectedRows = preparedStatement.executeUpdate()

            if (affectedRows > 0) {
                val rs = preparedStatement.generatedKeys
                if (rs.next()) {
                    generatedId = rs.getLong(1)
                }
                rs.close()
            }

        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            preparedStatement?.close()
            connection?.close()
        }
        generatedId
    }

    


    suspend fun getSolicitudesFiltradas(estadosExcluir: List<Int>? = null, idSupervisor: Int? = null, idTecnico: Int? = null): List<Reparacion> = withContext(Dispatchers.IO) {
        val listaReparaciones = mutableListOf<Reparacion>()
        var connection: java.sql.Connection? = null
        var preparedStatement: java.sql.PreparedStatement? = null
        var resultSet: java.sql.ResultSet? = null

        try {
            connection = MySqlConexion.getConexion()
            var sql = "SELECT * FROM reparaciones"
            val condiciones = mutableListOf<String>()
            val parametros = mutableListOf<Any>()

            estadosExcluir?.let {
                if (it.isNotEmpty()) {
                    
                    val placeholders = it.joinToString(separator = ",") { "?" }
                    condiciones.add("estadoreparacion NOT IN ($placeholders)")
                    parametros.addAll(it)
                }
            }

            idSupervisor?.let {
                condiciones.add("idsupervisor = ?")
                parametros.add(it)
            }

            idTecnico?.let {
                condiciones.add("idtecnico = ?") 
                parametros.add(it)
            }

            if (condiciones.isNotEmpty()) {
                sql += " WHERE " + condiciones.joinToString(" AND ")
            }
            sql += " ORDER BY fechasolicitud DESC, horasolicitud DESC" 

            preparedStatement = connection.prepareStatement(sql)

            
            var paramIndex = 1
            parametros.forEach { param ->
                when (param) {
                    is Int -> preparedStatement.setInt(paramIndex++, param)
                    is String -> preparedStatement.setString(paramIndex++, param)
                    
                }
            }

            resultSet = preparedStatement.executeQuery()

            while (resultSet.next()) {
                val reparacion = Reparacion(
                    id = resultSet.getLong("id"),
                    idsupervisor = resultSet.getInt("idsupervisor"),
                    nombresupervisor = resultSet.getString("nombresupervisor"),
                    idproceso = resultSet.getInt("idproceso"),
                    tipoproceso = resultSet.getString("tipoproceso"),
                    sala = resultSet.getString("sala"),
                    detencionproceso = resultSet.getInt("detencionproceso"),
                    descripcionfalla = resultSet.getString("descripcionfalla"),
                    fechasolicitud = resultSet.getDate("fechasolicitud"),
                    horasolicitud = resultSet.getTime("horasolicitud"),
                    estadoreparacion = resultSet.getInt("estadoreparacion"),
                    codigoequipo = resultSet.getInt("codigoequipo"),
                    nombreequipo = resultSet.getString("nombreequipo"),
                    comentarioinicialreparacion = resultSet.getString("comentarioinicialreparacion"),
                    
                    idtecnico = resultSet.getInt("idtecnico").let { if(resultSet.wasNull()) null else it },
                    nombretecnico = resultSet.getString("nombretecnico"),
                    fechainicioreparacion = resultSet.getTimestamp("fechainicioreparacion"),
                    horainicioreparacion = resultSet.getTime("horainicioreparacion"),
                    fechafinreparacion = resultSet.getTimestamp("fechafinreparacion"),
                    horafinreparacion = resultSet.getTime("horafinreparacion"),
                    
                    
                    comentariofinalreparacion = resultSet.getString("comentariofinalreparacion")
                )
                listaReparaciones.add(reparacion)
            }

        } catch (e: SQLException) {
            e.printStackTrace()
            
        } finally {
            resultSet?.close()
            preparedStatement?.close()
            connection?.close()
        }
        listaReparaciones
    }

    suspend fun updateReparacion(reparacion: Reparacion): Boolean = withContext(Dispatchers.IO) {
        var connection: java.sql.Connection? = null
        var preparedStatement: java.sql.PreparedStatement? = null
        var exito = false
        try {
            connection = MySqlConexion.getConexion()
            
            val sql = """
            UPDATE reparaciones SET
                idsupervisor = ?, nombresupervisor = ?, idproceso = ?, tipoproceso = ?, sala = ?,
                detencionproceso = ?, descripcionfalla = ?, fechasolicitud = ?, horasolicitud = ?,
                estadoreparacion = ?, codigoequipo = ?, nombreequipo = ?, comentarioinicialreparacion = ?,
                idtecnico = ?, nombretecnico = ?, fechainicioreparacion = ?, horainicioreparacion = ?,
                fechafinreparacion = ?, horafinreparacion = ?, diagnostico = ?, trabajosrealizados = ?,
                comentariofinalreparacion = ?
            WHERE id = ?
        """.trimIndent()
            preparedStatement = connection.prepareStatement(sql)

            preparedStatement.setInt(1, reparacion.idsupervisor ?: 0)
            preparedStatement.setString(2, reparacion.nombresupervisor)
            preparedStatement.setInt(3, reparacion.idproceso ?: 0)
            preparedStatement.setString(4, reparacion.tipoproceso)
            preparedStatement.setString(5, reparacion.sala)
            reparacion.detencionproceso?.let { preparedStatement.setInt(6, it) } ?: preparedStatement.setNull(6, java.sql.Types.INTEGER)
            preparedStatement.setString(7, reparacion.descripcionfalla)
            if (reparacion.fechasolicitud != null) {
                preparedStatement.setDate(8, reparacion.fechasolicitud)
            } else {
                preparedStatement.setNull(8, java.sql.Types.DATE)
            }
            if (reparacion.horasolicitud != null) {
                preparedStatement.setTime(9, reparacion.horasolicitud)
            } else {
                preparedStatement.setNull(9, java.sql.Types.TIME)
            }
            preparedStatement.setInt(10, reparacion.estadoreparacion ?: 1) 
            reparacion.codigoequipo?.let { preparedStatement.setInt(11, it) } ?: preparedStatement.setNull(11, java.sql.Types.INTEGER)
            preparedStatement.setString(12, reparacion.nombreequipo)
            preparedStatement.setString(13, reparacion.comentarioinicialreparacion)

            
            reparacion.idtecnico?.let { preparedStatement.setInt(14, it) } ?: preparedStatement.setNull(14, java.sql.Types.INTEGER)
            preparedStatement.setString(15, reparacion.nombretecnico)
            reparacion.fechainicioreparacion?.let { preparedStatement.setTimestamp(16, it) } ?: preparedStatement.setNull(16, java.sql.Types.TIMESTAMP)
            reparacion.horainicioreparacion?.let { preparedStatement.setTime(17, it) } ?: preparedStatement.setNull(17, java.sql.Types.TIME)
            reparacion.fechafinreparacion?.let { preparedStatement.setTimestamp(18, it) } ?: preparedStatement.setNull(18, java.sql.Types.TIMESTAMP)
            reparacion.horafinreparacion?.let { preparedStatement.setTime(19, it) } ?: preparedStatement.setNull(19, java.sql.Types.TIME)
            
            
            preparedStatement.setString(22, reparacion.comentariofinalreparacion)

            preparedStatement.setLong(23, reparacion.id ?: -1) 

            val affectedRows = preparedStatement.executeUpdate()
            exito = affectedRows > 0

        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            preparedStatement?.close()
            connection?.close()
        }
        exito
    }


    
    suspend fun getReparacionesPorEstado(estados: List<Int>): List<Reparacion> = withContext(Dispatchers.IO) {
        val reparaciones = mutableListOf<Reparacion>()
        var connection: java.sql.Connection? = null
        var preparedStatement: java.sql.PreparedStatement? = null
        var resultSet: java.sql.ResultSet? = null

        if (estados.isEmpty()) return@withContext reparaciones 

        try {
            connection = MySqlConexion.getConexion()
            
            val placeholders = estados.joinToString(separator = ",", prefix = "(", postfix = ")") { "?" }
            val sql = "SELECT * FROM reparaciones WHERE estadoreparacion IN $placeholders ORDER BY fechasolicitud DESC, horasolicitud DESC"
            preparedStatement = connection.prepareStatement(sql)

            estados.forEachIndexed { index, estado ->
                preparedStatement.setInt(index + 1, estado)
            }

            resultSet = preparedStatement.executeQuery()

            while (resultSet.next()) {
                reparaciones.add(
                    Reparacion(
                        id = resultSet.getInt("id").toLong(), 
                        idsupervisor = resultSet.getInt("idsupervisor").let { val v = it; if(resultSet.wasNull()) null else v },
                        nombresupervisor = resultSet.getString("nombresupervisor"),
                        idproceso = resultSet.getInt("idproceso").let { val v = it; if(resultSet.wasNull()) null else v },
                        tipoproceso = resultSet.getString("tipoproceso"),
                        sala = resultSet.getString("sala"),
                        detencionproceso = resultSet.getInt("detencionproceso").let { val v = it; if(resultSet.wasNull()) null else v },
                        descripcionfalla = resultSet.getString("descripcionfalla"),
                        fechasolicitud = resultSet.getDate("fechasolicitud"),
                        horasolicitud = resultSet.getTime("horasolicitud"),
                        estadoreparacion = resultSet.getInt("estadoreparacion").let { val v = it; if(resultSet.wasNull()) null else v },
                        codigoequipo = resultSet.getInt("codigoequipo").let { val v = it; if(resultSet.wasNull()) null else v },
                        nombreequipo = resultSet.getString("nombreequipo"),
                        idtecnico = resultSet.getInt("idtecnico").let { val v = it; if(resultSet.wasNull()) null else v },
                        nombretecnico = resultSet.getString("nombretecnico"),
                        comentarioinicialreparacion = resultSet.getString("comentarioinicialreparacion"),
                        fechainicioreparacion = resultSet.getTimestamp("fechainicioreparacion"),
                        horainicioreparacion = resultSet.getTime("horainicioreparacion"),
                        codigofalla = resultSet.getInt("codigofalla").let { val v = it; if(resultSet.wasNull()) null else v },
                        nombrefalla = resultSet.getString("nombrefalla"),
                        comentariofinalreparacion = resultSet.getString("comentariofinalreparacion"),
                        fechafinreparacion = resultSet.getTimestamp("fechafinreparacion"),
                        horafinreparacion = resultSet.getTime("horafinreparacion"),
                        tiemporespuesta = resultSet.getString("tiemporespuesta"),
                        tiemporeparacion = resultSet.getString("tiemporeparacion")
                    )
                )
            }

        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            resultSet?.close()
            preparedStatement?.close()
            connection?.close()
        }
        reparaciones
    }

    
    suspend fun iniciarReparacionTecnico(
        idReparacion: Int,
        comentarioInicial: String,
        codigoFalla: Int,
        nombreFalla: String,
        fechaInicio: java.sql.Date,
        horaInicio: java.sql.Time
    ): Boolean = withContext(Dispatchers.IO) {
        var success = false
        var connection: java.sql.Connection? = null
        var preparedStatement: java.sql.PreparedStatement? = null

        try {
            connection = MySqlConexion.getConexion()
            val sql = """
                UPDATE reparaciones SET
                comentarioinicialreparacion = ?,
                fechainicioreparacion = ?,
                horainicioreparacion = ?,
                codigofalla = ?,
                nombrefalla = ?,
                estadoreparacion = 2,
                tiemporespuesta = TIMEDIFF(?, fechasolicitud) /* Calcula tiempo respuesta */
                WHERE id = ? AND estadoreparacion = 1
            """.trimIndent() 
            preparedStatement = connection.prepareStatement(sql)
            preparedStatement.setString(1, comentarioInicial)
            preparedStatement.setDate(2, fechaInicio)
            preparedStatement.setTime(3, horaInicio)
            preparedStatement.setInt(4, codigoFalla)
            preparedStatement.setString(5, nombreFalla)
            preparedStatement.setTimestamp(6, java.sql.Timestamp(System.currentTimeMillis())) 
            preparedStatement.setInt(7, idReparacion)


            val affectedRows = preparedStatement.executeUpdate()
            success = affectedRows > 0
        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            preparedStatement?.close()
            connection?.close()
        }
        success
    }

    
    suspend fun finalizarReparacionTecnico(
        idReparacion: Int,
        comentarioFinal: String,
        fechaFin: java.sql.Date,
        horaFin: java.sql.Time
    ): Boolean = withContext(Dispatchers.IO) {
        var success = false
        var connection: java.sql.Connection? = null
        var preparedStatement: java.sql.PreparedStatement? = null

        try {
            connection = MySqlConexion.getConexion()
            val sql = """
                UPDATE reparaciones SET
                comentariofinalreparacion = ?,
                fechafinreparacion = ?,
                horafinreparacion = ?,
                estadoreparacion = 3,
                tiemporeparacion = TIMEDIFF(?, fechainicioreparacion) /* Calcula tiempo reparación */
                WHERE id = ? AND estadoreparacion = 2
            """.trimIndent() 
            preparedStatement = connection.prepareStatement(sql)
            preparedStatement.setString(1, comentarioFinal)
            preparedStatement.setDate(2, fechaFin)
            preparedStatement.setTime(3, horaFin)
            preparedStatement.setTimestamp(4, java.sql.Timestamp(System.currentTimeMillis())) 
            preparedStatement.setInt(5, idReparacion)


            val affectedRows = preparedStatement.executeUpdate()
            success = affectedRows > 0
        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            preparedStatement?.close()
            connection?.close()
        }
        success
    }

    
    suspend fun getReparacionPorId(id: Int): Reparacion? = withContext(Dispatchers.IO) {
        var reparacion: Reparacion? = null
        
        
        reparacion 
    }
}
