package com.example.mantencionberries

import java.sql.Connection
import java.sql.DriverManager

object MySqlConexionBcRpt {
    fun getConexion(): Connection {
        Class.forName("com.mysql.jdbc.Driver")

        return DriverManager.getConnection(
            "jdbc:mysql://192.168.2.254:3306/bc_rpt",
            "root",
            "root"
        )
    }
}