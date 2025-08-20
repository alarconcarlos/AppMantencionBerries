package com.example.mantencionberries.dao 

import com.example.mantencionberries.MySqlConexion
import com.example.mantencionberries.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.SQLException

class UsuarioDAO {

    
    suspend fun getUsuario(user: String, pass: String): Usuario? = withContext(Dispatchers.IO) {
        var usuario: Usuario? = null
        var connection: java.sql.Connection? = null
        var preparedStatement: java.sql.PreparedStatement? = null
        var resultSet: java.sql.ResultSet? = null

        try {
            connection = MySqlConexion.getConexion()
            val sql = "SELECT id, user, nombre, tipousuario FROM usuarios WHERE user = ? AND pass = ?"
            preparedStatement = connection.prepareStatement(sql)
            preparedStatement.setString(1, user)
            preparedStatement.setString(2, pass)
            resultSet = preparedStatement.executeQuery()

            if (resultSet.next()) {
                usuario = Usuario(
                    id = resultSet.getInt("id"),
                    user = resultSet.getString("user"),
                    
                    nombre = resultSet.getString("nombre"),
                    
                    tipousuario = resultSet.getInt("tipousuario")
                )
            }
        } catch (e: SQLException) {
            e.printStackTrace() 
        } finally {
            resultSet?.close()
            preparedStatement?.close()
            connection?.close()
        }
        usuario
    }

    
}
