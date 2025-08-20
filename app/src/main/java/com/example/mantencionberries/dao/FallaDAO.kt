package com.example.mantencionberries.dao

import com.example.mantencionberries.MySqlConexion
import com.example.mantencionberries.model.Falla
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.SQLException

class FallaDAO {

    
    suspend fun getAllFallas(): List<Falla> = withContext(Dispatchers.IO) {
        val fallas = mutableListOf<Falla>()
        var connection: java.sql.Connection? = null
        var statement: java.sql.Statement? = null
        var resultSet: java.sql.ResultSet? = null

        try {
            connection = MySqlConexion.getConexion()
            val sql = "SELECT id, nombrefalla FROM fallas"
            statement = connection.createStatement()
            resultSet = statement.executeQuery(sql)

            while (resultSet.next()) {
                fallas.add(
                    Falla(
                        id = resultSet.getInt("id"),
                        nombrefalla = resultSet.getString("nombrefalla")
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
        fallas
    }

    
    suspend fun getFallaPorId(id: Int): Falla? = withContext(Dispatchers.IO) {
        var falla: Falla? = null
        
        
        falla
    }
}
