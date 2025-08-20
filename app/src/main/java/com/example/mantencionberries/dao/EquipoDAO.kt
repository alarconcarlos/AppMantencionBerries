package com.example.mantencionberries.dao

import com.example.mantencionberries.MySqlConexion
import com.example.mantencionberries.model.Equipo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.SQLException

class EquipoDAO {

    
    suspend fun getEquipoPorCodigo(codigoEquipo: Int): Equipo? = withContext(Dispatchers.IO) {
        var equipo: Equipo? = null
        var connection: java.sql.Connection? = null
        var preparedStatement: java.sql.PreparedStatement? = null
        var resultSet: java.sql.ResultSet? = null

        try {
            connection = MySqlConexion.getConexion()
            
            
            val sql = "SELECT id, codigoequipo, nombreequipo FROM equipos WHERE codigoequipo = ?"
            preparedStatement = connection.prepareStatement(sql)
            preparedStatement.setString(1, codigoEquipo.toString()) 
            resultSet = preparedStatement.executeQuery()

            if (resultSet.next()) {
                equipo = Equipo(
                    id = resultSet.getInt("id"),
                    codigoequipo = resultSet.getString("codigoequipo"),
                    nombreequipo = resultSet.getString("nombreequipo")
                )
            }
        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            resultSet?.close()
            preparedStatement?.close()
            connection?.close()
        }
        equipo
    }

    
    suspend fun getAllEquipos(): List<Equipo> = withContext(Dispatchers.IO) {
        val equipos = mutableListOf<Equipo>()
        var connection: java.sql.Connection? = null
        var statement: java.sql.Statement? = null
        var resultSet: java.sql.ResultSet? = null

        try {
            connection = MySqlConexion.getConexion()
            val sql = "SELECT id, codigoequipo, nombreequipo FROM equipos"
            statement = connection.createStatement()
            resultSet = statement.executeQuery(sql)

            while (resultSet.next()) {
                equipos.add(
                    Equipo(
                        id = resultSet.getInt("id"),
                        codigoequipo = resultSet.getString("codigoequipo"),
                        nombreequipo = resultSet.getString("nombreequipo")
                    )
                )
            }
        } catch (e: SQLException) {
            e.printStackTrace()
        } finally {
            resultSet?.close()
            statement?.close()
            connection?.close()
        }
        equipos
    }
}
