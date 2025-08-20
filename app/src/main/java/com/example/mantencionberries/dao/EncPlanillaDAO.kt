package com.example.mantencionberries.dao

import com.example.mantencionberries.MySqlConexionBcRpt 
import com.example.mantencionberries.model.EncPlanilla
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.SQLException

class EncPlanillaDAO {

    
    suspend fun getEncPlanillaPorId(idProceso: Int): EncPlanilla? = withContext(Dispatchers.IO) {
        var encPlanilla: EncPlanilla? = null
        var connection: java.sql.Connection? = null
        var preparedStatement: java.sql.PreparedStatement? = null
        var resultSet: java.sql.ResultSet? = null

        try {
            connection = MySqlConexionBcRpt.getConexion() 
            val sql = "SELECT id, nom_tipo_proceso, nom_sala FROM enc_planilla WHERE id = ?"
            preparedStatement = connection.prepareStatement(sql)
            preparedStatement.setInt(1, idProceso)
            resultSet = preparedStatement.executeQuery()

            if (resultSet.next()) {
                encPlanilla = EncPlanilla(
                    id = resultSet.getInt("id"),
                    nom_tipo_proceso = resultSet.getString("nom_tipo_proceso"),
                    nom_sala = resultSet.getString("nom_sala")
                )
            }
        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            resultSet?.close()
            preparedStatement?.close()
            connection?.close()
        }
        encPlanilla
    }
}